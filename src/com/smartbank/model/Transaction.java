package com.smartbank.model;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.UUID;

/**
 * Immutable class representing a financial transaction.
 * Demonstrates:
 * 1. Encapsulation: all fields are final and private with only getter access.
 * 2. Immutability: thread-safe, cannot be altered after creation.
 */
public final class Transaction {
    private static final DateTimeFormatter FORMATTER = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String id;
    private final String accountNumber;
    private final TransactionType type;
    private final double amount;
    private final double balanceAfter;
    private final String description;
    private final LocalDateTime timestamp;

    public Transaction(String accountNumber, TransactionType type, double amount, double balanceAfter, String description) {
        this.id = "TXN-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        this.accountNumber = accountNumber;
        this.type = type;
        this.amount = amount;
        this.balanceAfter = balanceAfter;
        this.description = description == null || description.trim().isEmpty() ? type.getDisplayName() : description.trim();
        this.timestamp = LocalDateTime.now();
    }

    public String getId() {
        return id;
    }

    public String getAccountNumber() {
        return accountNumber;
    }

    public TransactionType getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public double getBalanceAfter() {
        return balanceAfter;
    }

    public String getDescription() {
        return description;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public String getFormattedTimestamp() {
        return timestamp.format(FORMATTER);
    }

    @Override
    public String toString() {
        return String.format("[%s] %s | %s | Amount: %s₹%.2f | Balance: ₹%.2f | %s",
                getFormattedTimestamp(), id, type.getDisplayName(), type.getSymbol(), amount, balanceAfter, description);
    }
}
