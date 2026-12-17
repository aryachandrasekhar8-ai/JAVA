package com.smartparking.exception;

/**
 * Phase 2: Structured Programming and Reliability
 * Custom exception thrown when user authentication fails due to incorrect credentials,
 * non-existent account, or unauthenticated session access.
 */
public class AuthenticationException extends Exception {
    private static final long serialVersionUID = 1L;

    public AuthenticationException(String message) {
        super(message);
    }

    public AuthenticationException(String message, Throwable cause) {
        super(message, cause);
    }
}
