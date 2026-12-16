package finance;

import java.math.BigDecimal;
import java.time.LocalDate;

public abstract class Transaction {

    private final int transactionId;
    private final BigDecimal amount;
    private final String description;
    private final LocalDate date;

    public Transaction(int transactionId, BigDecimal amount,
                       String description, LocalDate date) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Amount must be positive.");
        }

        if (description == null || description.isBlank()) {
            throw new IllegalArgumentException("Description cannot be empty.");
        }

        if (date == null) {
            throw new IllegalArgumentException("Date cannot be null.");
        }

        this.transactionId = transactionId;
        this.amount = amount;
        this.description = description;
        this.date = date;
    }

    public int getTransactionId() {
        return transactionId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public String getDescription() {
        return description;
    }

    public LocalDate getDate() {
        return date;
    }

    public abstract String getType();

    @Override
    public String toString() {
        return "ID: " + transactionId + "\n"
                + "Type: " + getType() + "\n"
                + "Amount: €" + amount + "\n"
                + "Description: " + description + "\n"
                + "Date: " + date;
    }
}