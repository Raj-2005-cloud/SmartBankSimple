package com.smartbank.model;

import com.smartbank.exception.InsufficientFundsException;
import com.smartbank.exception.InvalidAmountException;
import com.smartbank.interfaces.InterestBearing;

/**
 * Specialized account representing a Savings Account.
 * Demonstrates:
 * 1. Inheritance: Extends abstract Account.
 * 2. Polymorphism: Overrides 'withdraw' with minimum balance constraints and provides custom interest calculation.
 * 3. Interface implementation: Implements InterestBearing.
 */
public class SavingsAccount extends Account implements InterestBearing {
    private double annualInterestRate; // e.g. 4.5%
    private final double minimumBalance; // e.g. 1000.0

    public SavingsAccount(String accountNumber, Customer customer, double initialDeposit, String pin,
                          double annualInterestRate, double minimumBalance) throws InvalidAmountException {
        super(accountNumber, customer, initialDeposit, pin);
        if (annualInterestRate < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative.");
        }
        if (minimumBalance < 0) {
            throw new IllegalArgumentException("Minimum balance cannot be negative.");
        }
        this.annualInterestRate = annualInterestRate;
        this.minimumBalance = minimumBalance;
    }

    public SavingsAccount(String accountNumber, Customer customer, double initialDeposit, String pin)
            throws InvalidAmountException {
        this(accountNumber, customer, initialDeposit, pin, 4.0, 1000.0);
    }

    @Override
    public String getAccountType() {
        return "SAVINGS";
    }

    @Override
    public synchronized void withdraw(double amount, String description) throws InsufficientFundsException, InvalidAmountException {
        if (!isActive()) {
            throw new IllegalStateException("Account " + getAccountNumber() + " is closed or inactive.");
        }
        if (amount <= 0 || Double.isNaN(amount) || Double.isInfinite(amount)) {
            throw new InvalidAmountException("Withdrawal amount must be strictly greater than zero.", amount);
        }
        if (this.balance - amount < this.minimumBalance) {
            throw new InsufficientFundsException(
                    String.format("Withdrawal of ₹%.2f denied. Minimum balance requirement of ₹%.2f must be maintained. Current balance: ₹%.2f.",
                            amount, minimumBalance, balance),
                    amount,
                    this.balance - this.minimumBalance
            );
        }

        this.balance -= amount;
        recordTransaction(TransactionType.WITHDRAWAL, amount, description);
    }

    @Override
    public double getAnnualInterestRate() {
        return annualInterestRate;
    }

    @Override
    public void setAnnualInterestRate(double rate) {
        if (rate < 0) {
            throw new IllegalArgumentException("Interest rate cannot be negative.");
        }
        this.annualInterestRate = rate;
    }

    public double getMinimumBalance() {
        return minimumBalance;
    }

    @Override
    public synchronized double calculateInterest() {
        if (this.balance <= 0) return 0.0;
        return (this.balance * this.annualInterestRate) / 100.0;
    }

    @Override
    public synchronized double applyInterest() {
        double interest = calculateInterest();
        if (interest > 0) {
            this.balance += interest;
            recordTransaction(TransactionType.INTEREST_CREDIT, interest,
                    String.format("Annual interest credit @ %.2f%%", annualInterestRate));
        }
        return interest;
    }

    @Override
    public String generateAccountSummary() {
        return String.format("[SAVINGS] #%s | Holder: %s | Balance: ₹%.2f | Interest: %.1f%% | MinBal: ₹%.2f",
                getAccountNumber(), getCustomer().getFullName(), getBalance(), annualInterestRate, minimumBalance);
    }
}
