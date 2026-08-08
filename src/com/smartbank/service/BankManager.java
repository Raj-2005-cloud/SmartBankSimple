package com.smartbank.service;

import com.smartbank.exception.AccountNotFoundException;
import com.smartbank.exception.InvalidAmountException;
import com.smartbank.exception.SmartBankException;
import com.smartbank.interfaces.IBankService;
import com.smartbank.interfaces.ITransactionService;
import com.smartbank.model.Account;
import com.smartbank.model.CurrentAccount;
import com.smartbank.model.Customer;
import com.smartbank.model.SavingsAccount;
import com.smartbank.model.Transaction;
import com.smartbank.model.TransactionType;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import java.util.stream.Collectors;

/**
 * Enterprise Service Layer coordinating accounts, transactions, and banking workflows.
 * Demonstrates:
 * 1. Abstraction: Implements IBankService & ITransactionService contracts.
 * 2. Polymorphism: Handles various Account subclasses uniformly via the Account base class.
 * 3. Encapsulation: Protects in-memory storage using concurrency-safe structures and defensive copies.
 */
public class BankManager implements IBankService, ITransactionService {
    private static final String DEFAULT_BANK_NAME = "SmartBank National";
    private final String bankName;
    private final Map<String, Account> accountRepository;

    public BankManager(String bankName) {
        this.bankName = (bankName != null && !bankName.trim().isEmpty()) ? bankName.trim() : DEFAULT_BANK_NAME;
        this.accountRepository = new ConcurrentHashMap<>();
        seedInitialAccounts();
    }

    public BankManager() {
        this(DEFAULT_BANK_NAME);
    }

    /**
     * Seeds initial demonstration accounts matching the original ₹10,000 balance concept.
     */
    private void seedInitialAccounts() {
        try {
            Customer raj = new Customer("CUST-101", "Raj Vardhan", "raj@smartbank.io", "+91 98765 43210", "New Delhi, India");
            Customer priya = new Customer("CUST-102", "Priya Sharma", "priya@smartbank.io", "+91 91234 56789", "Bengaluru, India");

            // Create initial accounts
            SavingsAccount rajSavings = new SavingsAccount("SB-1001", raj, 10000.0, "1234", 4.5, 1000.0);
            CurrentAccount rajCurrent = new CurrentAccount("CA-2001", raj, 5000.0, "1234", 20000.0);
            SavingsAccount priyaSavings = new SavingsAccount("SB-1002", priya, 15000.0, "4321", 5.0, 1000.0);

            accountRepository.put(rajSavings.getAccountNumber(), rajSavings);
            accountRepository.put(rajCurrent.getAccountNumber(), rajCurrent);
            accountRepository.put(priyaSavings.getAccountNumber(), priyaSavings);
        } catch (InvalidAmountException e) {
            // Should not happen for hardcoded valid values
            System.err.println("Seed accounts initialization error: " + e.getMessage());
        }
    }

    public String getBankName() {
        return bankName;
    }

    @Override
    public Account createSavingsAccount(Customer customer, double initialDeposit, double interestRate, double minBalance)
            throws SmartBankException {
        if (customer == null) {
            throw new SmartBankException("Customer details are mandatory.");
        }
        Account account = AccountFactory.createAccount("SAVINGS", customer, initialDeposit, "1234");
        if (account instanceof SavingsAccount savingsAccount) {
            if (interestRate > 0) savingsAccount.setAnnualInterestRate(interestRate);
        }
        accountRepository.put(account.getAccountNumber(), account);
        return account;
    }

    @Override
    public Account createCurrentAccount(Customer customer, double initialDeposit, double overdraftLimit)
            throws SmartBankException {
        if (customer == null) {
            throw new SmartBankException("Customer details are mandatory.");
        }
        Account account = AccountFactory.createAccount("CURRENT", customer, initialDeposit, "1234");
        if (account instanceof CurrentAccount currentAccount) {
            if (overdraftLimit >= 0) currentAccount.setOverdraftLimit(overdraftLimit);
        }
        accountRepository.put(account.getAccountNumber(), account);
        return account;
    }

