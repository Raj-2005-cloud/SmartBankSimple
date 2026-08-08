package com.smartbank.interfaces;

import com.smartbank.model.Transaction;
import java.util.List;

/**
 * Interface defining query and retrieval capabilities for transaction logs.
 */
public interface ITransactionService {
    List<Transaction> getTransactionHistory(String accountNumber);
    List<Transaction> getAllTransactions();
    double calculateTotalDeposited(String accountNumber);
    double calculateTotalWithdrawn(String accountNumber);
}
