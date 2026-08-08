package com.smartbank.exception;

/**
 * Exception thrown when a withdrawal or transfer fails due to lack of balance or overdraft limit.
 */
public class InsufficientFundsException extends SmartBankException {
    private final double attemptedAmount;
    private final double availableBalance;

    public InsufficientFundsException(String message, double attemptedAmount, double availableBalance) {
        super(message, "INSUFFICIENT_FUNDS");
        this.attemptedAmount = attemptedAmount;
        this.availableBalance = availableBalance;
    }

    public double getAttemptedAmount() {
        return attemptedAmount;
    }

    public double getAvailableBalance() {
        return availableBalance;
    }
}
