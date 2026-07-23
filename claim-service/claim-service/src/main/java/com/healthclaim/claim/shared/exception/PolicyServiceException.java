package com.healthclaim.claim.shared.exception;

import org.springframework.http.HttpStatus;

public class PolicyServiceException extends RuntimeException {

    private final HttpStatus status;

    public PolicyServiceException(String message, HttpStatus status) {
        super(message);
        this.status = status;
    }

    public HttpStatus getStatus() {
        return status;
    }
}
