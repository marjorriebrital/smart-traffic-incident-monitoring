package ph.butuan.smarttraffic.config;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public final class DatabaseConfig {
    private static final String CONFIG_RESOURCE = "/db.properties";

    private final String url;
    private final String username;
    private final String password;

    private DatabaseConfig(String url, String username, String password) {
        this.url = url;
        this.username = username;
        this.password = password;
    }

    public static DatabaseConfig load() throws IOException {
        Properties properties = new Properties();
        try (InputStream input = DatabaseConfig.class.getResourceAsStream(CONFIG_RESOURCE)) {
            if (input == null) {
                throw new IOException("Missing database configuration resource: " + CONFIG_RESOURCE);
            }
            properties.load(input);
        }

        String url = setting("SMART_TRAFFIC_DB_URL", properties.getProperty("db.url"));
        String username = setting("SMART_TRAFFIC_DB_USERNAME", properties.getProperty("db.username"));
        String password = setting("SMART_TRAFFIC_DB_PASSWORD", properties.getProperty("db.password"));

        if (url.isBlank()) {
            throw new IllegalStateException("Database URL is not configured.");
        }
        if (username.isBlank()) {
            throw new IllegalStateException(
                    "Database username is not configured. Set SMART_TRAFFIC_DB_USERNAME.");
        }

        return new DatabaseConfig(url, username, password);
    }

    private static String setting(String environmentName, String propertyValue) {
        String environmentValue = System.getenv(environmentName);
        if (environmentValue != null) {
            return environmentValue;
        }
        return propertyValue == null ? "" : propertyValue.trim();
    }

    public String getUrl() {
        return url;
    }

    public String getUsername() {
        return username;
    }

    public String getPassword() {
        return password;
    }
}
