package com.hexagon.api.model;

/**
 * A GraphQL result that is either a success type or an error type, told apart by {@code __typename}.
 * The API reports errors with HTTP 200, so the type is the only reliable signal.
 */
public interface ApiResult {

    /** The GraphQL {@code __typename} of this result. */
    String typename();
}
