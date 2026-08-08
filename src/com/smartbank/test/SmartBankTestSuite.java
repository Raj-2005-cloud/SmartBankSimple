package com.smartbank.test;

import com.smartbank.exception.InsufficientFundsException;
import com.smartbank.exception.InvalidAmountException;
import com.smartbank.exception.SmartBankException;
import com.smartbank.interfaces.InterestBearing;
import com.smartbank.model.Account;
import com.smartbank.model.CurrentAccount;
import com.smartbank.model.Customer;
import com.smartbank.model.SavingsAccount;
import com.smartbank.model.Transaction;
import com.smartbank.model.TransactionType;
import com.smartbank.service.AccountFactory;
import com.smartbank.service.BankManager;

import java.util.List;

/**
 * Automated Test Suite verifying all OOP principles and banking business logic.
 * Runs standalone without external dependencies.
 */
public class SmartBankTestSuite {
    private int passedTests = 0;
    private int failedTests = 0;

    public static void main(String[] args) {
        new SmartBankTestSuite().runAllTests();
    }

    public boolean runAllTests() {
        System.out.println("===============================================================");
        System.out.println("            RUNNING SMARTBANK JAVA OOP TEST SUITE              ");
        System.out.println("===============================================================");

        testEncapsulationAndDefensiveCopying();
        testInheritanceAndPolymorphism();
        testDepositValidation();
        testSavingsAccountWithdrawalAndMinBalance();
        testCurrentAccountOverdraft();
        testTransferBetweenAccounts();
        testInterestAccrual();
        testAccountFactory();
        testBankManagerSeedData();

        System.out.println("===============================================================");
        System.out.printf("  TEST RESULTS: %d PASSED | %d FAILED\n", passedTests, failedTests);
        if (failedTests == 0) {
            System.out.println("  🎉 ALL OOP ARCHITECTURAL TESTS PASSED SUCCESSFULLY!       ");
        } else {
            System.out.println("  ❌ SOME TESTS FAILED. PLEASE REVIEW OUTPUT ABOVE.         ");
        }
        System.out.println("===============================================================");

        return failedTests == 0;
    }

    private void assertTrue(String testName, boolean condition, String message) {
        if (condition) {
            System.out.printf("  [PASS] %s\n", testName);
            passedTests++;
        } else {
            System.err.printf("  [FAIL] %s - %s\n", testName, message);
            failedTests++;
        }
    }

    private void testEncapsulationAndDefensiveCopying() {
        try {
            Customer cust = new Customer("CUST-TEST", "Alice Smith", "alice@test.com", "12345", "Test City");
            SavingsAccount sa = new SavingsAccount("SB-TEST-1", cust, 5000.0, "1234", 5.0, 1000.0);

            // Verify PIN encapsulation
            boolean pinCorrect = sa.verifyPin("1234");
            boolean pinWrong = !sa.verifyPin("9999");
            assertTrue("Encapsulation - PIN Verification", pinCorrect && pinWrong, "PIN verification failed");

            // Verify defensive copying of transaction list
            List<Transaction> txns = sa.getTransactions();
            boolean threwOnModify = false;
            try {
                txns.add(new Transaction(sa.getAccountNumber(), TransactionType.DEPOSIT, 9999, 9999, "Hack"));
            } catch (UnsupportedOperationException e) {
                threwOnModify = true;
            }
            assertTrue("Encapsulation - Transaction List Immutability", threwOnModify,
                    "Transactions list should be unmodifiable from outside.");

        } catch (Exception e) {
            assertTrue("Encapsulation Test", false, "Exception thrown: " + e.getMessage());
        }
    }

    private void testInheritanceAndPolymorphism() {
        try {
            Customer cust = new Customer("CUST-TEST-2", "Bob Johnson", "bob@test.com", "55555", "Test City");
            Account acc1 = new SavingsAccount("SB-TEST-2", cust, 10000.0, "1234");
            Account acc2 = new CurrentAccount("CA-TEST-2", cust, 5000.0, "1234", 10000.0);

            // Verify Polymorphism: Base class references behaving polymorphically
            assertTrue("Inheritance - Base Account Type", acc1 instanceof Account && acc2 instanceof Account,
                    "Both should be instances of Account");
            assertTrue("Polymorphism - Dynamic Account Type Method",
                    "SAVINGS".equals(acc1.getAccountType()) && "CURRENT".equals(acc2.getAccountType()),
                    "Account types do not match expected polymorphic return");

        } catch (Exception e) {
            assertTrue("Inheritance/Polymorphism Test", false, "Exception thrown: " + e.getMessage());
        }
    }

    private void testDepositValidation() {
        try {
            Customer cust = new Customer("CUST-3", "Charlie", "charlie@test.com", "777", "Test City");
            SavingsAccount sa = new SavingsAccount("SB-TEST-3", cust, 1000.0, "1234");

            sa.deposit(500.0);
            assertTrue("Deposit - Balance Increase", sa.getBalance() == 1500.0, "Expected balance 1500, got " + sa.getBalance());

            boolean rejectedNegative = false;
            try {
                sa.deposit(-200.0);
            } catch (InvalidAmountException e) {
                rejectedNegative = true;
            }
            assertTrue("Deposit - Negative Amount Rejection", rejectedNegative, "Should reject negative deposits");

        } catch (Exception e) {
            assertTrue("Deposit Validation Test", false, "Exception: " + e.getMessage());
        }
    }

