package com.hexagon.listeners;

import com.hexagon.common.Config;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.testng.ISuite;
import org.testng.ISuiteListener;

import java.io.IOException;
import java.io.InputStream;
import java.io.Writer;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Writes {@code environment.properties} to the Allure results folder, shown as "Environment" in the report.
 * Registered through {@code META-INF/services/org.testng.ITestNGListener}.
 */
public class AllureEnvironmentListener implements ISuiteListener {

    private static final Logger LOG = LoggerFactory.getLogger(AllureEnvironmentListener.class);
    private static final String DEFAULT_RESULTS_DIR = "target/allure-results";

    @Override
    public void onStart(ISuite suite) {
        Map<String, String> env = new LinkedHashMap<>();
        env.put("Env", Config.env());
        env.put("Suite", suite.getName());
        env.put("Base URL", Config.baseUrl());
        env.put("Browser", Config.browser());
        env.put("Headless", String.valueOf(Config.headless()));
        env.put("Java", System.getProperty("java.version"));
        env.put("OS", System.getProperty("os.name") + " " + System.getProperty("os.version"));

        Path file = resultsDirectory().resolve("environment.properties");
        try {
            Files.createDirectories(file.getParent());
            try (Writer out = Files.newBufferedWriter(file)) {
                for (Map.Entry<String, String> e : env.entrySet()) {
                    // Spaces in keys must be escaped in a .properties file.
                    out.write(e.getKey().replace(" ", "\\ ") + "=" + e.getValue() + System.lineSeparator());
                }
            }
        } catch (IOException e) {
            LOG.warn("Could not write {}: {}", file, e.getMessage());
        }
    }

    /** The folder from {@code allure.results.directory} (system property or allure.properties). */
    private static Path resultsDirectory() {
        String dir = System.getProperty("allure.results.directory");
        if (dir == null) {
            Properties props = new Properties();
            try (InputStream in = AllureEnvironmentListener.class.getClassLoader()
                    .getResourceAsStream("allure.properties")) {
                if (in != null) {
                    props.load(in);
                }
            } catch (IOException ignored) {
                // fall back to the default folder
            }
            dir = props.getProperty("allure.results.directory", DEFAULT_RESULTS_DIR);
        }
        return Path.of(dir);
    }
}
