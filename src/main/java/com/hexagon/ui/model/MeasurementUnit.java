package com.hexagon.ui.model;

/** Unit systems accepted by the {@code measurementUnit} URL parameter of the shared asset page. */
public enum MeasurementUnit {

    METRIC,
    IMPERIAL_INTERNATIONAL_FEET;

    /** Value used in the {@code measurementUnit} query parameter. */
    public String urlValue() {
        return name();
    }
}
