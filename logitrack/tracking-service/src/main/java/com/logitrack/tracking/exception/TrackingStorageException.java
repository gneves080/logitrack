package com.logitrack.tracking.exception;

public class TrackingStorageException extends RuntimeException {
    public TrackingStorageException(String message) {
        super(message);
    }

    public TrackingStorageException(String message, Throwable cause) {
        super(message, cause);
    }
}
