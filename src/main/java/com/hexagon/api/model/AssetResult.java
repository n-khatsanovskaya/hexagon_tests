package com.hexagon.api.model;

import com.fasterxml.jackson.annotation.JsonSubTypes;
import com.fasterxml.jackson.annotation.JsonTypeInfo;

/** Result of the {@code asset} query: {@link GroupedAsset} or {@link ApiError}. */
@JsonTypeInfo(use = JsonTypeInfo.Id.NAME, include = JsonTypeInfo.As.EXISTING_PROPERTY,
        property = "__typename", visible = true, defaultImpl = ApiError.class)
@JsonSubTypes(@JsonSubTypes.Type(value = GroupedAsset.class, name = "GroupedAssetOutput"))
public sealed interface AssetResult extends ApiResult permits GroupedAsset, ApiError {
}
