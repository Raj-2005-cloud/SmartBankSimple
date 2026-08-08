package com.smartbank.model;

import com.smartbank.exception.InsufficientFundsException;
import com.smartbank.exception.InvalidAmountException;

/**
 * Specialized account representing a Current (Checking / Business) Account with Overdraft facility.
 * Demonstrates:
 * 1. Inheritance: Extends abstract Account.
 * 2. Polymorphism: Overrides 'withdraw' with overdraft handling where balance can go negative up to -overdraftLimit.
 */
public class CurrentAccount extends Account {
    private double overdraftLimit; // e.g. 5000.0

    public CurrentAccount(String accountNumber, Customer customer, double initialDeposit, String pin, double overdraftLimit)
            throws InvalidAmountException {
        super(accountNumber, customer, initialDeposit, pin);
        if (overdraftLimit < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative.");
        }
        this.overdraftLimit = overdraftLimit;
    }

    public CurrentAccount(String accountNumber, Customer customer, double initialDeposit, String pin)
            throws InvalidAmountException {
        this(accountNumber, customer, initialDeposit, pin, 10000.0);
    }

    @Override
    public String getAccountType() {
        return "CURRENT";
    }

    @Override
    public synchronized void withdraw(double amount, String description) throws InsufficientFundsException, InvalidAmountException {
        if (!isActive()) {
            throw new IllegalStateException("Account " + getAccountNumber() + " is closed or inactive.");
        }
        if (amount <= 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new InvalidAmountException("Withdrawal amount must be strictly greater than zero.", amount);
        }

        double availableFunds = this.balance + this.overdraftLimit;
        if (amount > availableFunds) {
            throw new InsufficientFundsException(
                    String.format("Withdrawal of ₹%.2f denied. Overdraft limit exceeded. Available: ₹%.2f (Balance: ₹%.2f + Overdraft: ₹%.2f).",
                            amount, availableFunds, balance, overdraftLimit),
                    amount,
                    availableFunds
            );
        }

        this.balance -= amount;
        recordTransaction(TransactionType.WITHDRAWAL, amount, description);
    }

    public double getOverdraftLimit() {
        return overdraftLimit;
    }

    public void setOverdraftLimit(double overdraftLimit) {
        if (overdraftLimit < 0) {
            throw new IllegalArgumentException("Overdraft limit cannot be negative.");
        }
        this.overdraftLimit = overdraftLimit;
    }

    public double getAvailableOverdraft() {
        if (balance >= 0) {
            return overdraftLimit;
        } else {
            return Math.max(0, overdraftLimit + balance);
        }
    }

    @Override
    public String generateAccountSummary() {
        return String.format("[CURRENT] #%s | Holder: %s | Balance: ₹%.2f | Overdraft Limit: ₹%.2f (Available: ₹%.2f)",
                getAccountNumber(), getCustomer().getFullName(), getBalance(), overdraftLimit, getAvailableOverdraft());
    }
}
