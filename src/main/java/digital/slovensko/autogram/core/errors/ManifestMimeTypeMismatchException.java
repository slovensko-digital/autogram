package digital.slovensko.autogram.core.errors;

/**
 * The manifest of an ASiC-E container gives a file a different kind of type than the one Autogram shows it as, so a
 * signature added to the container would declare a different file than the signer saw.
 */
public class ManifestMimeTypeMismatchException extends AutogramException {

    public ManifestMimeTypeMismatchException(String fileName, String manifestMimeType, String shownMimeType) {
        super(new Object[]{fileName, manifestMimeType, shownMimeType});
    }
}
