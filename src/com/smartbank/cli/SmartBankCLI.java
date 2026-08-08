package com.smartbank.cli;

import com.smartbank.exception.SmartBankException;
import com.smartbank.model.Account;
import com.smartbank.model.Customer;
import com.smartbank.model.Transaction;
import com.smartbank.service.BankManager;

import java.util.List;
import java.util.Scanner;

/**
 * Interactive Console Interface for SmartBank.
 * Allows interactive banking operations from the command line while exercising OOP principles.
 */
public class SmartBankCLI {
    private final BankManager bankManager;
    private final Scanner scanner;
    private Account currentAccount;

    public SmartBankCLI(BankManager bankManager) {
        this.bankManager = bankManager;
        this.scanner = new Scanner(System.in);
        // Default to the first account (Raj's Savings Account SB-1001 with ₹10,000)
        try {
            this.currentAccount = bankManager.getAccount("SB-1001");
        } catch (SmartBankException e) {
            List<Account> accounts = bankManager.getAllAccounts();
            if (!accounts.isEmpty()) {
                this.currentAccount = accounts.get(0);
            }
        }
    }

    public void start() {
        System.out.println("===============================================================");
        System.out.println("          WELCOME TO SMARTBANK ENTERPRISE (JAVA OOP)           ");
        System.out.println("===============================================================");

        boolean running = true;
        while (running) {
            printCurrentAccountBanner();
            printMenu();
            System.out.print("👉 Select an option (0-9): ");
            String input = scanner.nextLine().trim();

            switch (input) {
                case "1":
                    handleViewBalance();
                    break;
                case "2":
                    handleDeposit();
                    break;
                case "3":
                    handleWithdraw();
                    break;
                case "4":
                    handleTransfer();
                    break;
                case "5":
                    handleApplyInterest();
                    break;
                case "6":
                    handleViewStatement();
                    break;
                case "7":
                    handleSwitchOrCreateAccount();
                    break;
                case "8":
                    handleBankOverview();
                    break;
                case "9":
                    handleCreateNewAccount();
                    break;
                case "0":
                    System.out.println("\n👋 Thank you for banking with SmartBank. Have a great day!");
                    running = false;
                    break;
                default:
                    System.out.println("❌ Invalid option. Please enter a number between 0 and 9.");
            }

            if (running) {
                System.out.println("\nPress [ENTER] to return to main menu...");
                scanner.nextLine();
            }
        }
    }

    private void printCurrentAccountBanner() {
        System.out.println("\n" + "-".repeat(63));
        if (currentAccount != null) {
            System.out.printf("👤 Active Account : [%s] %s | Holder: %s\n",
                    currentAccount.getAccountType(), currentAccount.getAccountNumber(), currentAccount.getCustomer().getFullName());
            System.out.printf("💰 Current Balance: ₹%.2f\n", currentAccount.getBalance());
        } else {
            System.out.println("⚠️  No active account selected.");
        }
        System.out.println("-".repeat(63));
    }

    private void printMenu() {
        System.out.println("1. 📊 View Account Details");
        System.out.println("2. 💵 Deposit Funds");
        System.out.println("3. 💸 Withdraw Funds");
        System.out.println("4. 🔄 Transfer Money to Another Account");
        System.out.println("5. 📈 Apply Interest (Polymorphic Calculation)");
        System.out.println("6. 📜 View Full Account Statement");
        System.out.println("7. 🔁 Switch Active Account");
        System.out.println("8. 🏦 Bank-Wide Asset Overview");
        System.out.println("9. ➕ Open New Bank Account (Savings/Current)");
        System.out.println("0. 🚪 Exit");
        System.out.println("-".repeat(63));
    }

    private void handleViewBalance() {
        if (currentAccount == null) return;
        System.out.println("\n--- ACCOUNT DETAILS ---");
        System.out.println(currentAccount.generateAccountSummary());
    }

    private void handleDeposit() {
        if (currentAccount == null) return;
        System.out.print("Enter deposit amount (₹): ");
        try {
            double amount = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter remarks/description (optional): ");
            String desc = scanner.nextLine().trim();
            if (desc.isEmpty()) desc = "Direct Cash Deposit";

            bankManager.deposit(currentAccount.getAccountNumber(), amount, desc);
            System.out.printf("✅ Successfully deposited ₹%.2f. New Balance: ₹%.2f\n", amount, currentAccount.getBalance());
        } catch (NumberFormatException e) {
            System.out.println("❌ Error: Invalid numerical amount entered.");
        } catch (SmartBankException e) {
            System.out.println("❌ Deposit Failed: " + e.getMessage());
        }
    }

    private void handleWithdraw() {
        if (currentAccount == null) return;
        System.out.print("Enter withdrawal amount (₹): ");
        try {
            double amount = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter remarks/description (optional): ");
            String desc = scanner.nextLine().trim();
            if (desc.isEmpty()) desc = "ATM Cash Withdrawal";

            bankManager.withdraw(currentAccount.getAccountNumber(), amount, desc);
            System.out.printf("✅ Successfully withdrawn ₹%.2f. New Balance: ₹%.2f\n", amount, currentAccount.getBalance());
        } catch (NumberFormatException e) {
            System.out.println("❌ Error: Invalid numerical amount entered.");
        } catch (SmartBankException e) {
            System.out.println("❌ Withdrawal Failed: " + e.getMessage());
        }
    }

