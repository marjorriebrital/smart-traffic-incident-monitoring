package ph.butuan.smarttraffic.util;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.awt.Dimension;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class WindowPreferencesStoreTest {
    @TempDir
    Path temporaryDirectory;

    @Test
    void loadsDefaultsThenPersistsAndRestoresWindowSize() throws Exception {
        WindowPreferencesStore store = new WindowPreferencesStore(
                temporaryDirectory.resolve("settings").resolve("ui.properties"));

        assertEquals(new Dimension(1280, 800), store.load());
        store.save(new Dimension(1100, 700));
        assertEquals(new Dimension(1100, 700), store.load());
    }

    @Test
    void rejectsCorruptedOrTooSmallSavedDimensions() throws Exception {
        Path preferences = temporaryDirectory.resolve("ui.properties");
        WindowPreferencesStore store = new WindowPreferencesStore(preferences);

        Files.writeString(preferences, "window.width=bad\nwindow.height=700\n");
        assertThrows(IOException.class, store::load);

        Files.writeString(preferences, "window.width=800\nwindow.height=700\n");
        assertThrows(IOException.class, store::load);
        assertThrows(IllegalArgumentException.class, () -> store.save(new Dimension(800, 700)));
    }
}
