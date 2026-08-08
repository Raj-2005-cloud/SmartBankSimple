package com.smartbank.model;

/**
 * Enum representing the various types of transactions in SmartBank.
 * Demonstrates type-safe constant definitions and encapsulation of metadata.
 */
public enum TransactionType {
    DEPOSIT("Deposit", "+"),
    WITHDRAWAL("Withdrawal", "-"),
    TRANSFER_IN("Transfer Received", "+"),
    TRANSFER_OUT("Transfer Sent", "-"),
    INTEREST_CREDIT("Interest Accrued", "+"),
    FEE("Service Fee", "-");

    private final String displayName;
    private final String symbol;

    TransactionType(String displayName, String symbol) {
        this.displayName = displayName;
        this.symbol = symbol;
    }

    public String getDisplayName() {
        return displayName;
    }

    public String getSymbol() {
        return symbol;
    }
}
