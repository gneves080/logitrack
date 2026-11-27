package com.logitrack.tracking.exception;

public class OrderNotTrackedException extends RuntimeException {
    public OrderNotTrackedException(String message) {
        super(message);
    }

    public OrderNotTrackedException(String message, Throwable cause) {
        super(message, cause);
    }
}
