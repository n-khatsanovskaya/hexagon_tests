package com.hexagon.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * {@code SharedGroupedAssetOutput}: the asset behind a sharing code.
 *
 * @param id   grouped asset id
 * @param auth signature to send as {@code Authorization: Signature <auth>} in later requests
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record SharedGroupedAsset(@JsonProperty("__typename") String typename, String id, String auth)
        implements SharedGroupedAssetResult {

    /** Hides the signature so it never ends up in logs or assertion messages. */
    @Override
    public String toString() {
        return "SharedGroupedAsset[typename=" + typename + ", id=" + id + ", auth=***]";
    }
}
