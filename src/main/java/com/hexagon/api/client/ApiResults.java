package com.hexagon.api.client;

import com.hexagon.api.model.ApiError;
import com.hexagon.api.model.ApiResult;

/** Helpers for GraphQL results whose success or failure is given by {@code __typename}. */
public final class ApiResults {

    private ApiResults() {
    }

    /**
     * Returns {@code result} as {@code expected}, or throws with the error type and message, e.g.
     * {@code Expected GroupedAsset but got AssetErrorOperationNotAllowedOutput: [Error:403] User is anonymous...}.
     */
    public static <T extends ApiResult> T requireSuccess(ApiResult result, Class<T> expected) {
        if (expected.isInstance(result)) {
            return expected.cast(result);
        }
        String actual = result instanceof ApiError error
                ? error.typename() + ": " + error.message()
                : String.valueOf(result);
        throw new IllegalStateException("Expected " + expected.getSimpleName() + " but got " + actual);
    }

    /**
     * Returns {@code result} as an {@link ApiError}, or throws if the call unexpectedly succeeded, e.g.
     * {@code Expected an error but got GroupedAssetOutput: GroupedAsset[...]}.
     * Use it in negative tests, then check {@link ApiError#typename()} and {@link ApiError#message()}.
     */
    public static ApiError requireFailure(ApiResult result) {
        if (result instanceof ApiError error) {
            return error;
        }
        throw new IllegalStateException("Expected an error but got " + result.typename() + ": " + result);
    }
}
