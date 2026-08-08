package com.smartbank.interfaces;

import com.smartbank.exception.SmartBankException;
import com.smartbank.model.Account;
import com.smartbank.model.Customer;

import java.util.List;

/**
 * Core interface defining high-level banking operations.
 * Demonstrates the Abstraction principle by exposing clean contracts
 * without leaking internal data storage details.
 */
public interface IBankService {
    Account createSavingsAccount(Customer customer, double initialDeposit, double interestRate, double minBalance) throws SmartBankException;
    Account createCurrentAccount(Customer customer, double initialDeposit, double overdraftLimit) throws SmartBankException;
    Account getAccount(String accountNumber) throws SmartBankException;
    List<Account> getAllAccounts();
    void deposit(String accountNumber, double amount, String description) throws SmartBankException;
    void withdraw(String accountNumber, double amount, String description) throws SmartBankException;
    void transfer(String fromAccountNumber, String toAccountNumber, double amount, String description) throws SmartBankException;
    void applyInterestToAllAccounts();
}
