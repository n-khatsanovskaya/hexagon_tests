package com.hexagon.api.client;

import com.hexagon.api.model.AssetResult;
import com.hexagon.api.model.SharedGroupedAssetResult;
import io.qameta.allure.Step;
import org.springframework.graphql.client.HttpSyncGraphQlClient;

/**
 * The GraphQL endpoints of the HxDR API, one method per query, each shown as a step in the Allure report.
 * <p>
 * Queries are loaded by name from {@code src/main/resources/graphql-documents/<name>.graphql}.
 * Results are returned as typed records. The API returns errors with HTTP 200 and an error {@code __typename},
 * so check them with {@link ApiResults#requireSuccess}, or with {@link ApiResults#requireFailure} in negative tests.
 * <p>
 * Create the client with {@link ApiClient}; the steps send whatever headers that client has (e.g. the signature).
 */
public class ApiSteps {

    private final HttpSyncGraphQlClient graphQl;

    public ApiSteps(HttpSyncGraphQlClient graphQl) {
        this.graphQl = graphQl;
    }

    /** {@code sharedGroupedAsset}: exchanges a sharing code for the asset id and a signature. */
    @Step("GraphQL sharedGroupedAsset (sharing code {sharingCodeId})")
    public SharedGroupedAssetResult sharedGroupedAsset(String sharingCodeId) {
        return graphQl.documentName("sharedGroupedAsset")
                .variable("sharingCodeId", sharingCodeId)
                .retrieveSync("sharedGroupedAsset")
                .toEntity(SharedGroupedAssetResult.class);
    }

    /** {@code getAnnotationMeasurements}: the measurement annotations of a grouped asset. Needs a signature. */
    @Step("GraphQL getAnnotationMeasurements (asset {groupedAssetId})")
    public AssetResult getAnnotationMeasurements(String groupedAssetId) {
        return graphQl.documentName("getAnnotationMeasurements")
                .variable("groupedAssetId", groupedAssetId)
                .retrieveSync("asset")
                .toEntity(AssetResult.class);
    }

    /** {@code getAssetSharingCodes}: the sharing codes of a grouped asset. Needs a signature. */
    @Step("GraphQL getAssetSharingCodes (asset {groupedAssetId})")
    public AssetResult getAssetSharingCodes(String groupedAssetId) {
        return graphQl.documentName("getAssetSharingCodes")
                .variable("groupedAssetId", groupedAssetId)
                .retrieveSync("asset")
                .toEntity(AssetResult.class);
    }
}
