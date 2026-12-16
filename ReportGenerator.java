package finance;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.YearMonth;

public class ReportGenerator {

    // Build a plain-text report for one month (budget is optional)
    public String generateMonthlyReport(FinanceManager manager,
                                        YearMonth month,
                                        Budget budget) {

        if (manager == null || month == null) {
            throw new IllegalArgumentException(
                    "Manager and month cannot be null.");
        }

        BigDecimal income = manager.getTotalIncome(month);
        BigDecimal expenses = manager.getTotalExpenses(month);
        BigDecimal balance = manager.getBalance(month);

        StringBuilder sb = new StringBuilder();
        sb.append("==============================\n");
        sb.append("  Monthly Report: ").append(month).append("\n");
        sb.append("==============================\n\n");

        sb.append("Transactions:\n");
        boolean any = false;
        for (Transaction t : manager.getTransactions()) {
            if (YearMonth.from(t.getDate()).equals(month)) {
                any = true;
                sb.append(String.format("  %s  %-8s €%10s  %s%n",
                        t.getDate(), t.getType(), t.getAmount(), t.getDescription()));
            }
        }
        if (!any) {
            sb.append("  (none)\n");
        }

        sb.append("\nTotal Income:   €").append(income).append("\n");
        sb.append("Total Expenses: €").append(expenses).append("\n");
        sb.append("Balance:        €").append(balance).append("\n");

        if (budget != null && budget.getMonth().equals(month)) {
            sb.append("\nBudget Limit:   €").append(budget.getBudgetLimit()).append("\n");
            sb.append("Remaining:      €")
                    .append(budget.calculateRemainingBudget(expenses)).append("\n");
            sb.append("Status:         ")
                    .append(budget.isWithinBudget(expenses)
                            ? "Within Budget" : "Budget Exceeded")
                    .append("\n");
        }

        return sb.toString();
    }

    // Write a report string to a text file
    public void saveReport(String report, String fileName) throws IOException {

        Path path = Path.of(fileName);
        Path parent = path.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        Files.writeString(path, report, StandardCharsets.UTF_8);
    }
}