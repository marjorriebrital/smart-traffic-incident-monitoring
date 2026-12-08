package ph.butuan.smarttraffic.util;

import java.awt.Dimension;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class WindowPreferencesStore {
    private static final int DEFAULT_WIDTH = 1280;
    private static final int DEFAULT_HEIGHT = 800;
    private static final int MIN_WIDTH = 900;
    private static final int MIN_HEIGHT = 600;

    private final Path file;

    public WindowPreferencesStore(Path file) {
        if (file == null) {
            throw new IllegalArgumentException("Preferences file path is required.");
        }
        this.file = file;
    }

    public Dimension load() throws IOException {
        if (!Files.exists(file)) {
            return new Dimension(DEFAULT_WIDTH, DEFAULT_HEIGHT);
        }
        Properties properties = new Properties();
        try (InputStream input = Files.newInputStream(file)) {
            properties.load(input);
        }
        try {
            int width = Integer.parseInt(properties.getProperty("window.width", ""));
            int height = Integer.parseInt(properties.getProperty("window.height", ""));
            if (width < MIN_WIDTH || height < MIN_HEIGHT) {
                throw new IOException("Saved window size is below the supported minimum.");
            }
            return new Dimension(width, height);
        } catch (NumberFormatException exception) {
            throw new IOException("Saved window preferences are invalid.", exception);
        }
    }

    public void save(Dimension size) throws IOException {
        if (size == null || size.width < MIN_WIDTH || size.height < MIN_HEIGHT) {
            throw new IllegalArgumentException("Window size is below the supported minimum.");
        }
        Properties properties = new Properties();
        properties.setProperty("window.width", Integer.toString(size.width));
        properties.setProperty("window.height", Integer.toString(size.height));
        Path parent = file.getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }
        try (OutputStream output = Files.newOutputStream(file)) {
            properties.store(output, "Smart Traffic desktop preferences");
        }
    }
}
