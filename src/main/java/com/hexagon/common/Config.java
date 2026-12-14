package com.hexagon.common;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;
import java.util.List;
import java.util.Locale;
import java.util.Properties;

/**
 * Test settings read from {@code config.properties} on the classpath.
 * A JVM system property with the same key (e.g. {@code -Dheadless=false}) overrides the file value.
 */
public final class Config {

    private static final String FILE = "config.properties";
    private static final Properties PROPS = load();
    private static final List<String> ENVS = List.of("ui", "api");

    private Config() {
    }

    /** The test environment: {@code ui} or {@code api} (set in pom.xml or with {@code -Denv=...}). */
    public static String env() {
        String env = get("env").toLowerCase(Locale.ROOT);
        if (!ENVS.contains(env)) {
            throw new IllegalStateException("env must be one of " + ENVS + ", but was '" + env + "'");
        }
        return env;
    }

    /**
     * The base URL used by all tests: {@code base.url} if it is set (e.g. {@code -Dbase.url=...}),
     * otherwise {@code <env>.base.url} from config.properties.
     */
    public static String baseUrl() {
        String override = System.getProperty("base.url");
        if (override != null && !override.isBlank()) {
            return override.trim();
        }
        return get(env() + ".base.url");
    }

    /** {@code chromium}, {@code firefox} or {@code webkit} (set in pom.xml or with {@code -Dbrowser=...}). */
    public static String browser() {
        return get("browser");
    }

    public static boolean headless() {
        return Boolean.parseBoolean(get("headless"));
    }

    public static double timeoutMs() {
        return Double.parseDouble(get("timeout.ms"));
    }

    /** Pause before every Playwright action, in milliseconds; 0 turns it off. */
    public static double slowMoMs() {
        return Double.parseDouble(get("slow.mo.ms"));
    }

    /** Returns the value for {@code key}; fails fast if it is missing or blank. */
    public static String get(String key) {
        String value = System.getProperty(key, PROPS.getProperty(key));
        if (value == null || value.isBlank()) {
            throw new IllegalStateException("Missing config value '" + key + "' (set it in " + FILE + " or with -D" + key + "=...)");
        }
        return value.trim();
    }

    private static Properties load() {
        Properties props = new Properties();
        try (InputStream in = Config.class.getClassLoader().getResourceAsStream(FILE)) {
            if (in == null) {
                throw new IllegalStateException(FILE + " not found on the test classpath");
            }
            props.load(in);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + FILE, e);
        }
        return props;
    }
}
