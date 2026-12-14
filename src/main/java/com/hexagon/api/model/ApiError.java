package com.hexagon.api.model;

import com.fasterxml.jackson.annotation.JsonIgnoreProperties;
import com.fasterxml.jackson.annotation.JsonProperty;

/**
 * Any error result (a type implementing {@code BaseErrorInterface}), e.g.
 * {@code AssetErrorOperationNotAllowedOutput} with message {@code [Error:403] User is anonymous...}.
 * It is the fallback for every {@code __typename} that is not a known success type.
 */
@JsonIgnoreProperties(ignoreUnknown = true)
public record ApiError(@JsonProperty("__typename") String typename, String message)
        implements SharedGroupedAssetResult, AssetResult {
}
