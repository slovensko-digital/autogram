package digital.slovensko.autogram.core;

import digital.slovensko.autogram.core.dto.AutogramMimeType;
import digital.slovensko.autogram.util.AsicContainerUtils;
import eu.europa.esig.dss.asic.common.ASiCUtils;
import eu.europa.esig.dss.asic.xades.ASiCWithXAdESSignatureParameters;
import eu.europa.esig.dss.asic.xades.signature.ASiCWithXAdESService;
import eu.europa.esig.dss.model.DSSDocument;
import eu.europa.esig.dss.model.SignatureValue;
import eu.europa.esig.dss.model.ToBeSigned;
import eu.europa.esig.dss.spi.validation.CertificateVerifier;
import eu.europa.esig.dss.xades.XAdESSignatureParameters;
import eu.europa.esig.dss.xades.signature.XAdESService;

import java.util.List;
import java.util.Map;

/**
 * A signature added to an existing ASiC-E container states in its DataObjectFormat the media type the container's
 * manifest gives each file. DSS keeps the manifest but would take the type from the file extension, and DigiDoc4
 * (libdigidocpp) rejects a signature whose type differs from the manifest's, e.g. for every container made in DigiDoc4,
 * whose manifest gives each file application/octet-stream. Containers whose manifest contradicts what Autogram shows
 * are refused before signing, see {@link AsicContainerUtils#assertManifestMediaTypesMatch}.
 */
class ManifestMimeTypeASiCWithXAdESService extends ASiCWithXAdESService {
    private Map<String, String> manifestMediaTypes = Map.of();

    ManifestMimeTypeASiCWithXAdESService(CertificateVerifier certificateVerifier) {
        super(certificateVerifier);
    }

    @Override
    public ToBeSigned getDataToSign(List<DSSDocument> toSignDocuments, ASiCWithXAdESSignatureParameters parameters) {
        manifestMediaTypes = readManifestMediaTypes(toSignDocuments);
        return super.getDataToSign(toSignDocuments, parameters);
    }

    @Override
    public DSSDocument signDocument(List<DSSDocument> toSignDocuments, ASiCWithXAdESSignatureParameters parameters,
                                    SignatureValue signatureValue) {
        manifestMediaTypes = readManifestMediaTypes(toSignDocuments);
        return super.signDocument(toSignDocuments, parameters, signatureValue);
    }

    @Override
    protected XAdESService getXAdESService() {
        var service = new XAdESService(certificateVerifier) {
            @Override
            public ToBeSigned getDataToSign(List<DSSDocument> toSignDocuments, XAdESSignatureParameters parameters) {
                useManifestMediaTypes(toSignDocuments);
                return super.getDataToSign(toSignDocuments, parameters);
            }

            @Override
            public DSSDocument signDocument(List<DSSDocument> toSignDocuments, XAdESSignatureParameters parameters,
                                            SignatureValue signatureValue) {
                useManifestMediaTypes(toSignDocuments);
                return super.signDocument(toSignDocuments, parameters, signatureValue);
            }
        };
        service.setTspSource(tspSource);
        return service;
    }

    private void useManifestMediaTypes(List<DSSDocument> documents) {
        for (var document : documents) {
            var mediaType = manifestMediaTypes.get(document.getName());
            if (mediaType != null)
                document.setMimeType(new AutogramMimeType(mediaType, null));
        }
    }

    /** The manifest's media types when the only document to sign is a container, otherwise none. */
    private static Map<String, String> readManifestMediaTypes(List<DSSDocument> toSignDocuments) {
        if (toSignDocuments.size() != 1 || !ASiCUtils.isZip(toSignDocuments.get(0)))
            return Map.of();

        return AsicContainerUtils.getManifestMediaTypes(toSignDocuments.get(0));
    }
}
