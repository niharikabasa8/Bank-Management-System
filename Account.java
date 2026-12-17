import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Locale;

/**
 * Represents a bank account with an account number, holder name, balance, and transaction history.
 * Enforces transaction validation so balances never become negative.
 */
public class Account {

    private final int accountNumber;
    private final String holderName;
    private double balance;
    private final List<Transaction> transactions;

    /**
     * Creates a new bank account with an initial balance of 0.00.
     *
     * @param accountNumber unique account identifier (must be positive)
     * @param holderName    non-empty name of the account holder
     * @throws IllegalArgumentException if accountNumber is non-positive or holderName is blank
     */
    public Account(int accountNumber, String holderName) {
        this(accountNumber, holderName, 0.0, null);
    }

    /**
     * Creates a new bank account with the specified initial balance.
     *
     * @param accountNumber  unique account identifier (must be positive)
     * @param holderName     non-empty name of the account holder
     * @param initialBalance starting balance (must be zero or positive)
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Account(int accountNumber, String holderName, double initialBalance) {
        this(accountNumber, holderName, initialBalance, null);
    }

    /**
     * Creates a bank account with an initial balance and restored transaction history.
     *
     * @param accountNumber     unique account identifier (must be positive)
     * @param holderName        non-empty name of the account holder
     * @param initialBalance    starting balance (must be zero or positive)
     * @param savedTransactions optional list of previously recorded transactions
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Account(int accountNumber, String holderName, double initialBalance, List<Transaction> savedTransactions) {
        if (accountNumber <= 0) {
            throw new IllegalArgumentException("Account number must be positive.");
        }
        if (holderName == null || holderName.trim().isEmpty()) {
            throw new IllegalArgumentException("Account holder name must not be empty.");
        }
        if (Double.isNaN(initialBalance) || Double.isInfinite(initialBalance) || initialBalance < 0) {
            throw new IllegalArgumentException("Initial balance cannot be negative.");
        }

        this.accountNumber = accountNumber;
        this.holderName = holderName.trim();
        this.balance = initialBalance;
        this.transactions = new ArrayList<>();

        if (savedTransactions != null) {
            for (Transaction transaction : savedTransactions) {
                if (transaction == null) {
                    throw new IllegalArgumentException("Transaction history cannot contain null entries.");
                }
                this.transactions.add(transaction);
            }
        }
    }

    public int getAccountNumber() {
        return accountNumber;
    }

    public String getHolderName() {
        return holderName;
    }

    public double getBalance() {
        return balance;
    }

    /**
     * Returns an unmodifiable view of this account's transaction history (oldest to newest).
     *
     * @return unmodifiable list of transactions
     */
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /**
     * Returns the current balance formatted to two decimal places.
     *
     * @return formatted balance string (e.g., "1250.50")
     */
    public String getFormattedBalance() {
        return String.format(Locale.US, "%.2f", balance);
    }

    /**
     * Deposits a positive amount into this account and records a DEPOSIT transaction on success.
     *
     * @param amount amount to deposit (must be greater than zero)
     * @return true if the deposit succeeded; false otherwise
     */
    public boolean deposit(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            System.out.println("Deposit failed: Amount must be greater than zero.");
            return false;
        }

        balance += amount;
        transactions.add(new Transaction(Transaction.Type.DEPOSIT, amount));
        System.out.printf(
                Locale.US,
                "Deposit of %.2f successful. Updated balance: %.2f%n",
                amount,
                balance
        );
        return true;
    }

    /**
     * Withdraws a positive amount from this account if sufficient funds exist,
     * and records a WITHDRAWAL transaction on success.
     *
     * @param amount amount to withdraw (must be greater than zero and <= balance)
     * @return true if the withdrawal succeeded; false otherwise
     */
    public boolean withdraw(double amount) {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            System.out.println("Withdrawal failed: Amount must be greater than zero.");
            return false;
        }

        if (amount > balance) {
            System.out.printf(
                    Locale.US,
                    "Withdrawal failed: Insufficient balance. Available balance: %.2f%n",
                    balance
            );
            return false;
        }

        balance -= amount;
        transactions.add(new Transaction(Transaction.Type.WITHDRAWAL, amount));
        System.out.printf(
                Locale.US,
                "Withdrawal of %.2f successful. Remaining balance: %.2f%n",
                amount,
                balance
        );
        return true;
    }

    /**
     * Prints this account's transaction statement from oldest to newest.
     */
    public void printStatement() {
        System.out.println("\n============================================================");
        System.out.printf(
                Locale.US,
                "Statement for Account #%d (%s) | Balance: %.2f%n",
                accountNumber,
                holderName,
                balance
        );
        System.out.println("============================================================");

        if (transactions.isEmpty()) {
            System.out.println("No transactions found for this account.");
        } else {
            for (Transaction transaction : transactions) {
                System.out.println(transaction);
            }
        }
        System.out.println("============================================================");
    }

    @Override
    public String toString() {
        return String.format(
                Locale.US,
                "Account Number: %d | Holder Name: %s | Balance: %.2f",
                accountNumber,
                holderName,
                balance
        );
    }
}
