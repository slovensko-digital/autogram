package digital.slovensko.autogram.core;

import digital.slovensko.autogram.TestPki;
import digital.slovensko.autogram.core.dto.AutogramDocument;
import digital.slovensko.autogram.core.dto.SigningInput;
import digital.slovensko.autogram.core.errors.ManifestMimeTypeMismatchException;
import eu.europa.esig.dss.enumerations.ASiCContainerType;
import eu.europa.esig.dss.enumerations.DigestAlgorithm;
import eu.europa.esig.dss.enumerations.MimeTypeEnum;
import eu.europa.esig.dss.enumerations.SignatureForm;
import eu.europa.esig.dss.enumerations.SignaturePackaging;
import eu.europa.esig.dss.enumerations.SignatureProfile;
import eu.europa.esig.dss.model.DSSDocument;
import eu.europa.esig.dss.model.InMemoryDocument;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;
import org.w3c.dom.Element;

import javax.xml.parsers.DocumentBuilderFactory;
import java.io.ByteArrayInputStream;
import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.ResourceBundle;
import java.util.zip.ZipInputStream;

import static org.junit.jupiter.api.Assertions.assertDoesNotThrow;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;

/**
 * Every signature in an ASiC-E container has to state in its DataObjectFormat the MIME type that META-INF/manifest.xml
 * gives for the file. libdigidocpp (DigiDoc4) rejects a signature that does not: "MIME type mismatch: Manifest
 * datafile mime 'application/octet-stream' does not match signature mime 'application/pdf'".
 */
class AsiceAddedSignatureMimeTypeTest {
    private static final String MANIFEST_NS = "urn:oasis:names:tc:opendocument:xmlns:manifest:1.0";
    private static final String DS_NS = "http://www.w3.org/2000/09/xmldsig#";
    private static final String XADES_NS = "http://uri.etsi.org/01903/v1.3.2#";

    @ParameterizedTest
    @ValueSource(strings = {"FUPS_signed.asice", "general_agenda.asice", "multi_document/basic.asice", "fs_forms/signed.asice"})
    void signatureAddedToAContainerStatesTheManifestMimeTypes(String resource) throws Exception {
        var container = new InMemoryDocument(readResource(resource), "container.asice", MimeTypeEnum.ASICE);

        var result = sign(container);

        assertSignaturesMatchManifest(result, 2);
    }

    @Test
    void signatureAddedToAPdfTheManifestCallsOctetStreamStatesOctetStream() throws Exception {
        // as the API signs a PDF sent with mimeType application/octet-stream
        var pdf = new InMemoryDocument(readResource("sample.pdf"), "faktura.pdf", MimeTypeEnum.BINARY);
        var first = sign(pdf);
        assertEquals(Map.of("faktura.pdf", "application/octet-stream"), manifestMediaTypes(entries(first)));

        var result = sign(first);

        assertSignaturesMatchManifest(result, 2);
    }

    @Test
    void signatureAddedToAFileWithoutExtensionStatesTheManifestMimeType() throws Exception {
        // as the API signs a PDF sent with mimeType application/pdf and a filename without an extension
        var pdf = new InMemoryDocument(readResource("sample.pdf"), "zmluva", MimeTypeEnum.PDF);

        var result = sign(sign(pdf));

        assertEquals(Map.of("zmluva", "application/pdf"), manifestMediaTypes(entries(result)));
        assertSignaturesMatchManifest(result, 2);
    }

    @Test
    void containerWhoseManifestGivesAPdfAnotherTypeIsRefused() throws Exception {
        // as the API signs a PDF sent with mimeType text/plain: the manifest and the first signature say text/plain
        var pdf = new InMemoryDocument(readResource("sample.pdf"), "faktura.pdf", MimeTypeEnum.TEXT);
        var container = sign(pdf);
        assertEquals(Map.of("faktura.pdf", "text/plain; charset=UTF-8"), manifestMediaTypes(entries(container)));

        // Autogram shows the file as a PDF, a new signature would have to declare it as text
        var thrown = assertThrows(ManifestMimeTypeMismatchException.class, () -> AutogramDocument.build(container, null));
        var messages = ResourceBundle.getBundle("digital.slovensko.autogram.ui.gui.language.l10n", Locale.forLanguageTag("sk"));
        assertEquals("Kontajner uvádza pre súbor \"faktura.pdf\" typ text/plain; charset=UTF-8, Autogram ho však zobrazuje "
                + "ako application/pdf. Podpis by sa vzťahoval na iný typ súboru, než aký vidíte, preto ho nie je možné pridať.",
                thrown.getDescription(messages));
    }

