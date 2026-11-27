package com.logitrack.user.exception;

public class InvalidInternalKeyException extends RuntimeException {
    public InvalidInternalKeyException(String message) {
        super(message);
    }

    public InvalidInternalKeyException(String message, Throwable cause) {
        super(message, cause);
    }
}