    private void handleTransfer() {
        if (currentAccount == null) return;
        System.out.println("\nAvailable target accounts:");
        for (Account acc : bankManager.getAllAccounts()) {
            if (!acc.getAccountNumber().equals(currentAccount.getAccountNumber())) {
                System.out.printf(" - %s (%s - %s)\n", acc.getAccountNumber(), acc.getAccountType(), acc.getCustomer().getFullName());
            }
        }
        System.out.print("\nEnter recipient Account Number: ");
        String targetAccNo = scanner.nextLine().trim();

        System.out.print("Enter transfer amount (₹): ");
        try {
            double amount = Double.parseDouble(scanner.nextLine().trim());
            System.out.print("Enter transfer note (optional): ");
            String note = scanner.nextLine().trim();
            if (note.isEmpty()) note = "P2P Fund Transfer";

            bankManager.transfer(currentAccount.getAccountNumber(), targetAccNo, amount, note);
            System.out.printf("✅ Transfer of ₹%.2f to %s successful! Your new balance: ₹%.2f\n",
                    amount, targetAccNo, currentAccount.getBalance());
        } catch (NumberFormatException e) {
            System.out.println("❌ Error: Invalid numerical amount entered.");
        } catch (SmartBankException e) {
            System.out.println("❌ Transfer Failed: " + e.getMessage());
        }
    }

    private void handleApplyInterest() {
        System.out.println("\nApplying interest to all eligible interest-bearing accounts...");
        bankManager.applyInterestToAllAccounts();
        System.out.println("✅ Interest calculation and crediting complete!");
        if (currentAccount != null) {
            System.out.printf("Active Account Balance is now: ₹%.2f\n", currentAccount.getBalance());
        }
    }

    private void handleViewStatement() {
        if (currentAccount == null) return;
        System.out.println(currentAccount.generateStatement());
    }

    private void handleSwitchOrCreateAccount() {
        System.out.println("\n--- EXISTING ACCOUNTS ---");
        List<Account> accounts = bankManager.getAllAccounts();
        for (int i = 0; i < accounts.size(); i++) {
            Account acc = accounts.get(i);
            String marker = (currentAccount != null && acc.getAccountNumber().equals(currentAccount.getAccountNumber())) ? "⭐ [ACTIVE]" : "";
            System.out.printf("%d. %s %s\n", (i + 1), acc.generateAccountSummary(), marker);
        }

        System.out.print("\nEnter Account Number or Index to switch: ");
        String selection = scanner.nextLine().trim();
        try {
            int index = Integer.parseInt(selection) - 1;
            if (index >= 0 && index < accounts.size()) {
                currentAccount = accounts.get(index);
                System.out.printf("✅ Switched to account %s (%s)\n", currentAccount.getAccountNumber(), currentAccount.getCustomer().getFullName());
                return;
            }
        } catch (NumberFormatException ignored) {
        }

        try {
            currentAccount = bankManager.getAccount(selection);
            System.out.printf("✅ Switched to account %s (%s)\n", currentAccount.getAccountNumber(), currentAccount.getCustomer().getFullName());
        } catch (SmartBankException e) {
            System.out.println("❌ Error: " + e.getMessage());
        }
    }

    private void handleCreateNewAccount() {
        System.out.println("\n--- OPEN NEW BANK ACCOUNT ---");
        System.out.print("Enter Customer Full Name: ");
        String name = scanner.nextLine().trim();
        if (name.isEmpty()) {
            System.out.println("❌ Name cannot be empty.");
            return;
        }

        System.out.print("Enter Email Address: ");
        String email = scanner.nextLine().trim();
        System.out.print("Enter Phone Number: ");
        String phone = scanner.nextLine().trim();

        System.out.print("Choose Account Type (1. Savings / 2. Current): ");
        String typeChoice = scanner.nextLine().trim();

        System.out.print("Enter Initial Deposit (₹): ");
        try {
            double initialDeposit = Double.parseDouble(scanner.nextLine().trim());
            Customer customer = new Customer("CUST-" + (100 + bankManager.getAllAccounts().size() + 1), name, email, phone, "Registered via CLI");

            Account newAcc;
            if ("2".equals(typeChoice) || typeChoice.equalsIgnoreCase("CURRENT")) {
                newAcc = bankManager.createCurrentAccount(customer, initialDeposit, 10000.0);
            } else {
                newAcc = bankManager.createSavingsAccount(customer, initialDeposit, 4.5, 1000.0);
            }

            this.currentAccount = newAcc;
            System.out.printf("🎉 Account successfully opened! Account Number: %s\n", newAcc.getAccountNumber());
        } catch (NumberFormatException e) {
            System.out.println("❌ Invalid initial deposit amount.");
        } catch (SmartBankException e) {
            System.out.println("❌ Account creation failed: " + e.getMessage());
        }
    }

    private void handleBankOverview() {
        System.out.println("\n===============================================================");
        System.out.printf("               %s - OVERVIEW\n", bankManager.getBankName().toUpperCase());
        System.out.println("===============================================================");
        System.out.printf("Total Accounts Managed : %d\n", bankManager.getTotalAccountsCount());
        System.out.printf("Total Bank Assets      : ₹%.2f\n", bankManager.getTotalBankAssets());
        System.out.println("---------------------------------------------------------------");
        System.out.println("RECENT BANK-WIDE TRANSACTIONS:");
        List<Transaction> txns = bankManager.getAllTransactions();
        if (txns.isEmpty()) {
            System.out.println("  (No transactions logged yet)");
        } else {
            int limit = Math.min(txns.size(), 8);
            for (int i = 0; i < limit; i++) {
                Transaction t = txns.get(i);
                System.out.printf("  [%s] %s | %s | %s₹%.2f | Acc: %s\n",
                        t.getFormattedTimestamp(), t.getId(), t.getType().getDisplayName(),
                        t.getType().getSymbol(), t.getAmount(), t.getAccountNumber());
            }
        }
        System.out.println("===============================================================");
    }
}
