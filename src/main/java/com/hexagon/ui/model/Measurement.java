package com.hexagon.ui.model;

import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * One measurement card as shown in the Measurements block of the sidebar.
 *
 * @param name  measurement name, e.g. {@code measurement1}
 * @param value value exactly as displayed, e.g. {@code 8.7098 m} or {@code 28.5756'}
 * @param type  measurement type label, e.g. {@code Distance}
 */
public record Measurement(String name, String value, String type) {

    private static final Pattern LEADING_NUMBER = Pattern.compile("^\\s*(-?\\d+(?:\\.\\d+)?)");

    /** The numeric part of {@link #value()}, e.g. {@code 8.7098} for {@code 8.7098 m}. */
    public double amount() {
        Matcher m = LEADING_NUMBER.matcher(value);
        if (!m.find()) {
            throw new IllegalStateException("No number in measurement value '" + value + "'");
        }
        return Double.parseDouble(m.group(1));
    }
}
