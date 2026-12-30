package com.kristina.vehicles.api.exception;

import java.time.Instant;

/**
 * The body of an error response. It must not contain internal details such as stack traces.
 */
record ApiError(String message, String httpStatus, Instant timestamp) {
}
