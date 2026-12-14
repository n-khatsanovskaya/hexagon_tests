package com.hexagon.api.tests;

import com.hexagon.api.client.ApiClient;
import com.hexagon.api.model.SharedGroupedAsset;
import com.hexagon.api.client.ApiSteps;
import io.qameta.allure.Epic;
import io.qameta.allure.Step;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.testng.annotations.BeforeClass;

import static com.hexagon.api.client.ApiResults.requireSuccess;
import static org.assertj.core.api.Assertions.assertThat;

/** Base class for GraphQL API tests. */
@Epic("API")
public abstract class ApiTestBase {

    /** Client without authorization. */
    private HttpSyncGraphQlClient client;

    /** API steps without authorization; use {@link #signedApi(String)} for requests that need a signature. */
    protected ApiSteps api;

    @BeforeClass(alwaysRun = true)
    public void createClient() {
        client = ApiClient.create();
        api = new ApiSteps(client);
    }

    /**
     * Gets a signature for a shared asset (the {@code sharedGroupedAsset} request with its sharing code)
     * and returns API steps that send it as {@code Authorization: Signature <signature>}.
     */
    @Step("Get a signature for sharing code {sharingCode}")
    protected ApiSteps signedApi(String sharingCode) {
        SharedGroupedAsset shared = requireSuccess(api.sharedGroupedAsset(sharingCode), SharedGroupedAsset.class);
        assertThat(shared.auth()).as("Signature from sharedGroupedAsset").isNotBlank();
        return new ApiSteps(ApiClient.withSignature(client, shared.auth()));
    }
}
