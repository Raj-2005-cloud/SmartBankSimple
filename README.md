# 🏦 SmartBank Enterprise (Java OOP Edition)

An enterprise-grade, clean-architecture banking platform implemented in **pure Java 17**, refactored from a simple script into a robust system strictly implementing all core **Object-Oriented Programming (OOP)** principles.

---

## 🌟 Core OOP Principles Applied

```mermaid
classDiagram
    class Reportable {
        <<interface>>
        +generateAccountSummary() String
        +generateStatement() String
    }

    class InterestBearing {
        <<interface>>
        +getAnnualInterestRate() double
        +calculateInterest() double
        +applyInterest() double
    }

    class Account {
        <<abstract>>
        -String accountNumber
        -Customer customer
        #double balance
        -String pin
        -List~Transaction~ transactions
        +deposit(double amount)
        +withdraw(double amount, String desc)*
        +transfer(Account target, double amount, String desc)
        +getTransactions() List~Transaction~
    }

    class SavingsAccount {
        -double annualInterestRate
        -double minimumBalance
        +withdraw(double amount, String desc)
        +calculateInterest() double
        +applyInterest() double
    }

    class CurrentAccount {
        -double overdraftLimit
        +withdraw(double amount, String desc)
        +getAvailableOverdraft() double
    }

    class Transaction {
        <<immutable>>
        -String id
        -TransactionType type
        -double amount
        -double balanceAfter
        -LocalDateTime timestamp
    }

    Reportable <|.. Account
    Account <|-- SavingsAccount
    Account <|-- CurrentAccount
    InterestBearing <|.. SavingsAccount
    Account o-- Transaction
```

### 1. 🔒 Encapsulation
- **Private Fields**: Balances, account numbers, customer credentials, and transaction histories are strictly encapsulated.
- **Defensive Copying**: The `getTransactions()` method returns an unmodifiable list copy (`Collections.unmodifiableList`), preventing external tampering with ledger entries.
- **Data Validation**: Strict boundary checks (positive deposit/withdraw amounts, PIN validation).

### 2. 🧬 Inheritance
- **Abstract Base Class**: `Account.java` encapsulates common attributes (`accountNumber`, `balance`, `customer`, `transactions`).
- **Subclasses**:
  - `SavingsAccount.java`: Extends `Account` and implements interest calculations with minimum balance constraints.
  - `CurrentAccount.java`: Extends `Account` and adds configurable overdraft limit protection.

### 3. 🎭 Polymorphism
- **Method Overriding**:
  - `SavingsAccount.withdraw()` enforces that `balance - amount >= minimumBalance`.
  - `CurrentAccount.withdraw()` permits negative balances up to `balance + overdraftLimit`.
- **Method Overloading**:
  - `deposit(double amount)` and `deposit(double amount, String description)`.
- **Interface-based Polymorphic Dispatch**:
  - `InterestCalculator.processBatchInterest()` iterates over accounts and dynamically triggers interest calculations only on instances implementing `InterestBearing`.

### 4. 🏛️ Abstraction
- **Interfaces**:
  - `IBankService`: Defines domain-level banking contracts (`createAccount`, `deposit`, `withdraw`, `transfer`).
  - `ITransactionService`: Defines transaction auditing and ledger retrieval.
  - `InterestBearing` & `Reportable`: Segregate account capabilities cleanly (Interface Segregation Principle).
- **Design Patterns**:
  - **Factory Pattern**: `AccountFactory` instantiates concrete account subclasses.
  - **Immutable Value Object**: `Transaction` is a final, immutable audit record.

---

## 📁 Project Structure

```
SmartBankSimple/
├── src/
│   └── com/
│       └── smartbank/
│           ├── Main.java                        # Universal Application Launcher
│           ├── model/
│           │   ├── Account.java                 # Abstract Base Class
│           │   ├── SavingsAccount.java          # Inherits Account + implements InterestBearing
│           │   ├── CurrentAccount.java          # Inherits Account with Overdraft facility
│           │   ├── Customer.java                # Encapsulated Customer Model
│           │   ├── Transaction.java             # Immutable Transaction Record
│           │   └── TransactionType.java         # Transaction Category Enum
│           ├── interfaces/
│           │   ├── IBankService.java            # Banking operations interface
│           │   ├── ITransactionService.java      # Transaction query interface
│           │   ├── InterestBearing.java         # Interest calculation contract
│           │   └── Reportable.java              # Bank statement contract
│           ├── exception/
│           │   ├── SmartBankException.java       # Base custom checked exception
│           │   ├── InsufficientFundsException.java
│           │   ├── InvalidAmountException.java
│           │   ├── AccountNotFoundException.java
│           │   └── AuthenticationException.java
│           ├── service/
│           │   ├── BankManager.java             # Core banking business logic orchestrator
│           │   ├── AccountFactory.java          # Factory for creating accounts
│           │   └── InterestCalculator.java      # Polymorphic interest service
│           ├── cli/
│           │   └── SmartBankCLI.java            # Interactive Terminal Banking UI
│           ├── web/
│           │   ├── SmartBankWebServer.java      # Pure Java 17 HTTP Server
│           │   ├── ApiHandler.java              # REST JSON API routes
│           │   └── StaticFileHandler.java       # Static asset serving
│           └── test/
│               └── SmartBankTestSuite.java      # Automated OOP unit tests & validation
├── web/
│   ├── index.html                               # Modern landing page
│   ├── dashboard.html                           # Glassmorphic Web Dashboard
│   ├── style.css                                # Dark mode UI with animations
│   └── app.js                                   # Fetch API integration
├── build.bat                                    # One-click compile script
├── run-cli.bat                                  # Launch Interactive Console App
├── run-web.bat                                  # Launch Web Server on port 8080
├── run-tests.bat                                # Run Automated OOP Test Suite
└── README.md                                    # This documentation
```

---

## 🚀 How to Build and Run

### Prerequisites
- **Java Development Kit (JDK 17 or higher)** installed.
- No external libraries or Maven/Gradle required!

### Step 1: Compile the Project
Run the build script or use `javac`:
```bash
.\build.bat
```
*Or manually:*
```bash
javac -d bin -sourcepath src src/com/smartbank/Main.java src/com/smartbank/*/*.java
```

---

### Step 2: Run in Any Mode

#### Mode A: Launch Web Server & Dashboard
```bash
.\run-web.bat
```
*Or manually:*
```bash
java -cp bin com.smartbank.Main --web
```
Open **[http://localhost:8080](http://localhost:8080)** in your browser!

#### Mode B: Launch Interactive Terminal CLI
```bash
.\run-cli.bat
```
*Or manually:*
```bash
java -cp bin com.smartbank.Main --cli
```

#### Mode C: Run the Automated OOP Test Suite
```bash
.\run-tests.bat
```
*Or manually:*
```bash
java -cp bin com.smartbank.Main --test
```
