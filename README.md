# Bank Management System

A console-based Bank Account and Transaction Management System written in Core Java. It demonstrates Object-Oriented Programming (OOP) principles, `ArrayList` collection management, `Scanner`-driven console interaction, input validation, and exception handling.

## Features

- **Open Bank Accounts**: Create new accounts with automatic, unique account numbers starting from `1001`.
- **Deposit Funds**: Deposit positive amounts with balance updates formatted to two decimal places.
- **Withdraw Funds**: Withdraw funds safely with validation against non-positive amounts and insufficient balance.
- **List All Accounts**: Display all registered accounts with their account number, holder name, and formatted balance.
- **Robust Input Handling**: Gracefully handles empty holder names, invalid account numbers, invalid menu choices, and non-numeric inputs without crashing.

## Technologies Used

- **Core Java** (JDK 8 or higher; verified with JDK 25)
- **Object-Oriented Programming (OOP)** (`Account`, `Bank`, `Main` separation of concerns)
- **Java Collections Framework** (`List<Account>` and `ArrayList`)
- **Console I/O** (`java.util.Scanner`)
- **Exception Handling** (`IllegalArgumentException`, `NumberFormatException`)

## Project Structure

```text
Bank-Management-System/
│
├── src/
│   ├── Account.java
│   ├── Bank.java
│   └── Main.java
│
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

1. Navigate to the project root directory (`Bank-Management-System`):
   ```bash
   cd Bank-Management-System
   ```
2. Compile the Java source files into an `out` directory:
   ```bash
   javac -d out src/*.java
   ```
   *(On Windows PowerShell or Command Prompt, if wildcard expansion does not apply, list the files explicitly:)*
   ```powershell
   javac -d out src\Account.java src\Bank.java src\Main.java
   ```
3. Run the application:
   ```bash
   java -cp out Main
   ```

### Using VS Code Terminal

1. Open the `Bank-Management-System` folder in **Visual Studio Code**.
2. Open the integrated terminal via **Terminal -> New Terminal** (or press `` Ctrl+` ``).
3. Ensure the terminal is in the `Bank-Management-System` directory.
4. Compile and run:
   ```powershell
   javac -d out src\Account.java src\Bank.java src\Main.java
   java -cp out Main
   ```

## Sample Console Output

```text
BANK MANAGEMENT SYSTEM

1. Open Account
2. Deposit
3. Withdraw
4. List Accounts
5. Exit

Enter your choice: 1
Enter account holder name: Alice Johnson
Account created successfully!
Account Number: 1001 | Holder Name: Alice Johnson | Balance: 0.00

BANK MANAGEMENT SYSTEM

1. Open Account
2. Deposit
3. Withdraw
4. List Accounts
5. Exit

Enter your choice: 1
Enter account holder name: Bob Smith
Account created successfully!
Account Number: 1002 | Holder Name: Bob Smith | Balance: 0.00

BANK MANAGEMENT SYSTEM

1. Open Account
2. Deposit
3. Withdraw
4. List Accounts
5. Exit

Enter your choice: 4

------------------------------------------------------------
Account No.     Holder Name                       Balance
------------------------------------------------------------
1001            Alice Johnson                        0.00
1002            Bob Smith                            0.00
------------------------------------------------------------

BANK MANAGEMENT SYSTEM

1. Open Account
2. Deposit
3. Withdraw
4. List Accounts
5. Exit

Enter your choice: 2
Enter account number: 1001
Enter deposit amount: 1500.50
Deposit of 1500.50 successful. Updated balance: 1500.50

BANK MANAGEMENT SYSTEM

1. Open Account
2. Deposit
3. Withdraw
4. List Accounts
5. Exit

Enter your choice: 3
Enter account number: 1001
Enter withdrawal amount: 400.25
Withdrawal of 400.25 successful. Remaining balance: 1100.25

BANK MANAGEMENT SYSTEM

1. Open Account
2. Deposit
3. Withdraw
4. List Accounts
5. Exit

Enter your choice: 3
Enter account number: 1001
Enter withdrawal amount: 2000
Withdrawal failed: Insufficient balance. Available balance: 1100.25

BANK MANAGEMENT SYSTEM

1. Open Account
2. Deposit
3. Withdraw
4. List Accounts
5. Exit

Enter your choice: 5
Thank you for using the Bank Management System. Goodbye!
```

## Testing Scenarios

All of the following scenarios have been verified:

1. **Create at least two bank accounts**: Verified creating accounts `1001` (`Alice Johnson`) and `1002` (`Bob Smith`), plus rejecting blank holder names.
2. **Display all created accounts**: Verified listing accounts in a formatted table (and handling empty state before any account exists).
3. **Deposit money successfully**: Verified depositing `1500.50` into account `1001` and `250.00` into account `1002`.
4. **Withdraw money successfully**: Verified withdrawing `400.25` from account `1001`, leaving `1100.25`.
5. **Attempt withdrawal exceeding available balance**: Verified attempting to withdraw `2000` from `1001` fails with an insufficient balance message.
6. **Attempt negative deposit**: Verified depositing `-100` (and `0`) is rejected with a clear error message.
7. **Attempt negative withdrawal**: Verified withdrawing `-50` is rejected with a clear error message.
8. **Search for an invalid account number**: Verified looking up non-existent account numbers (`9999`, `100`) displays `"Account not found for account number: ..."`.
9. **Enter an invalid menu option**: Verified both out-of-range numeric options (`9`) and non-numeric inputs (`abc`) are handled gracefully without crashing.
10. **Exit the application successfully**: Verified selecting `5` prints a goodbye message and terminates cleanly with exit code `0`.
