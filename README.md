# Bank Management System

A console-based Bank Account and Transaction Management System written in Core Java. Built incrementally across Week 1 (core accounts and banking operations) and Week 2 (transaction history and persistent text-file storage), it demonstrates Object-Oriented Programming (OOP), Java Collections (`ArrayList`, `List`), `enum` types, `java.time.LocalDateTime`, `Scanner` console I/O, input validation, and file I/O exception handling.

## Features

- **Open Bank Accounts**: Create new accounts with automatic, unique account numbers starting from `1001`.
- **Deposit & Withdraw Funds**: Validate positive transaction amounts, prevent overdrafts, and format balances to two decimal places.
- **List All Accounts**: Display all registered accounts with their account number, holder name, and formatted balance.
- **Transaction History & Statements**:
  - Automatically record `DEPOSIT` and `WITHDRAWAL` transactions with timestamps (`LocalDateTime.now()`).
  - Exclude failed deposits and withdrawals from transaction history.
  - View account statements sorted from oldest to newest.
- **Persistent File Storage (`accounts.txt`)**:
  - Automatically load saved accounts and transaction histories on startup.
  - Automatically save accounts and transaction histories on normal exit (option `6`).
  - Safely escape special characters (such as `|` and `%`) in account holder names.
  - Handle missing or corrupted files gracefully without crashing or silently overwriting valid saved data.
- **Robust Input Handling**: Gracefully handle blank names, invalid account numbers, invalid menu choices (`1-6`), and non-numeric inputs.

## Technologies Used

- **Core Java** (JDK 8 or higher; verified with JDK 25)
- **Object-Oriented Programming (OOP)** (`Transaction`, `Account`, `FileStorage`, `Bank`, `Main`)
- **Java Collections Framework** (`List`, `ArrayList`, `Collections.unmodifiableList`)
- **Date & Time API** (`java.time.LocalDateTime`, `java.time.format.DateTimeFormatter`)
- **File I/O** (`BufferedReader`, `BufferedWriter`, `FileReader`, `FileWriter`, `IOException`)
- **Console I/O & Exception Handling** (`Scanner`, `IllegalArgumentException`, `NumberFormatException`)

## Project Structure

```text
Bank-Management-System/
│
├── Account.java
├── Bank.java
├── Transaction.java
├── FileStorage.java
├── Main.java
├── README.md
└── .gitignore
```

## Prerequisites

- **Java Development Kit (JDK)** installed (JDK 8 or higher).
- Verify installation in your terminal:

```bash
javac -version
java -version
```

## How to Compile and Run

### Using Any Terminal (Command Prompt, PowerShell, Bash)

1. Navigate to the project root directory:

```bash
cd Bank-Management-System
```

2. Compile all Java source files into the `out` directory:

```bash
javac -d out *.java
```

3. Run the application:

```bash
java -cp out Main
```

### Using VS Code Terminal

1. Open the `Bank-Management-System` folder in **Visual Studio Code**.
2. Open the integrated terminal via **Terminal -> New Terminal**.
3. Ensure the terminal is in the project root directory.
4. Compile the source files:

```powershell
javac -d out *.java
```

5. Run the application:

```powershell
java -cp out Main
```

## Transaction History

- Every `Account` maintains an internal `List<Transaction>` initialized when the account is created or restored.
- Each `Transaction` stores a `Transaction.Type` (`DEPOSIT` or `WITHDRAWAL`), a positive `amount`, and a `LocalDateTime` timestamp.
- Only successful `deposit(...)` and `withdraw(...)` calls append a `Transaction` to the list; failed attempts never appear in statements.
- Selecting **5. View Transaction Statement** prompts for an account number and calls `account.printStatement()`, displaying transactions in chronological order (oldest to newest), or a friendly message if no transactions exist.
- `Account.getTransactions()` returns `Collections.unmodifiableList(...)` so callers cannot modify history externally.

## File Storage (`accounts.txt`)

`FileStorage` persists accounts and transactions in a readable line-based text format using `BufferedWriter`/`FileWriter` and `BufferedReader`/`FileReader`:

```text
ACCOUNT|1001|Alice Johnson|1550.25
TX|DEPOSIT|1500.50|2026-12-15T10:50:53.811546900
TX|DEPOSIT|250.00|2026-12-15T10:51:20.812791900
TX|WITHDRAWAL|400.25|2026-12-15T10:52:10.812791900
```

- **Special Character Safety**: Reserved characters in holder names (`%`, `|`, `\n`, `\r`) are escaped when writing and restored when reading so names containing symbols or `|` never break the record structure.
- **Account Number Continuity**: On startup, `Bank.restoreAccounts(...)` preserves saved account numbers and updates `nextAccountNumber` to one past the highest loaded account number.
- **Fault Tolerance**:
  - Missing `accounts.txt`: starts cleanly with an empty bank and creates the file when exiting normally.
  - Corrupted lines: logs clear warnings, skips invalid records safely without crashing, and skips automatic overwrite on exit so existing saved data is not silently lost.

## Testing Scenarios

The following Week 1 and Week 2 scenarios have been tested:

1. **Create multiple accounts**: Created multiple accounts and tested special characters in account holder names.
2. **Deposit money successfully**: Deposited funds into multiple accounts and verified updated balances.
3. **Withdraw money successfully**: Withdrew valid amounts and verified remaining balances.
4. **Verify successful transactions in statements**: Checked that `DEPOSIT` and `WITHDRAWAL` entries with timestamps appear in `View Transaction Statement`.
5. **Verify failed transactions are excluded**: Attempted invalid deposits, withdrawals, and overdrafts; confirmed failed transactions were not recorded in statements.
6. **Verify chronological order**: Confirmed multiple transactions print from oldest to newest.
7. **Verify per-account history isolation**: Confirmed each account displays only its own transactions and an empty-state message when no transactions exist.
8. **Exit and restart**: Exited via option `6`, confirmed `accounts.txt` was written, and restarted the application.
9. **Verify restored accounts and balances**: Listed accounts after restart and verified saved account information and balances.
10. **Verify restored transaction histories**: Viewed statements after restart and confirmed previous transactions and timestamps were restored.
11. **Verify missing `accounts.txt` handling**: Started with no `accounts.txt` file and verified a friendly startup message without a crash.
12. **Verify corrupted file handling**: Tested unknown record formats and invalid account numbers; verified valid records loaded safely and the corrupted test file was not overwritten on exit.
13. **Verify input validation**: Tested blank-name rejection, invalid account lookup, invalid menu options, and non-numeric input handling.

---

**Developed using Core Java | Week 1 & Week 2 Project**
