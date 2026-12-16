
package finance;

import java.math.BigDecimal;
import java.time.YearMonth;

public class Budget {

    private final BigDecimal budgetLimit;
    private final YearMonth month;

    public Budget(BigDecimal budgetLimit, YearMonth month) {

        if (budgetLimit == null
                || budgetLimit.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException(
                    "Budget must be greater than zero.");
        }

        if (month == null) {
            throw new IllegalArgumentException("Month cannot be null.");
        }

        this.budgetLimit = budgetLimit;
        this.month = month;
    }

    public BigDecimal getBudgetLimit() {
        return budgetLimit;
    }

    public YearMonth getMonth() {
        return month;
    }

    public boolean isWithinBudget(BigDecimal totalExpenses) {
        requireNonNull(totalExpenses);
        return totalExpenses.compareTo(budgetLimit) <= 0;
    }

    public BigDecimal calculateRemainingBudget(BigDecimal totalExpenses) {
        requireNonNull(totalExpenses);
        return budgetLimit.subtract(totalExpenses);
    }

    public void displayBudget(BigDecimal totalExpenses) {

        System.out.println("Monthly Budget: €" + budgetLimit);
        System.out.println("Month: " + month);
        System.out.println("Total Expenses: €" + totalExpenses);
        System.out.println("Remaining Budget: €"
                + calculateRemainingBudget(totalExpenses));
        System.out.println("Status: "
                + (isWithinBudget(totalExpenses)
                ? "Within Budget" : "Budget Exceeded"));
    }

    private static void requireNonNull(BigDecimal value) {
        if (value == null) {
            throw new IllegalArgumentException(
                    "Total expenses cannot be null.");
        }
    }
}