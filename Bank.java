import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Manages a collection of bank accounts, account creation, lookup, restoration, and listing.
 */
public class Bank {

    private static final int STARTING_ACCOUNT_NUMBER = 1001;

    private final List<Account> accounts;
    private int nextAccountNumber;

    /**
     * Initializes an empty bank with account numbering starting at 1001.
     */
    public Bank() {
        this.accounts = new ArrayList<>();
        this.nextAccountNumber = STARTING_ACCOUNT_NUMBER;
    }

    /**
     * Restores previously saved accounts into the bank, preserving their account numbers
     * and updating the next account number counter so new accounts remain unique.
     *
     * @param loadedAccounts list of accounts loaded from storage
     */
    public void restoreAccounts(List<Account> loadedAccounts) {
        accounts.clear();
        nextAccountNumber = STARTING_ACCOUNT_NUMBER;

        if (loadedAccounts == null) {
            return;
        }

        for (Account account : loadedAccounts) {
            if (account == null) {
                continue;
            }
            if (findAccount(account.getAccountNumber()) != null) {
                continue;
            }
            accounts.add(account);
            if (account.getAccountNumber() >= nextAccountNumber) {
                nextAccountNumber = account.getAccountNumber() + 1;
            }
        }
    }

    /**
     * Opens a new bank account for the specified holder name.
     *
     * @param name non-empty account holder name
     * @return the newly created Account
     * @throws IllegalArgumentException if name is null or blank
     */
    public Account openAccount(String name) {
        if (name == null || name.trim().isEmpty()) {
            throw new IllegalArgumentException("Account holder name must not be empty.");
        }

        Account newAccount = new Account(nextAccountNumber++, name.trim());
        accounts.add(newAccount);
        return newAccount;
    }

    /**
     * Searches for an account by its unique account number.
     *
     * @param accountNumber the account number to look up
     * @return the matching Account, or null if not found
     */
    public Account findAccount(int accountNumber) {
        if (accountNumber <= 0) {
            return null;
        }

        for (Account account : accounts) {
            if (account.getAccountNumber() == accountNumber) {
                return account;
            }
        }
        return null;
    }

    /**
     * Prints all accounts currently registered in the bank.
     */
    public void listAccounts() {
        if (accounts.isEmpty()) {
            System.out.println("No accounts found. Open an account to get started.");
            return;
        }

        System.out.println("\n------------------------------------------------------------");
        System.out.printf("%-15s %-25s %15s%n", "Account No.", "Holder Name", "Balance");
        System.out.println("------------------------------------------------------------");
        for (Account account : accounts) {
            System.out.printf(
                    Locale.US,
                    "%-15d %-25s %15.2f%n",
                    account.getAccountNumber(),
                    account.getHolderName(),
                    account.getBalance()
            );
        }
        System.out.println("------------------------------------------------------------");
    }

    /**
     * Returns an unmodifiable view of all accounts in the bank.
     *
     * @return unmodifiable list of accounts
     */
    public List<Account> getAccounts() {
        return Collections.unmodifiableList(accounts);
    }
}
