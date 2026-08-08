package com.smartbank.exception;

/**
 * Exception thrown when an operation refers to an account number that does not exist in the bank.
 */
public class AccountNotFoundException extends SmartBankException {
    private final String accountNumber;

    public AccountNotFoundException(String accountNumber) {
        super("Account with number '" + accountNumber + "' was not found.", "ACCOUNT_NOT_FOUND");
        this.accountNumber = accountNumber;
    }

    public String getAccountNumber() {
        return accountNumber;
    }
}
