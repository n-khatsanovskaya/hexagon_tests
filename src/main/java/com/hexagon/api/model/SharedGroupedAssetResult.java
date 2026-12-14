package com.hexagon.api.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/** Result of the {@code sharedGroupedAsset} query: {@link SharedGroupedAsset} or {@link ApiError}. */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "__typename", visible = true, defaultImpl = ApiError.class)
@JsonSubTypes(@JsonSubTypes.Type(value = SharedGroupedAsset.class, name = "SharedGroupedAssetOutput"))
public sealed interface SharedGroupedAssetResult extends ApiResult permits SharedGroupedAsset, ApiError {
}
