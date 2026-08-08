package com.smartbank.exception;

/**
 * Exception thrown when PIN or credential verification fails.
 */
public class AuthenticationException extends SmartBankException {
    public AuthenticationException(String message) {
        super(message, "AUTHENTICATION_FAILED");
    }
}
