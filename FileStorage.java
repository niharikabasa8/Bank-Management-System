import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.time.LocalDateTime;
import java.time.format.DateTimeParseException;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;

/**
 * Handles saving and loading bank accounts and their transaction histories to a text file.
 *
 * File format (one record per line):
 * ACCOUNT|<accountNumber>|<escapedHolderName>|<balance>
 * TX|<DEPOSIT|WITHDRAWAL>|<amount>|<isoTimestamp>
 */
public class FileStorage {

    private static final String RECORD_DELIMITER = "|";
    private static final String ACCOUNT_PREFIX = "ACCOUNT";
    private static final String TRANSACTION_PREFIX = "TX";

    private boolean lastLoadFailed;

    public FileStorage() {
        this.lastLoadFailed = false;
    }

    /**
     * Returns true if the most recent loadAccounts call encountered an I/O or format error.
     *
     * @return true if loading failed or found corrupted records
     */
    public boolean didLastLoadFail() {
        return lastLoadFailed;
    }

    /**
     * Saves all accounts and their transaction histories to the specified file path.
     *
     * @param accounts list of accounts to save
     * @param path     destination file path
     * @return true if saving succeeded; false if an I/O error occurred
     */
    public boolean saveAccounts(List<Account> accounts, String path) {
        if (accounts == null || path == null || path.trim().isEmpty()) {
            System.out.println("Error: Cannot save accounts because accounts list or file path is invalid.");
            return false;
        }

        try (BufferedWriter writer = new BufferedWriter(new FileWriter(path))) {
            for (Account account : accounts) {
                String accountLine = String.format(
                        Locale.US,
                        "%s%s%d%s%s%s%.2f",
                        ACCOUNT_PREFIX,
                        RECORD_DELIMITER,
                        account.getAccountNumber(),
                        RECORD_DELIMITER,
                        escapeField(account.getHolderName()),
                        RECORD_DELIMITER,
                        account.getBalance()
                );
                writer.write(accountLine);
                writer.newLine();

                for (Transaction transaction : account.getTransactions()) {
                    String txLine = String.format(
                            Locale.US,
                            "%s%s%s%s%.2f%s%s",
                            TRANSACTION_PREFIX,
                            RECORD_DELIMITER,
                            transaction.getType().name(),
                            RECORD_DELIMITER,
                            transaction.getAmount(),
                            RECORD_DELIMITER,
                            transaction.getTimestamp().toString()
                    );
                    writer.write(txLine);
                    writer.newLine();
                }
            }
            return true;
        } catch (IOException e) {
            System.out.println("Error: Unable to save accounts to file '" + path + "': " + e.getMessage());
            return false;
        }
    }

