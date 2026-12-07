package com.sarveshmane.orangehrm.config;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.Locale;
import java.util.Properties;

/**
 * Reads run configuration with a clear precedence:
 * JVM system property (-Dkey=value) &gt; environment variable (KEY_NAME) &gt; config.properties.
 */
public final class ConfigReader {

    private static final String CONFIG_FILE = "config.properties";
    private static final Properties PROPERTIES = new Properties();

    static {
        try (InputStream in = ConfigReader.class.getClassLoader().getResourceAsStream(CONFIG_FILE)) {
            if (in == null) {
                throw new IllegalStateException(CONFIG_FILE + " was not found on the classpath");
            }
            PROPERTIES.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Could not read " + CONFIG_FILE, e);
        }
    }

    private ConfigReader() {
    }

    public static String get(String key) {
        String fromSystem = System.getProperty(key);
        if (fromSystem != null && !fromSystem.isBlank()) {
            return fromSystem.trim();
        }
        String fromEnv = System.getenv(key.toUpperCase(Locale.ROOT).replace('.', '_'));
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv.trim();
        }
        String fromFile = PROPERTIES.getProperty(key);
        if (fromFile == null) {
            throw new IllegalArgumentException("Missing configuration key: " + key);
        }
        return fromFile.trim();
    }

    public static int getInt(String key) {
        return Integer.parseInt(get(key));
    }

    public static boolean getBoolean(String key) {
        return Boolean.parseBoolean(get(key));
    }

    /** Builds an absolute application URL from a path such as "/web/index.php/pim/viewEmployeeList". */
    public static String url(String path) {
        String base = get("base.url").replaceAll("/+$", "");
        return base + (path.startsWith("/") ? path : "/" + path);
    }
}
