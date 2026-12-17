package com.smartparking.exception;

/**
 * Custom exception thrown when attempting to book a parking slot that is already occupied,
 * reserved, or out of service.
 */
public class SlotUnavailableException extends Exception {
    private static final long serialVersionUID = 1L;

    public SlotUnavailableException(String message) {
        super(message);
    }
}
