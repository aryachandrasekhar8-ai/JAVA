package com.smartparking.exception;

/**
 * Phase 2: Structured Programming and Reliability
 * Custom exception thrown when user input fails server-side validation checks
 * (e.g. empty fields, malformed email, weak password, invalid vehicle registration format).
 */
public class InvalidInputException extends Exception {
    private static final long serialVersionUID = 1L;
    private String fieldName;

    public InvalidInputException(String message) {
        super(message);
    }

    public InvalidInputException(String fieldName, String message) {
        super(String.format("Invalid '%s': %s", fieldName, message));
        this.fieldName = fieldName;
    }

    public String getFieldName() {
        return fieldName;
    }
}