    /**
     * Loads accounts and their transaction histories from the specified file path.
     * Handles missing files and corrupted data gracefully without crashing.
     *
     * @param path source file path
     * @return list of valid loaded accounts (empty if file is missing or unreadable)
     */
    public List<Account> loadAccounts(String path) {
        lastLoadFailed = false;
        List<Account> loadedAccounts = new ArrayList<>();

        if (path == null || path.trim().isEmpty()) {
            System.out.println("Error: File path cannot be empty.");
            lastLoadFailed = true;
            return loadedAccounts;
        }

        File file = new File(path);
        if (!file.exists()) {
            System.out.println("No existing data file found (" + path + "). Starting with a fresh bank.");
            return loadedAccounts;
        }

        if (file.isDirectory()) {
            System.out.println("Error: '" + path + "' is a directory, not a data file.");
            lastLoadFailed = true;
            return loadedAccounts;
        }

        Set<Integer> seenAccountNumbers = new HashSet<>();
        AccountRecord currentRecord = null;
        List<AccountRecord> parsedRecords = new ArrayList<>();

        try (BufferedReader reader = new BufferedReader(new FileReader(file))) {
            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("#")) {
                    continue;
                }

                String[] parts = line.split("\\|", -1);
                String recordType = parts[0];

                if (ACCOUNT_PREFIX.equals(recordType)) {
                    currentRecord = parseAccountRecord(parts, lineNumber, seenAccountNumbers);
                    if (currentRecord != null) {
                        parsedRecords.add(currentRecord);
                        seenAccountNumbers.add(currentRecord.accountNumber);
                    } else {
                        lastLoadFailed = true;
                    }
                } else if (TRANSACTION_PREFIX.equals(recordType)) {
                    if (currentRecord == null) {
                        System.out.println("Warning: Skipping transaction on line " + lineNumber
                                + " because there is no valid parent account.");
                        lastLoadFailed = true;
                        continue;
                    }
                    Transaction tx = parseTransaction(parts, lineNumber);
                    if (tx != null) {
                        currentRecord.transactions.add(tx);
                    } else {
                        lastLoadFailed = true;
                    }
                } else {
                    System.out.println("Warning: Unknown record format on line " + lineNumber
                            + " in '" + path + "'.");
                    lastLoadFailed = true;
                    currentRecord = null;
                }
            }
        } catch (IOException e) {
            System.out.println("Error: Failed to read accounts from '" + path + "': " + e.getMessage());
            lastLoadFailed = true;
            return new ArrayList<>();
        }

        for (AccountRecord record : parsedRecords) {
            try {
                Account account = new Account(
                        record.accountNumber,
                        record.holderName,
                        record.balance,
                        record.transactions
                );
                loadedAccounts.add(account);
            } catch (IllegalArgumentException e) {
                System.out.println("Warning: Skipping invalid account #" + record.accountNumber
                        + ": " + e.getMessage());
                lastLoadFailed = true;
            }
        }

        if (lastLoadFailed) {
            System.out.println("Notice: Some data in '" + path
                    + "' was corrupted or invalid. Valid records were restored safely.");
        }

        return loadedAccounts;
    }

    private AccountRecord parseAccountRecord(String[] parts, int lineNumber, Set<Integer> seenAccountNumbers) {
        if (parts.length != 4) {
            System.out.println("Warning: Invalid account entry on line " + lineNumber + ".");
            return null;
        }

        try {
            int accountNumber = Integer.parseInt(parts[1].trim());
            String holderName = unescapeField(parts[2]).trim();
            double balance = Double.parseDouble(parts[3].trim());

            if (accountNumber <= 0) {
                System.out.println("Warning: Invalid account number on line " + lineNumber + ".");
                return null;
            }
            if (seenAccountNumbers.contains(accountNumber)) {
                System.out.println("Warning: Duplicate account number " + accountNumber
                        + " on line " + lineNumber + ".");
                return null;
            }
            if (holderName.isEmpty()) {
                System.out.println("Warning: Empty holder name on line " + lineNumber + ".");
                return null;
            }
            if (Double.isNaN(balance) || Double.isInfinite(balance) || balance < 0) {
                System.out.println("Warning: Invalid balance on line " + lineNumber + ".");
                return null;
            }

            return new AccountRecord(accountNumber, holderName, balance);
        } catch (NumberFormatException e) {
            System.out.println("Warning: Corrupted number in account entry on line " + lineNumber + ".");
            return null;
        } catch (IllegalArgumentException e) {
            System.out.println("Warning: Corrupted text in account entry on line " + lineNumber + ".");
            return null;
        }
    }

    private Transaction parseTransaction(String[] parts, int lineNumber) {
        if (parts.length != 4) {
            System.out.println("Warning: Invalid transaction entry on line " + lineNumber + ".");
            return null;
        }

        try {
            Transaction.Type type = Transaction.Type.valueOf(parts[1].trim());
            double amount = Double.parseDouble(parts[2].trim());
            LocalDateTime timestamp = LocalDateTime.parse(parts[3].trim());
            return new Transaction(type, amount, timestamp);
        } catch (IllegalArgumentException | DateTimeParseException e) {
            System.out.println("Warning: Corrupted transaction entry on line " + lineNumber + ".");
            return null;
        }
    }

    /**
     * Escapes special characters (%, |, newline, carriage return) so holder names
     * with special characters can be stored safely in a single pipe-delimited line.
     */
    private String escapeField(String value) {
        StringBuilder escaped = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            switch (ch) {
                case '%':
                    escaped.append("%25");
                    break;
                case '|':
                    escaped.append("%7C");
                    break;
                case '\n':
                    escaped.append("%0A");
                    break;
                case '\r':
                    escaped.append("%0D");
                    break;
                default:
                    escaped.append(ch);
                    break;
            }
        }
        return escaped.toString();
    }

    /**
     * Restores special characters escaped by escapeField().
     */
    private String unescapeField(String value) {
        StringBuilder unescaped = new StringBuilder(value.length());
        for (int i = 0; i < value.length(); i++) {
            char ch = value.charAt(i);
            if (ch == '%') {
                if (i + 2 >= value.length()) {
                    throw new IllegalArgumentException("Incomplete escape sequence.");
                }
                String code = value.substring(i + 1, i + 3);
                switch (code) {
                    case "25":
                        unescaped.append('%');
                        break;
                    case "7C":
                        unescaped.append('|');
                        break;
                    case "0A":
                        unescaped.append('\n');
                        break;
                    case "0D":
                        unescaped.append('\r');
                        break;
                    default:
                        throw new IllegalArgumentException("Unknown escape sequence: %" + code);
                }
                i += 2;
            } else {
                unescaped.append(ch);
            }
        }
        return unescaped.toString();
    }

    private static class AccountRecord {
        private final int accountNumber;
        private final String holderName;
        private final double balance;
        private final List<Transaction> transactions;

        private AccountRecord(int accountNumber, String holderName, double balance) {
            this.accountNumber = accountNumber;
            this.holderName = holderName;
            this.balance = balance;
            this.transactions = new ArrayList<>();
        }
    }
}
