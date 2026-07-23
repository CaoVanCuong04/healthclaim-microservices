package com.healthclaim.claim.shared.exception;

public class InvalidClaimStatusException extends RuntimeException {

    public InvalidClaimStatusException(String message) {
        super(message);
    }
}
