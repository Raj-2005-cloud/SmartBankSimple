package com.smartbank.exception;

/**
 * Root checked exception for all business rule violations in SmartBank.
 * Supports custom error messages and exception chaining.
 */
public class SmartBankException extends Exception {
    private final String errorCode;

    public SmartBankException(String message) {
        super(message);
        this.errorCode = "BANK_ERROR";
    }

    public SmartBankException(String message, String errorCode) {
        super(message);
        this.errorCode = errorCode;
    }

    public SmartBankException(String message, Throwable cause) {
        super(message, cause);
        this.errorCode = "BANK_ERROR";
    }

    public String getErrorCode() {
        return errorCode;
    }
}
