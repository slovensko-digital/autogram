package digital.slovensko.autogram.util;

import digital.slovensko.autogram.core.dto.AutogramDocument;
import digital.slovensko.autogram.core.dto.AutogramMimeType;
import digital.slovensko.autogram.core.eforms.xdc.XDCValidator;
import digital.slovensko.autogram.core.errors.ManifestMimeTypeMismatchException;
import digital.slovensko.autogram.core.errors.MultipleOriginalDocumentsFoundException;
import digital.slovensko.autogram.core.errors.OriginalDocumentNotFoundException;
import eu.europa.esig.dss.asic.common.ASiCContent;
import eu.europa.esig.dss.asic.xades.extract.ASiCWithXAdESContainerExtractor;
import eu.europa.esig.dss.enumerations.MimeTypeEnum;
import eu.europa.esig.dss.model.DSSDocument;
import org.w3c.dom.Element;
import org.xml.sax.InputSource;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;

import static digital.slovensko.autogram.core.dto.AutogramMimeType.isXML;
import static digital.slovensko.autogram.core.errors.OriginalDocumentNotFoundException.Error.FILE_NOT_FOUND;
import static digital.slovensko.autogram.core.errors.OriginalDocumentNotFoundException.Error.NO_DOCUMENTS;
import static digital.slovensko.autogram.core.errors.OriginalDocumentNotFoundException.Error.NO_SIGNATURE;
import static digital.slovensko.autogram.core.errors.OriginalDocumentNotFoundException.Error.NO_SIGNED_DOCUMENTS;

public class AsicContainerUtils {
    private static final String MANIFEST_NAMESPACE = "urn:oasis:names:tc:opendocument:xmlns:manifest:1.0";

    public static List<DSSDocument> getOriginalDocuments(DSSDocument asice) throws OriginalDocumentNotFoundException {
        var documentValidator = DSSUtils.createDocumentValidator(asice);
        if (documentValidator == null)
            throw new OriginalDocumentNotFoundException(FILE_NOT_FOUND);

        var signatures = documentValidator.getSignatures();
        if (signatures.isEmpty())
            throw new OriginalDocumentNotFoundException(NO_SIGNATURE);

        var extractor = new ASiCWithXAdESContainerExtractor(asice);
        var aSiCContent = extractor.extract();

        if (aSiCContent.getAllDocuments().isEmpty())
            throw new OriginalDocumentNotFoundException(NO_DOCUMENTS);

        if (aSiCContent.getSignedDocuments().isEmpty())
            throw new OriginalDocumentNotFoundException(NO_SIGNED_DOCUMENTS);

        var originalDocuments = new ArrayList<>(aSiCContent.getSignedDocuments());
        var manifestMediaTypes = getManifestMediaTypes(aSiCContent);
        for (var originalDocument : originalDocuments) {
            if (isXML(originalDocument.getMimeType()) || MimeTypeEnum.BINARY.equals(originalDocument.getMimeType()))
                useManifestMediaType(originalDocument, manifestMediaTypes);

            if (MimeTypeEnum.BINARY.getMimeTypeString().equals(originalDocument.getMimeType().getMimeTypeString()) && XDCValidator.isXDCContent(originalDocument))
                originalDocument.setMimeType(AutogramMimeType.XML_DATACONTAINER_WITH_CHARSET);
        }

        return originalDocuments;
    }

    public static List<AutogramDocument> getOriginalDocuments(AutogramDocument document) throws OriginalDocumentNotFoundException {
        var asice = document.toDssDocument();

        var documentValidator = DSSUtils.createDocumentValidator(asice);
        if (documentValidator == null)
            throw new OriginalDocumentNotFoundException(FILE_NOT_FOUND);

        var signatures = documentValidator.getSignatures();
        if (signatures.isEmpty())
            throw new OriginalDocumentNotFoundException(NO_SIGNATURE);

        var extractor = new ASiCWithXAdESContainerExtractor(asice);
        var aSiCContent = extractor.extract();

        if (aSiCContent.getAllDocuments().isEmpty())
            throw new OriginalDocumentNotFoundException(NO_DOCUMENTS);

        if (aSiCContent.getSignedDocuments().isEmpty())
            throw new OriginalDocumentNotFoundException(NO_SIGNED_DOCUMENTS);

        var originalDocuments = new ArrayList<>(aSiCContent.getSignedDocuments());
        var manifestMediaTypes = getManifestMediaTypes(aSiCContent);
        for (var originalDocument : originalDocuments) {
            if (isXML(originalDocument.getMimeType()) || MimeTypeEnum.BINARY.equals(originalDocument.getMimeType()))
                useManifestMediaType(originalDocument, manifestMediaTypes);

            if (MimeTypeEnum.BINARY.getMimeTypeString().equals(originalDocument.getMimeType().getMimeTypeString()) && XDCValidator.isXDCContent(originalDocument))
                originalDocument.setMimeType(AutogramMimeType.XML_DATACONTAINER_WITH_CHARSET);
        }

        return originalDocuments.stream().map((e) -> {
            if (AutogramMimeType.isXDC(e.getMimeType()))
                return AutogramDocument.build(e, document.getEFormAttributes(), true);
                
            return AutogramDocument.build(e, null, true);
        }).toList();
    }

