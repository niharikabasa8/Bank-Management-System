import java.util.List;
import java.util.Scanner;

/**
 * Interactive console entry point for the Bank Management System.
 */
public class Main {

    private static final String DATA_FILE_PATH = "accounts.txt";

    public static void main(String[] args) {
        Bank bank = new Bank();
        FileStorage fileStorage = new FileStorage();

        List<Account> loadedAccounts = fileStorage.loadAccounts(DATA_FILE_PATH);
        bank.restoreAccounts(loadedAccounts);
        if (!loadedAccounts.isEmpty()) {
            System.out.println("Loaded " + loadedAccounts.size() + " account(s) from " + DATA_FILE_PATH + ".");
        }

        try (Scanner scanner = new Scanner(System.in)) {
            boolean running = true;

            while (running) {
                printMenu();
                Integer choice = readMenuChoice(scanner);
                if (choice == null) {
                    System.out.println("\nInput stream closed. Exiting Bank Management System.");
                    break;
                }

                switch (choice) {
                    case 1:
                        handleOpenAccount(scanner, bank);
                        break;
                    case 2:
                        handleDeposit(scanner, bank);
                        break;
                    case 3:
                        handleWithdraw(scanner, bank);
                        break;
                    case 4:
                        bank.listAccounts();
                        break;
                    case 5:
                        handleViewStatement(scanner, bank);
                        break;
                    case 6:
                        saveOnExit(bank, fileStorage);
                        System.out.println("Thank you for using the Bank Management System. Goodbye!");
                        running = false;
                        break;
                    default:
                        System.out.println("Invalid choice. Please select an option between 1 and 6.");
                        break;
                }
            }
        }
    }

    private static void printMenu() {
        System.out.println();
        System.out.println("BANK MANAGEMENT SYSTEM");
        System.out.println();
        System.out.println("1. Open Account");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. List Accounts");
        System.out.println("5. View Transaction Statement");
        System.out.println("6. Exit");
        System.out.print("\nEnter your choice: ");
    }

    private static void saveOnExit(Bank bank, FileStorage fileStorage) {
        if (fileStorage.didLastLoadFail()) {
            System.out.println(
                    "Warning: Automatic save skipped because loading '" + DATA_FILE_PATH
                            + "' failed earlier. Existing file data was preserved."
            );
            return;
        }

        if (fileStorage.saveAccounts(bank.getAccounts(), DATA_FILE_PATH)) {
            System.out.println("Accounts and transaction history saved to " + DATA_FILE_PATH + ".");
        }
    }

    private static void handleOpenAccount(Scanner scanner, Bank bank) {
        System.out.print("Enter account holder name: ");
        if (!scanner.hasNextLine()) {
            return;
        }
        String name = scanner.nextLine();

        try {
            Account account = bank.openAccount(name);
            System.out.println("Account created successfully!");
            System.out.println(account);
        } catch (IllegalArgumentException e) {
            System.out.println("Error: " + e.getMessage());
        }
    }

    private static void handleDeposit(Scanner scanner, Bank bank) {
        Account account = promptForAccount(scanner, bank);
        if (account == null) {
            return;
        }

        Double amount = readDouble(scanner, "Enter deposit amount: ");
        if (amount == null) {
            return;
        }

        account.deposit(amount);
    }

    private static void handleWithdraw(Scanner scanner, Bank bank) {
        Account account = promptForAccount(scanner, bank);
        if (account == null) {
            return;
        }

        Double amount = readDouble(scanner, "Enter withdrawal amount: ");
        if (amount == null) {
            return;
        }

        account.withdraw(amount);
    }

    private static void handleViewStatement(Scanner scanner, Bank bank) {
        Account account = promptForAccount(scanner, bank);
        if (account == null) {
            return;
        }

        account.printStatement();
    }

    private static Account promptForAccount(Scanner scanner, Bank bank) {
        Integer accountNumber = readInt(scanner, "Enter account number: ");
        if (accountNumber == null) {
            return null;
        }

        Account account = bank.findAccount(accountNumber);
        if (account == null) {
            System.out.println("Account not found for account number: " + accountNumber);
            return null;
        }
        return account;
    }

    private static Integer readMenuChoice(Scanner scanner) {
        while (true) {
            if (!scanner.hasNextLine()) {
                return null;
            }
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid input. Please enter a numeric menu option (1-6).");
                printMenu();
            }
        }
    }

    private static Integer readInt(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String input = scanner.nextLine().trim();
            try {
                return Integer.parseInt(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid numeric input. Please enter a valid whole number.");
            }
        }
    }

    private static Double readDouble(Scanner scanner, String prompt) {
        while (true) {
            System.out.print(prompt);
            if (!scanner.hasNextLine()) {
                return null;
            }
            String input = scanner.nextLine().trim();
            try {
                return Double.parseDouble(input);
            } catch (NumberFormatException e) {
                System.out.println("Invalid numeric input. Please enter a valid amount.");
            }
        }
    }
}
