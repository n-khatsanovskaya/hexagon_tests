package com.hexagon.api.client;

import io.qameta.allure.Allure;
import io.qameta.allure.AttachmentOptions;
import org.springframework.http.HttpHeaders;
import org.springframework.http.HttpRequest;
import org.springframework.http.client.ClientHttpRequestExecution;
import org.springframework.http.client.ClientHttpRequestInterceptor;
import org.springframework.http.client.ClientHttpResponse;
import tools.jackson.databind.SerializationFeature;
import tools.jackson.databind.json.JsonMapper;

import java.io.IOException;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Attaches every HTTP call of the GraphQL client to the Allure report:
 * <ul>
 *     <li>request: method, URL, headers, the GraphQL query (with real line breaks) and its variables;</li>
 *     <li>response: the JSON body, with the HTTP status in the attachment name.</li>
 * </ul>
 * Secrets are masked: the {@code Authorization} header value and the {@code auth} field (the signature).
 * The client must buffer response bodies ({@code RestClient.Builder#bufferContent}), so the body can be read
 * here and again by the GraphQL client.
 */
final class AllureAttachmentInterceptor implements ClientHttpRequestInterceptor {

    private static final Pattern OPERATION_NAME = Pattern.compile("\\b(?:query|mutation)\\s+(\\w+)");
    private static final Pattern AUTH_SCHEME = Pattern.compile("^(\\S+\\s+).+$");
    private static final Set<String> SECRET_FIELDS = Set.of("auth");
    private static final String MASK = "***";
    private static final JsonMapper JSON = JsonMapper.builder().enable(SerializationFeature.INDENT_OUTPUT).build();

    @Override
    public ClientHttpResponse intercept(HttpRequest request, byte[] body, ClientHttpRequestExecution execution)
            throws IOException {
        Map<?, ?> graphQlRequest = JSON.readValue(body, Map.class);
        String query = String.valueOf(graphQlRequest.get("query"));
        String operation = operationName(query);
        attach("GraphQL request: " + operation, "text/plain", ".txt",
                requestText(request, query, graphQlRequest.get("variables")));

        ClientHttpResponse response = execution.execute(request, body);
        Object responseBody = mask(JSON.readValue(response.getBody().readAllBytes(), Object.class));
        attach("GraphQL response: " + operation + " (HTTP " + response.getStatusCode().value() + ")",
                "application/json", ".json", JSON.writeValueAsString(responseBody));
        return response;
    }

    private static String requestText(HttpRequest request, String query, Object variables) {
        StringBuilder text = new StringBuilder()
                .append(request.getMethod()).append(' ').append(request.getURI()).append('\n');
        request.getHeaders().forEach((name, values) -> text
                .append(name).append(": ").append(headerValue(name, values)).append('\n'));
        return text.append('\n').append(query.strip()).append("\n\n")
                .append("Variables:\n").append(JSON.writeValueAsString(variables)).append('\n')
                .toString();
    }

    /** Header values joined by ", "; the Authorization value keeps its scheme and hides the credentials. */
    private static String headerValue(String name, List<String> values) {
        String value = String.join(", ", values);
        if (!HttpHeaders.AUTHORIZATION.equalsIgnoreCase(name)) {
            return value;
        }
        Matcher m = AUTH_SCHEME.matcher(value);
        return m.matches() ? m.group(1) + MASK : MASK;
    }

    private static void attach(String name, String type, String extension, String content) {
        Allure.attachment(name, type, content, AttachmentOptions.withFileExtension(extension));
    }

    private static String operationName(String document) {
        Matcher m = OPERATION_NAME.matcher(document);
        return m.find() ? m.group(1) : "anonymous";
    }

    /** A copy of {@code value} with the values of {@link #SECRET_FIELDS} replaced by {@value #MASK}, at any depth. */
    private static Object mask(Object value) {
        if (value instanceof Map<?, ?> map) {
            Map<Object, Object> copy = new LinkedHashMap<>();
            map.forEach((k, v) -> copy.put(k, SECRET_FIELDS.contains(String.valueOf(k)) && v != null ? MASK : mask(v)));
            return copy;
        }
        if (value instanceof List<?> list) {
            return list.stream().map(AllureAttachmentInterceptor::mask).toList();
        }
        return value;
    }
}
