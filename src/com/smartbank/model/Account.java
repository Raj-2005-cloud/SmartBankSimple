package com.smartbank.model;

import com.smartbank.exception.AuthenticationException;
import com.smartbank.exception.InsufficientFundsException;
import com.smartbank.exception.InvalidAmountException;
import com.smartbank.interfaces.Reportable;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Abstract base class representing a Bank Account.
 * Demonstrates:
 * 1. Abstraction: Defines contract and common state for all account variants.
 * 2. Encapsulation: Balances, transactions, and PIN are private/protected and only accessible via guarded methods.
 * 3. Polymorphism: Abstract methods 'withdraw' and 'getAccountType' are overridden in specialized subclasses.
 * 4. Template Method & Method Overloading.
 */
public abstract class Account implements Reportable {
    private static final DateTimeFormatter DATE_FORMAT = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final String accountNumber;
    private final Customer customer;
    private final LocalDateTime createdAt;
    protected double balance;
    private String pin;
    private boolean active;
    private final List<Transaction> transactions;

    public Account(String accountNumber, Customer customer, double initialDeposit, String pin) throws InvalidAmountException {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new IllegalArgumentException("Account number cannot be null or empty.");
        }
        if (customer == null) {
            throw new IllegalArgumentException("Customer cannot be null.");
        }
        if (initialDeposit < 0) {
            throw new InvalidAmountException("Initial deposit cannot be negative.", initialDeposit);
        }

        this.accountNumber = accountNumber.trim();
        this.customer = customer;
        this.balance = 0.0;
        this.pin = (pin != null && pin.trim().length() >= 4) ? pin.trim() : "1234";
        this.active = true;
        this.createdAt = LocalDateTime.now();
        this.transactions = new ArrayList<>();

        if (initialDeposit > 0) {
            this.balance = initialDeposit;
            recordTransaction(TransactionType.DEPOSIT, initialDeposit, "Initial Account Opening Deposit");
        }
    }

    // --- Abstract Methods (Subclasses MUST implement specialized behavior) ---
    public abstract String getAccountType();
    public abstract void withdraw(double amount, String description) throws InsufficientFundsException, InvalidAmountException;

    // --- Method Overloading (Polymorphism) ---
    public void deposit(double amount) throws InvalidAmountException {
        deposit(amount, "Cash Deposit");
    }

    public synchronized void deposit(double amount, String description) throws InvalidAmountException {
        if (!active) {
            throw new IllegalStateException("Account " + accountNumber + " is closed or inactive.");
        }
        if (amount <= 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new InvalidAmountException("Deposit amount must be strictly greater than zero.", amount);
        }

        this.balance += amount;
        recordTransaction(TransactionType.DEPOSIT, amount, description);
    }

    public void withdraw(double amount) throws InsufficientFundsException, InvalidAmountException {
        withdraw(amount, "Cash Withdrawal");
    }

    public synchronized void transfer(Account targetAccount, double amount, String description)
            throws InsufficientFundsException, InvalidAmountException {
        if (targetAccount == null) {
            throw new IllegalArgumentException("Target account cannot be null.");
        }
        if (this.accountNumber.equals(targetAccount.getAccountNumber())) {
            throw new IllegalArgumentException("Cannot transfer money to the same account.");
        }
        if (amount <= 0) {
            throw new InvalidAmountException("Transfer amount must be greater than zero.", amount);
        }

        String senderDesc = (description != null && !description.isEmpty()) ? description : "Transfer to " + targetAccount.getAccountNumber();
        String receiverDesc = (description != null && !description.isEmpty()) ? description : "Transfer from " + this.accountNumber;

        // Perform withdrawal from sender
        this.withdraw(amount, senderDesc);

        // Perform deposit to recipient
        targetAccount.deposit(amount, receiverDesc);

        // Update transaction types to specific transfer entries
        // Note: subclasses/recordTransaction maintain chronological ordering
    }

    // --- Protected helper for recording transactions safely ---
    protected synchronized void recordTransaction(TransactionType type, double amount, String description) {
        Transaction txn = new Transaction(this.accountNumber, type, amount, this.balance, description);
        this.transactions.add(txn);
    }

    // --- Security & PIN Encapsulation ---
    public boolean verifyPin(String inputPin) {
        return this.pin.equals(inputPin);
    }

    public void changePin(String oldPin, String newPin) throws AuthenticationException {
        if (!verifyPin(oldPin)) {
            throw new AuthenticationException("Current PIN verification failed.");
        }
        if (newPin == null || newPin.trim().length() < 4) {
            throw new IllegalArgumentException("New PIN must be at least 4 digits.");
        }
        this.pin = newPin.trim();
    }

    // --- Encapsulated Getters & Read-only Access ---
    public String getAccountNumber() {
        return accountNumber;
    }

    public Customer getCustomer() {
        return customer;
    }

    public synchronized double getBalance() {
        return balance;
    }

    public boolean isActive() {
        return active;
    }

    public void setActive(boolean active) {
        this.active = active;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    /**
     * Defensive copy to ensure transaction history cannot be externally tampered with.
     */
    public synchronized List<Transaction> getTransactions() {
        return Collections.unmodifiableList(new ArrayList<>(transactions));
    }

    @Override
    public String generateAccountSummary() {
        return String.format("[%s] #%s | Holder: %s | Balance: ₹%.2f | Status: %s",
                getAccountType(), accountNumber, customer.getFullName(), balance, active ? "ACTIVE" : "INACTIVE");
    }

    @Override
    public String generateStatement() {
        StringBuilder sb = new StringBuilder();
        sb.append("========================================================================\n");
        sb.append(String.format("                 SMARTBANK STATEMENT: %s ACCOUNT                 \n", getAccountType()));
        sb.append("========================================================================\n");
        sb.append(String.format("Account Number : %s\n", accountNumber));
        sb.append(String.format("Account Holder : %s (ID: %s)\n", customer.getFullName(), customer.getCustomerId()));
        sb.append(String.format("Current Balance: ₹%.2f\n", balance));
        sb.append(String.format("Status         : %s\n", active ? "ACTIVE" : "INACTIVE"));
        sb.append(String.format("Opened On      : %s\n", createdAt.format(DATE_FORMAT)));
        sb.append("------------------------------------------------------------------------\n");
        sb.append("TRANSACTION HISTORY:\n");
        if (transactions.isEmpty()) {
            sb.append("  (No transactions recorded yet)\n");
        } else {
            for (Transaction t : transactions) {
                sb.append("  ").append(t.toString()).append("\n");
            }
        }
        sb.append("========================================================================\n");
        return sb.toString();
    }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Account account = (Account) o;
        return Objects.equals(accountNumber, account.accountNumber);
    }

    @Override
    public int hashCode() {
        return Objects.hash(accountNumber);
    }

    @Override
    public String toString() {
        return generateAccountSummary();
    }
}
