package finance;

import java.math.BigDecimal;
import java.time.YearMonth;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

public class FinanceManager {

    private final List<Transaction> transactions;

    public FinanceManager() {
        transactions = new ArrayList<>();
    }

    // Add a transaction (rejects null and duplicate IDs)
    public void addTransaction(Transaction transaction) {

        if (transaction == null) {
            throw new IllegalArgumentException("Transaction cannot be null.");
        }

        for (Transaction existing : transactions) {
            if (existing.getTransactionId() == transaction.getTransactionId()) {
                throw new IllegalArgumentException(
                        "Transaction ID already exists: "
                                + transaction.getTransactionId());
            }
        }

        transactions.add(transaction);
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    // Shared helper: sum amounts of one transaction type in a month
    private BigDecimal getTotal(YearMonth month,
                                Class<? extends Transaction> type) {

        if (month == null) {
            throw new IllegalArgumentException("Month cannot be null.");
        }

        BigDecimal total = BigDecimal.ZERO;

        for (Transaction transaction : transactions) {
            if (type.isInstance(transaction)
                    && YearMonth.from(transaction.getDate()).equals(month)) {
                total = total.add(transaction.getAmount());
            }
        }

        return total;
    }

    public BigDecimal getTotalIncome(YearMonth month) {
        return getTotal(month, Income.class);
    }

    public BigDecimal getTotalExpenses(YearMonth month) {
        return getTotal(month, Expense.class);
    }

    public BigDecimal getBalance(YearMonth month) {
        return getTotalIncome(month).subtract(getTotalExpenses(month));
    }

    // Search transactions by description (case-insensitive)
    public List<Transaction> searchTransactions(String keyword) {

        if (keyword == null || keyword.isBlank()) {
            throw new IllegalArgumentException("Keyword cannot be empty.");
        }

        String needle = keyword.toLowerCase();
        List<Transaction> results = new ArrayList<>();

        for (Transaction transaction : transactions) {
            if (transaction.getDescription().toLowerCase().contains(needle)) {
                results.add(transaction);
            }
        }

        return results;
    }

    public void displayAllTransactions() {

        if (transactions.isEmpty()) {
            System.out.println("No transactions available.");
            return;
        }

        for (Transaction transaction : transactions) {
            System.out.println("-------------------------");
            System.out.println(transaction);
        }
    }
}