    @Test
    void eFormWhoseManifestGivesAnotherXmlTypeIsAccepted() throws Exception {
        // the manifest says application/xml for a form Autogram shows as an XML data container
        var container = new InMemoryDocument(readResource("general_agenda_xml_mimetype.asice"), "container.asice",
                MimeTypeEnum.ASICE);

        assertDoesNotThrow(() -> AutogramDocument.build(container, null));
    }

    private static DSSDocument sign(DSSDocument document) {
        var parameters = SigningParameters.buildParameters(SignatureProfile.BASELINE_B, SignatureForm.XAdES,
                DigestAlgorithm.SHA256, ASiCContainerType.ASiC_E, SignaturePackaging.ENVELOPING, false, null, null, null,
                false, 640, false);
        var input = SigningInput.fromFile(AutogramDocument.build(document, null), parameters);
        var signer = TestPki.shared().signer(TestPki.JANA);
        return SigningJob.fromInput(input, mock(Responder.class)).signWithKey(signer.signingKey(), null).getDocument();
    }

    private static void assertSignaturesMatchManifest(DSSDocument container, int expectedSignatures) throws Exception {
        var entries = entries(container);
        var manifest = manifestMediaTypes(entries);
        var signatures = entries.keySet().stream().filter(name -> name.matches("META-INF/.*signatures.*\\.xml")).sorted().toList();
        assertEquals(expectedSignatures, signatures.size(), signatures.toString());

        for (var signature : signatures) {
            var stated = dataObjectFormatMimeTypes(entries.get(signature));
            assertFalse(stated.isEmpty(), signature);
            for (var file : stated.entrySet())
                assertEquals(manifest.get(file.getKey()), file.getValue(), signature + " " + file.getKey());
        }
    }

    private static Map<String, byte[]> entries(DSSDocument container) throws IOException {
        var result = new HashMap<String, byte[]>();
        try (var zip = new ZipInputStream(container.openStream())) {
            for (var entry = zip.getNextEntry(); entry != null; entry = zip.getNextEntry())
                result.put(entry.getName(), zip.readAllBytes());
        }
        return result;
    }

    private static Map<String, String> manifestMediaTypes(Map<String, byte[]> entries) throws Exception {
        var result = new HashMap<String, String>();
        var fileEntries = parse(entries.get("META-INF/manifest.xml")).getElementsByTagNameNS(MANIFEST_NS, "file-entry");
        for (int i = 0; i < fileEntries.getLength(); i++) {
            var entry = (Element) fileEntries.item(i);
            var path = entry.getAttributeNS(MANIFEST_NS, "full-path");
            if (!path.equals("/"))
                result.put(path, entry.getAttributeNS(MANIFEST_NS, "media-type"));
        }
        return result;
    }

    /** File name to the MimeType of its DataObjectFormat, for the references to files in the container. */
    private static Map<String, String> dataObjectFormatMimeTypes(byte[] signature) throws Exception {
        var document = parse(signature);
        var fileByReferenceId = new HashMap<String, String>();
        var references = document.getElementsByTagNameNS(DS_NS, "Reference");
        for (int i = 0; i < references.getLength(); i++) {
            var reference = (Element) references.item(i);
            var uri = reference.getAttribute("URI");
            if (!uri.isEmpty() && !uri.startsWith("#") && !reference.getAttribute("Id").isEmpty())
                fileByReferenceId.put("#" + reference.getAttribute("Id"), URLDecoder.decode(uri, StandardCharsets.UTF_8));
        }

        var result = new HashMap<String, String>();
        var formats = document.getElementsByTagNameNS(XADES_NS, "DataObjectFormat");
        for (int i = 0; i < formats.getLength(); i++) {
            var format = (Element) formats.item(i);
            var file = fileByReferenceId.get(format.getAttribute("ObjectReference"));
            var mimeType = format.getElementsByTagNameNS(XADES_NS, "MimeType");
            if (file != null && mimeType.getLength() == 1)
                result.put(file, mimeType.item(0).getTextContent());
        }
        return result;
    }

    private static org.w3c.dom.Document parse(byte[] xml) throws Exception {
        var factory = DocumentBuilderFactory.newInstance();
        factory.setNamespaceAware(true);
        factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl", true);
        return factory.newDocumentBuilder().parse(new ByteArrayInputStream(xml));
    }

    private static byte[] readResource(String name) throws IOException {
        try (var stream = AsiceAddedSignatureMimeTypeTest.class.getResourceAsStream("/digital/slovensko/autogram/" + name)) {
            return stream.readAllBytes();
        }
    }
}
