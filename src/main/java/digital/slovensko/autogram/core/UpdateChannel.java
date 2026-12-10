package digital.slovensko.autogram.core;

/**
 * How the installed Autogram gets new versions. Packages from repositories of Linux distributions set it in their
 * launcher as {@code -Dautogram.updateChannel}, so the update window tells to update with the other packages.
 */
public enum UpdateChannel {
    /** The user downloads new versions from the download page, e.g. the .msi, .pkg, .deb and .rpm installers */
    DOWNLOAD,
    /** The AUR package on Arch Linux (packaging/arch/PKGBUILD) */
    AUR,
    /** The COPR repository on Fedora (packaging/fedora/autogram.spec) */
    COPR;

    public static UpdateChannel current() {
        return switch (System.getProperty("autogram.updateChannel", "")) {
            case "aur" -> AUR;
            case "copr" -> COPR;
            default -> DOWNLOAD;
        };
    }
}