    @Override
    public Account getAccount(String accountNumber) throws AccountNotFoundException {
        if (accountNumber == null || accountNumber.trim().isEmpty()) {
            throw new AccountNotFoundException("EMPTY_ID");
        }
        Account account = accountRepository.get(accountNumber.trim().toUpperCase());
        if (account == null) {
            throw new AccountNotFoundException(accountNumber);
        }
        return account;
    }

    @Override
    public List<Account> getAllAccounts() {
        return new ArrayList<>(accountRepository.values());
    }

    @Override
    public void deposit(String accountNumber, double amount, String description) throws SmartBankException {
        Account account = getAccount(accountNumber);
        account.deposit(amount, description);
    }

    @Override
    public void withdraw(String accountNumber, double amount, String description) throws SmartBankException {
        Account account = getAccount(accountNumber);
        account.withdraw(amount, description);
    }

    @Override
    public void transfer(String fromAccountNumber, String toAccountNumber, double amount, String description)
            throws SmartBankException {
        Account fromAccount = getAccount(fromAccountNumber);
        Account toAccount = getAccount(toAccountNumber);

        // Lock ordering prevents deadlocks during concurrent transfers
        Account firstLock = fromAccount.getAccountNumber().compareTo(toAccount.getAccountNumber()) < 0 ? fromAccount : toAccount;
        Account secondLock = firstLock == fromAccount ? toAccount : fromAccount;

        synchronized (firstLock) {
            synchronized (secondLock) {
                fromAccount.transfer(toAccount, amount, description);
            }
        }
    }

    @Override
    public void applyInterestToAllAccounts() {
        InterestCalculator.processBatchInterest(accountRepository.values());
    }

    @Override
    public List<Transaction> getTransactionHistory(String accountNumber) {
        try {
            Account account = getAccount(accountNumber);
            return account.getTransactions();
        } catch (AccountNotFoundException e) {
            return Collections.emptyList();
        }
    }

    @Override
    public List<Transaction> getAllTransactions() {
        List<Transaction> all = new ArrayList<>();
        for (Account acc : accountRepository.values()) {
            all.addAll(acc.getTransactions());
        }
        all.sort(Comparator.comparing(Transaction::getTimestamp).reversed());
        return all;
    }

    @Override
    public double calculateTotalDeposited(String accountNumber) {
        return getTransactionHistory(accountNumber).stream()
                .filter(t -> t.getType() == TransactionType.DEPOSIT || t.getType() == TransactionType.TRANSFER_IN || t.getType() == TransactionType.INTEREST_CREDIT)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    @Override
    public double calculateTotalWithdrawn(String accountNumber) {
        return getTransactionHistory(accountNumber).stream()
                .filter(t -> t.getType() == TransactionType.WITHDRAWAL || t.getType() == TransactionType.TRANSFER_OUT || t.getType() == TransactionType.FEE)
                .mapToDouble(Transaction::getAmount)
                .sum();
    }

    public double getTotalBankAssets() {
        return accountRepository.values().stream()
                .mapToDouble(Account::getBalance)
                .sum();
    }

    public int getTotalAccountsCount() {
        return accountRepository.size();
    }

    public List<Account> findAccountsByCustomer(String customerIdOrName) {
        if (customerIdOrName == null || customerIdOrName.trim().isEmpty()) {
            return Collections.emptyList();
        }
        String query = customerIdOrName.trim().toLowerCase();
        return accountRepository.values().stream()
                .filter(acc -> acc.getCustomer().getCustomerId().toLowerCase().contains(query)
                        || acc.getCustomer().getFullName().toLowerCase().contains(query))
                .collect(Collectors.toList());
    }
}
