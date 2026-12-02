package com.example.tcscanner.exception;

import org.springframework.http.HttpStatus;

/** Our own exception type: carries a friendly message and an HTTP status. */
public class ApiException extends RuntimeException {
    private final HttpStatus status;

    public ApiException(HttpStatus status, String message) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
