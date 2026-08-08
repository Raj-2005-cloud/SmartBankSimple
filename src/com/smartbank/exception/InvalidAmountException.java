package com.smartbank.exception;

/**
 * Exception thrown when an invalid monetary amount (<= 0, NaN, or infinite) is supplied.
 */
public class InvalidAmountException extends SmartBankException {
    private final double invalidAmount;

    public InvalidAmountException(String message, double invalidAmount) {
        super(message, "INVALID_AMOUNT");
        this.invalidAmount = invalidAmount;
    }

    public double getInvalidAmount() {
        return invalidAmount;
    }
}
