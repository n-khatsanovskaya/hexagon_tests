package com.hexagon.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.time.Instant;
import java.util.List;
import java.util.Map;

/**
 * {@code GroupedAssetOutput}: a grouped asset.
 * Several queries return this type with different fields; a field the query did not request is {@code null}.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record GroupedAsset(@JsonProperty("__typename") String typename,
                           String id,
                           List<MeasurementAnnotation> measurementAnnotations,
                           List<SharingCode> sharingCodes) implements AssetResult {

    /** {@code MeasurementAnnotationOutput}: one saved measurement of the asset. */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MeasurementAnnotation(String id, String title, String description, MeasurementData data) {
    }

    /**
     * {@code MeasurementAnnotationDataOutput}: the measurement type (e.g. {@code ORTHOGONAL}) and its points.
     * Each point is a map with the keys {@code x}, {@code y} and {@code z}, exactly as in the JSON response.
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record MeasurementData(String measurementType, List<Map<String, Double>> points) {
    }

    /**
     * {@code SharingCodeOutput}: a sharing code of the asset.
     *
     * @param sharingCodeId the code used in the shared link ({@code ?code=...}) and in {@code sharedGroupedAsset}
     * @param expireAt      when the code stops working (ISO-8601, UTC)
     */
    @JsonIgnoreProperties(ignoreUnknown = true)
    public record SharingCode(String sharingCodeId, Instant expireAt) {
    }
}
