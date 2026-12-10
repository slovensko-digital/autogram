package digital.slovensko.autogram.core;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.junit.jupiter.api.Assertions.assertEquals;

class UpdateChannelTest {
    @AfterEach
    void clearUpdateChannel() {
        System.clearProperty("autogram.updateChannel");
    }

    // set by the AUR and COPR packages in their launchers
    @ParameterizedTest
    @CsvSource({"aur, AUR", "copr, COPR"})
    void packagesFromRepositoriesSayWhereTheyComeFrom(String property, UpdateChannel channel) {
        System.setProperty("autogram.updateChannel", property);

        assertEquals(channel, UpdateChannel.current());
    }

    @Test
    void downloadedByDefault() {
        assertEquals(UpdateChannel.DOWNLOAD, UpdateChannel.current());
    }

    @Test
    void unknownChannelIsDownloaded() {
        System.setProperty("autogram.updateChannel", "flathub");

        assertEquals(UpdateChannel.DOWNLOAD, UpdateChannel.current());
    }
}
