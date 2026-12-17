import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.Locale;

/**
 * Represents a single bank transaction (deposit or withdrawal) with its amount and timestamp.
 */
public class Transaction {

    /**
     * Supported transaction types.
     */
    public enum Type {
        DEPOSIT,
        WITHDRAWAL
    }

    private static final DateTimeFormatter DISPLAY_FORMATTER =
            DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm:ss");

    private final Type type;
    private final double amount;
    private final LocalDateTime timestamp;

    /**
     * Creates a new transaction stamped with the current date and time.
     *
     * @param type   transaction type (DEPOSIT or WITHDRAWAL)
     * @param amount positive transaction amount
     * @throws IllegalArgumentException if type is null or amount is not positive
     */
    public Transaction(Type type, double amount) {
        this(type, amount, LocalDateTime.now());
    }

    /**
     * Creates a transaction with a specific timestamp (used when restoring from file storage).
     *
     * @param type      transaction type (DEPOSIT or WITHDRAWAL)
     * @param amount    positive transaction amount
     * @param timestamp date and time of the transaction
     * @throws IllegalArgumentException if any argument is invalid
     */
    public Transaction(Type type, double amount, LocalDateTime timestamp) {
        if (type == null) {
            throw new IllegalArgumentException("Transaction type cannot be null.");
        }
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0) {
            throw new IllegalArgumentException("Transaction amount must be greater than zero.");
        }
        if (timestamp == null) {
            throw new IllegalArgumentException("Transaction timestamp cannot be null.");
        }

        this.type = type;
        this.amount = amount;
        this.timestamp = timestamp;
    }

    public Type getType() {
        return type;
    }

    public double getAmount() {
        return amount;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    @Override
    public String toString() {
        return String.format(
                Locale.US,
                "[%s] %-10s | Amount: %.2f",
                timestamp.format(DISPLAY_FORMATTER),
                type,
                amount
        );
    }
}
