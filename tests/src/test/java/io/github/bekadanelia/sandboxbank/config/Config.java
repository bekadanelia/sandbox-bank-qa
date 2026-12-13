package io.github.bekadanelia.sandboxbank.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

/**
 * Reads settings in this order: JVM property (-Dbase.url=...), environment variable (BASE_URL),
 * the .env file in the project root, then config.properties.
 * Passwords are never in config.properties. They come from the environment or the .env file,
 * which git ignores.
 */
public final class Config {

    private static final Properties DEFAULTS = load();

    private Config() {
    }

    public static String get(String key) {
        String fromJvm = System.getProperty(key);
        if (fromJvm != null && !fromJvm.isBlank()) {
            return fromJvm;
        }
        String envName = key.toUpperCase().replace('.', '_');
        String fromEnv = System.getenv(envName);
        if (fromEnv != null && !fromEnv.isBlank()) {
            return fromEnv;
        }
        String value = DEFAULTS.getProperty(envName, DEFAULTS.getProperty(key));
        if (value == null) {
            throw new IllegalStateException("Missing setting " + key + ". Set " + envName + " or copy .env.example to .env");
        }
        return value;
    }

    public static boolean flag(String key) {
        return Boolean.parseBoolean(get(key));
    }

    public static String baseUrl() {
        return get("base.url");
    }

    private static Properties load() {
        Properties properties = new Properties();
        try (InputStream in = Config.class.getResourceAsStream("/config.properties")) {
            properties.load(in);
            Path envFile = Path.of("..", ".env");
            if (Files.exists(envFile)) {
                try (InputStream env = Files.newInputStream(envFile)) {
                    properties.load(env);
                }
            }
        } catch (IOException e) {
            throw new IllegalStateException("Cannot read the test settings", e);
        }
        return properties;
    }
}
