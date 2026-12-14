package com.hexagon.common;

import tools.jackson.core.type.TypeReference;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.io.InputStream;
import java.io.UncheckedIOException;

/** Reads JSON files from the classpath, e.g. expected test data in {@code src/test/resources}. */
public final class JsonResources {

    private static final JsonMapper MAPPER = JsonMapper.builder().build();

    private JsonResources() {
    }

    /** Reads {@code resource} (a classpath path such as {@code expected/measurements.json}) as {@code type}. */
    public static <T> T read(String resource, TypeReference<T> type) {
        try (InputStream in = JsonResources.class.getClassLoader().getResourceAsStream(resource)) {
            if (in == null) {
                throw new IllegalStateException("Resource not found on the classpath: " + resource);
            }
            return MAPPER.readValue(in, type);
        } catch (IOException e) {
            throw new UncheckedIOException("Cannot read " + resource, e);
        }
    }
}
