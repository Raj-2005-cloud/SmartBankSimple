package com.smartbank.service;

import com.smartbank.exception.InvalidAmountException;
import com.smartbank.model.Account;
import com.smartbank.model.CurrentAccount;
import com.smartbank.model.Customer;
import com.smartbank.model.SavingsAccount;

import java.util.concurrent.atomic.AtomicInteger;

/**
 * Factory class for instantiating different types of Bank Accounts.
 * Demonstrates:
 * 1. Factory Pattern: Encapsulates object creation logic.
 * 2. Polymorphic instantiation returning the abstract base type 'Account'.
 */
public class AccountFactory {
    private static final AtomicInteger SAVINGS_COUNTER = new AtomicInteger(1001);
    private static final AtomicInteger CURRENT_COUNTER = new AtomicInteger(2001);

    public static Account createAccount(String type, Customer customer, double initialDeposit, String pin)
            throws InvalidAmountException {
        if (type == null) {
            throw new IllegalArgumentException("Account type must be specified.");
        }

        String normalizedType = type.trim().toUpperCase();
        switch (normalizedType) {
            case "SAVINGS":
            case "SAVING":
            case "SB":
                String savingsAccNo = "SB-" + SAVINGS_COUNTER.getAndIncrement();
                return new SavingsAccount(savingsAccNo, customer, initialDeposit, pin, 4.5, 1000.0);

            case "CURRENT":
            case "CHECKING":
            case "CA":
                String currentAccNo = "CA-" + CURRENT_COUNTER.getAndIncrement();
                return new CurrentAccount(currentAccNo, customer, initialDeposit, pin, 15000.0);

            default:
                throw new IllegalArgumentException("Unsupported account type: " + type + ". Choose 'SAVINGS' or 'CURRENT'.");
        }
    }
}