    private static void useManifestMediaType(DSSDocument document, Map<String, String> manifestMediaTypes) {
        var mediaType = manifestMediaTypes.get(document.getName());
        if (mediaType != null)
            document.setMimeType(AutogramMimeType.fromMimeTypeString(mediaType));
    }

    /**
     * Refuses to add a signature to a container whose manifest gives a file a different kind of type than the one
     * Autogram shows it as. The new signature has to state the manifest's type, which DigiDoc4 compares with every
     * signature, so it would declare a different file than the signer saw. The generic application/octet-stream
     * (DigiDoc4 gives it to every file), differing parameters and different XML types are fine.
     */
    public static void assertManifestMediaTypesMatch(DSSDocument asice, List<DSSDocument> shownDocuments)
            throws ManifestMimeTypeMismatchException {
        var manifestMediaTypes = getManifestMediaTypes(asice);
        for (var document : shownDocuments) {
            var mediaType = manifestMediaTypes.get(document.getName());
            if (mediaType == null || document.getMimeType() == null)
                continue;

            var shownType = document.getMimeType().getMimeTypeString();
            if (!isCompatible(mediaType, shownType))
                throw new ManifestMimeTypeMismatchException(document.getName(), mediaType, shownType);
        }
    }

    private static boolean isCompatible(String manifestType, String shownType) {
        var manifest = withoutParameters(manifestType);
        var shown = withoutParameters(shownType);
        return manifest.equals(shown) || manifest.equals(MimeTypeEnum.BINARY.getMimeTypeString())
                || isXmlType(manifest) && isXmlType(shown);
    }

    private static String withoutParameters(String mimeType) {
        return mimeType.split(";")[0].trim().toLowerCase(Locale.ROOT);
    }

    private static boolean isXmlType(String mimeType) {
        return mimeType.equals("text/xml") || mimeType.equals("application/xml") || mimeType.endsWith("+xml");
    }

    /**
     * The files in META-INF/manifest.xml of an ASiC-E container with the exact media-type it gives each of them.
     */
    public static Map<String, String> getManifestMediaTypes(DSSDocument asice) {
        return getManifestMediaTypes(new ASiCWithXAdESContainerExtractor(asice).extract());
    }

    private static Map<String, String> getManifestMediaTypes(ASiCContent aSiCContent) {
        var manifestDocuments = aSiCContent.getManifestDocuments();
        if (manifestDocuments.isEmpty())
            return Map.of();

        var mediaTypes = new HashMap<String, String>();
        try (var stream = manifestDocuments.get(0).openStream()) {
            var fileEntries = XMLUtils.getSecureDocumentBuilder().parse(new InputSource(stream)).getDocumentElement()
                    .getElementsByTagNameNS(MANIFEST_NAMESPACE, "file-entry");
            for (int i = 0; i < fileEntries.getLength(); i++) {
                var fileEntry = (Element) fileEntries.item(i);
                var fullPath = fileEntry.getAttributeNS(MANIFEST_NAMESPACE, "full-path");
                var mediaType = fileEntry.getAttributeNS(MANIFEST_NAMESPACE, "media-type");
                if (!fullPath.isEmpty() && !fullPath.equals("/") && !mediaType.isEmpty())
                    mediaTypes.put(fullPath, mediaType);
            }
        } catch (Exception e) {
            return Map.of();
        }
        return mediaTypes;
    }
}
