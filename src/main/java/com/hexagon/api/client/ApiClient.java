package com.hexagon.api.client;

import com.hexagon.common.Config;
import org.springframework.graphql.client.HttpSyncGraphQlClient;
import org.springframework.http.HttpHeaders;
import org.springframework.web.client.RestClient;

/**
 * Creates the GraphQL client for the HxDR API. The endpoint calls are in {@code ApiSteps}.
 * <p>
 * Clients are immutable: {@link #withSignature} returns a new client and leaves the given one unchanged.
 */
public final class ApiClient {

    private ApiClient() {
    }

    /**
     * A client without authorization, pointing at {@link Config#baseUrl()} (run with env=api).
     * Every HTTP request and response is attached to the Allure report.
     */
    public static HttpSyncGraphQlClient create() {
        RestClient.Builder http = RestClient.builder()
                // Buffer bodies so the interceptor can read the response and the GraphQL client can read it again.
                .bufferContent((uri, method) -> true)
                .requestInterceptor(new AllureAttachmentInterceptor());
        return HttpSyncGraphQlClient.builder(http)
                .url(Config.baseUrl())
                .build();
    }

    /** A copy of {@code client} that sends {@code Authorization: Signature <signature>} with every request. */
    public static HttpSyncGraphQlClient withSignature(HttpSyncGraphQlClient client, String signature) {
        return client.mutate()
                .header(HttpHeaders.AUTHORIZATION, "Signature " + signature)
                .build();
    }
}
