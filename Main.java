package finance;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;
import java.util.Scanner;

public class Main {

    private static final FinanceManager manager = new FinanceManager();
    private static final FileStorage storage =
            new FileStorage("data/transactions.csv");
    private static final ReportGenerator reports = new ReportGenerator();
    private static final Scanner scanner = new Scanner(System.in);

    private static Budget budget; // current budget (null until set)

    public static void main(String[] args) {

        System.out.println("=== Personal Finance Tracker ===");

        try {
            storage.load(manager);
            System.out.println("Loaded " + manager.getTransactions().size()
                    + " saved transaction(s).");
        } catch (IOException e) {
            System.out.println("Could not load saved data: " + e.getMessage());
        }

        boolean running = true;

        while (running) {
            printMenu();
            String choice = scanner.nextLine().trim();

            switch (choice) {
                case "1" -> addTransaction(true);
                case "2" -> addTransaction(false);
                case "3" -> manager.displayAllTransactions();
                case "4" -> searchTransactions();
                case "5" -> showMonthlySummary();
                case "6" -> setBudget();
                case "7" -> checkBudget();
                case "8" -> generateReport();
                case "0" -> running = false;
                default -> System.out.println("Invalid choice. Try again.");
            }
        }

        System.out.println("Goodbye!");
    }

    private static void printMenu() {
        System.out.println("\n----------- MENU -----------");
        System.out.println("1. Add income");
        System.out.println("2. Add expense");
        System.out.println("3. View all transactions");
        System.out.println("4. Search transactions");
        System.out.println("5. Monthly summary");
        System.out.println("6. Set monthly budget");
        System.out.println("7. Check budget");
        System.out.println("8. Generate monthly report");
        System.out.println("0. Exit");
        System.out.print("Choose an option: ");
    }

    // ---------- Menu actions ----------

    private static void addTransaction(boolean isIncome) {

        String description = readText("Description: ");
        BigDecimal amount = readAmount("Amount (€): ");
        LocalDate date = readDate("Date (yyyy-MM-dd, Enter = today): ");
        int id = nextId();

        try {
            Transaction transaction = isIncome
                    ? new Income(id, amount, description, date)
                    : new Expense(id, amount, description, date);

            manager.addTransaction(transaction);
            storage.save(manager);
            System.out.println((isIncome ? "Income" : "Expense")
                    + " added (ID " + id + ") and saved.");

        } catch (IllegalArgumentException e) {
            System.out.println("Could not add transaction: " + e.getMessage());
        } catch (IOException e) {
            System.out.println("Added, but saving failed: " + e.getMessage());
        }
    }

    private static void searchTransactions() {

        String keyword = readText("Keyword: ");
        List<Transaction> results = manager.searchTransactions(keyword);

        if (results.isEmpty()) {
            System.out.println("No matching transactions.");
            return;
        }

        for (Transaction t : results) {
            System.out.println("-------------------------");
            System.out.println(t);
        }
    }

    private static void showMonthlySummary() {

        YearMonth month = readMonth("Month (yyyy-MM, Enter = current): ");

        System.out.println("\n=== Summary for " + month + " ===");
        System.out.println("Income:   €" + manager.getTotalIncome(month));
        System.out.println("Expenses: €" + manager.getTotalExpenses(month));
        System.out.println("Balance:  €" + manager.getBalance(month));
    }

    private static void setBudget() {

        YearMonth month = readMonth("Budget month (yyyy-MM, Enter = current): ");
        BigDecimal limit = readAmount("Budget limit (€): ");

        try {
            budget = new Budget(limit, month);
            System.out.println("Budget set for " + month + ".");
        } catch (IllegalArgumentException e) {
            System.out.println("Could not set budget: " + e.getMessage());
        }
    }

    private static void checkBudget() {

        if (budget == null) {
            System.out.println("No budget set yet. Use option 6 first.");
            return;
        }

        budget.displayBudget(manager.getTotalExpenses(budget.getMonth()));
    }

    private static void generateReport() {

        YearMonth month = readMonth("Month (yyyy-MM, Enter = current): ");
        String report = reports.generateMonthlyReport(manager, month, budget);
        System.out.println("\n" + report);

        String fileName = "data/report-" + month + ".txt";
        try {
            reports.saveReport(report, fileName);
            System.out.println("Report saved to " + fileName);
        } catch (IOException e) {
            System.out.println("Could not save report: " + e.getMessage());
        }
    }

    // ---------- Helpers ----------

    private static int nextId() {
        int max = 0;
        for (Transaction t : manager.getTransactions()) {
            max = Math.max(max, t.getTransactionId());
        }
        return max + 1;
    }

    private static String readText(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (!input.isEmpty()) {
                return input;
            }
            System.out.println("Input cannot be empty.");
        }
    }

    private static BigDecimal readAmount(String prompt) {
        while (true) {
            System.out.print(prompt);
            try {
                BigDecimal value = new BigDecimal(scanner.nextLine().trim());
                if (value.compareTo(BigDecimal.ZERO) > 0) {
                    return value;
                }
                System.out.println("Amount must be greater than zero.");
            } catch (NumberFormatException e) {
                System.out.println("Please enter a valid number, e.g. 12.50");
            }
        }
    }

    private static LocalDate readDate(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return LocalDate.now();
            }
            try {
                return LocalDate.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid date. Use yyyy-MM-dd, e.g. 2026-11-24");
            }
        }
    }

    private static YearMonth readMonth(String prompt) {
        while (true) {
            System.out.print(prompt);
            String input = scanner.nextLine().trim();
            if (input.isEmpty()) {
                return YearMonth.now();
            }
            try {
                return YearMonth.parse(input);
            } catch (DateTimeParseException e) {
                System.out.println("Invalid month. Use yyyy-MM, e.g. 2026-11");
            }
        }
    }
}