    private void testSavingsAccountWithdrawalAndMinBalance() {
        try {
            Customer cust = new Customer("CUST-4", "David", "david@test.com", "888", "Test City");
            SavingsAccount sa = new SavingsAccount("SB-TEST-4", cust, 5000.0, "1234", 4.0, 1000.0);

            // Valid withdrawal (remaining 2000 >= 1000 min balance)
            sa.withdraw(3000.0);
            assertTrue("Savings - Valid Withdrawal", sa.getBalance() == 2000.0, "Expected balance 2000, got " + sa.getBalance());

            // Invalid withdrawal that would breach minimum balance (trying to withdraw 1500, leaving 500 < 1000)
            boolean rejectedMinBal = false;
            try {
                sa.withdraw(1500.0);
            } catch (InsufficientFundsException e) {
                rejectedMinBal = true;
            }
            assertTrue("Savings - Minimum Balance Enforcement", rejectedMinBal, "Should enforce minimum balance");

        } catch (Exception e) {
            assertTrue("Savings Account Test", false, "Exception: " + e.getMessage());
        }
    }

    private void testCurrentAccountOverdraft() {
        try {
            Customer cust = new Customer("CUST-5", "Emma", "emma@test.com", "999", "Test City");
            CurrentAccount ca = new CurrentAccount("CA-TEST-5", cust, 2000.0, "1234", 5000.0);

            // Withdraw more than balance, utilizing overdraft (withdraw 4000 from 2000 balance -> balance becomes -2000)
            ca.withdraw(4000.0);
            assertTrue("Current - Overdraft Withdrawal Allowed", ca.getBalance() == -2000.0,
                    "Expected balance -2000, got " + ca.getBalance());
            assertTrue("Current - Remaining Overdraft Calculation", ca.getAvailableOverdraft() == 3000.0,
                    "Expected available overdraft 3000, got " + ca.getAvailableOverdraft());

            // Try to withdraw more than remaining overdraft (try to withdraw 4000 when available is 3000)
            boolean rejectedOverdraft = false;
            try {
                ca.withdraw(4000.0);
            } catch (InsufficientFundsException e) {
                rejectedOverdraft = true;
            }
            assertTrue("Current - Overdraft Limit Enforcement", rejectedOverdraft, "Should reject withdrawal exceeding overdraft limit");

        } catch (Exception e) {
            assertTrue("Current Account Overdraft Test", false, "Exception: " + e.getMessage());
        }
    }

    private void testTransferBetweenAccounts() {
        try {
            Customer cust1 = new Customer("CUST-6A", "Frank", "f@test.com", "111", "City");
            Customer cust2 = new Customer("CUST-6B", "Grace", "g@test.com", "222", "City");

            SavingsAccount from = new SavingsAccount("SB-FROM", cust1, 10000.0, "1234", 4.0, 1000.0);
            SavingsAccount to = new SavingsAccount("SB-TO", cust2, 2000.0, "1234", 4.0, 1000.0);

            from.transfer(to, 3000.0, "Rent Payment");

            assertTrue("Transfer - Sender Deducted", from.getBalance() == 7000.0, "Expected sender balance 7000, got " + from.getBalance());
            assertTrue("Transfer - Recipient Credited", to.getBalance() == 5000.0, "Expected recipient balance 5000, got " + to.getBalance());

        } catch (Exception e) {
            assertTrue("Transfer Test", false, "Exception: " + e.getMessage());
        }
    }

    private void testInterestAccrual() {
        try {
            Customer cust = new Customer("CUST-7", "Hannah", "h@test.com", "333", "City");
            SavingsAccount sa = new SavingsAccount("SB-INT", cust, 10000.0, "1234", 5.0, 1000.0);

            // 5% of 10000 = 500
            double interest = sa.applyInterest();
            assertTrue("Interest - Calculation Accuracy", interest == 500.0, "Expected interest 500, got " + interest);
            assertTrue("Interest - Balance Credited", sa.getBalance() == 10500.0, "Expected balance 10500, got " + sa.getBalance());

        } catch (Exception e) {
            assertTrue("Interest Test", false, "Exception: " + e.getMessage());
        }
    }

    private void testAccountFactory() {
        try {
            Customer cust = new Customer("CUST-8", "Ian", "ian@test.com", "444", "City");

            Account sa = AccountFactory.createAccount("SAVINGS", cust, 5000.0, "1234");
            Account ca = AccountFactory.createAccount("CURRENT", cust, 8000.0, "1234");

            assertTrue("Factory - Savings Creation", sa instanceof SavingsAccount, "Should create SavingsAccount");
            assertTrue("Factory - Current Creation", ca instanceof CurrentAccount, "Should create CurrentAccount");

        } catch (Exception e) {
            assertTrue("Account Factory Test", false, "Exception: " + e.getMessage());
        }
    }

    private void testBankManagerSeedData() {
        try {
            BankManager bm = new BankManager();
            Account rajSavings = bm.getAccount("SB-1001");
            assertTrue("BankManager - Seed Account SB-1001 Exists", rajSavings != null, "SB-1001 should exist");
            assertTrue("BankManager - Initial Balance ₹10,000", rajSavings.getBalance() == 10000.0,
                    "Expected initial balance 10000, got " + rajSavings.getBalance());
        } catch (Exception e) {
            assertTrue("BankManager Seed Data Test", false, "Exception: " + e.getMessage());
        }
    }
}
