package finance;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeParseException;
import java.util.List;

/**
 * Swing graphical interface for the Personal Finance Tracker.
 * It reuses the same model classes as the console version
 * (Transaction, Income, Expense, FinanceManager, Budget, FileStorage,
 * ReportGenerator) without changing them.
 */
public class FinanceGUI extends JFrame {

    private final FinanceManager manager = new FinanceManager();
    private final FileStorage storage = new FileStorage("data/transactions.csv");
    private final ReportGenerator reports = new ReportGenerator();

    // Input fields
    private final JComboBox<String> typeBox =
            new JComboBox<>(new String[]{"Income", "Expense"});
    private final JTextField descField = new JTextField(14);
    private final JTextField amountField = new JTextField(7);
    private final JTextField dateField =
            new JTextField(LocalDate.now().toString(), 8);
    private final JTextField searchField = new JTextField(12);
    private final JTextField monthField =
            new JTextField(YearMonth.now().toString(), 7);
    private final JTextField budgetField = new JTextField(7);

    // Output components
    private final DefaultTableModel tableModel = new DefaultTableModel(
            new String[]{"ID", "Type", "Amount (€)", "Description", "Date"}, 0) {
        @Override
        public boolean isCellEditable(int row, int column) {
            return false;
        }
    };
    private final JLabel summaryLabel = new JLabel(" ");
    private final JLabel budgetLabel = new JLabel(" ");

    public FinanceGUI() {
        super("Personal Finance Tracker");

        loadSavedData();
        buildUi();
        showAll();
        updateSummary();

        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(950, 520);
        setLocationRelativeTo(null);
    }

    // ---------- UI construction ----------

    private void buildUi() {
        setLayout(new BorderLayout(8, 8));

        // Top: add form + search bar
        JPanel addPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        addPanel.setBorder(BorderFactory.createTitledBorder("Add transaction"));
        addPanel.add(typeBox);
        addPanel.add(new JLabel("Description:"));
        addPanel.add(descField);
        addPanel.add(new JLabel("Amount (€):"));
        addPanel.add(amountField);
        addPanel.add(new JLabel("Date:"));
        addPanel.add(dateField);
        JButton addButton = new JButton("Add");
        addButton.addActionListener(e -> addTransaction());
        addPanel.add(addButton);

        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBorder(BorderFactory.createTitledBorder("Search"));
        searchPanel.add(new JLabel("Keyword:"));
        searchPanel.add(searchField);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> search());
        JButton showAllButton = new JButton("Show all");
        showAllButton.addActionListener(e -> {
            searchField.setText("");
            showAll();
        });
        searchPanel.add(searchButton);
        searchPanel.add(showAllButton);

        JPanel top = new JPanel(new GridLayout(2, 1));
        top.add(addPanel);
        top.add(searchPanel);
        add(top, BorderLayout.NORTH);

        // Center: transaction table
        JTable table = new JTable(tableModel);
        table.setFillsViewportHeight(true);
        add(new JScrollPane(table), BorderLayout.CENTER);

        // Bottom: month summary, budget, report
        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT));
        controls.add(new JLabel("Month (yyyy-MM):"));
        controls.add(monthField);
        controls.add(new JLabel("Budget limit (€):"));
        controls.add(budgetField);
        JButton updateButton = new JButton("Update summary");
        updateButton.addActionListener(e -> updateSummary());
        JButton reportButton = new JButton("Generate report");
        reportButton.addActionListener(e -> generateReport());
        controls.add(updateButton);
        controls.add(reportButton);

        JPanel bottom = new JPanel(new GridLayout(3, 1));
        bottom.setBorder(BorderFactory.createTitledBorder("Monthly overview"));
        bottom.add(controls);
        bottom.add(summaryLabel);
        bottom.add(budgetLabel);
        add(bottom, BorderLayout.SOUTH);
    }

    // ---------- Actions ----------

    private void loadSavedData() {
        try {
            storage.load(manager);
        } catch (IOException e) {
            showError("Could not load saved data: " + e.getMessage());
        }
    }

    private void addTransaction() {
        try {
            String description = descField.getText().trim();
            BigDecimal amount = new BigDecimal(amountField.getText().trim());
            LocalDate date = LocalDate.parse(dateField.getText().trim());
            int id = nextId();

            Transaction transaction = "Income".equals(typeBox.getSelectedItem())
                    ? new Income(id, amount, description, date)
                    : new Expense(id, amount, description, date);

            manager.addTransaction(transaction);
            storage.save(manager);

            descField.setText("");
            amountField.setText("");
            showAll();
            updateSummary();

        } catch (NumberFormatException e) {
            showError("Please enter a valid amount, e.g. 12.50");
        } catch (DateTimeParseException e) {
            showError("Invalid date. Use yyyy-MM-dd, e.g. 2026-11-24");
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        } catch (IOException e) {
            showError("Added, but saving failed: " + e.getMessage());
        }
    }

    private void search() {
        try {
            fillTable(manager.searchTransactions(searchField.getText().trim()));
        } catch (IllegalArgumentException e) {
            showError(e.getMessage());
        }
    }

    private void showAll() {
        fillTable(manager.getTransactions());
    }

    private void updateSummary() {
        try {
            YearMonth month = YearMonth.parse(monthField.getText().trim());

            BigDecimal income = manager.getTotalIncome(month);
            BigDecimal expenses = manager.getTotalExpenses(month);
            BigDecimal balance = manager.getBalance(month);

            summaryLabel.setText("  Income: €" + income
                    + "   |   Expenses: €" + expenses
                    + "   |   Balance: €" + balance);

            Budget budget = readBudget(month);
            if (budget == null) {
                budgetLabel.setText("  No budget set.");
            } else {
                budgetLabel.setText("  Budget: €" + budget.getBudgetLimit()
                        + "   |   Remaining: €"
                        + budget.calculateRemainingBudget(expenses)
                        + "   |   " + (budget.isWithinBudget(expenses)
                        ? "Within Budget" : "Budget Exceeded"));
            }

        } catch (DateTimeParseException e) {
            showError("Invalid month. Use yyyy-MM, e.g. 2026-11");
        } catch (IllegalArgumentException e) {
            showError("Invalid budget: " + e.getMessage());
        }
    }

    private void generateReport() {
        try {
            YearMonth month = YearMonth.parse(monthField.getText().trim());
            String report = reports.generateMonthlyReport(
                    manager, month, readBudget(month));

            String fileName = "data/report-" + month + ".txt";
            reports.saveReport(report, fileName);

            JTextArea area = new JTextArea(report, 18, 55);
            area.setEditable(false);
            area.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 12));
            JOptionPane.showMessageDialog(this, new JScrollPane(area),
                    "Report saved to " + fileName,
                    JOptionPane.INFORMATION_MESSAGE);

        } catch (DateTimeParseException e) {
            showError("Invalid month. Use yyyy-MM, e.g. 2026-11");
        } catch (IllegalArgumentException e) {
            showError("Invalid budget: " + e.getMessage());
        } catch (IOException e) {
            showError("Could not save report: " + e.getMessage());
        }
    }

    // ---------- Helpers ----------

    // Returns null when the budget field is empty
    private Budget readBudget(YearMonth month) {
        String text = budgetField.getText().trim();
        if (text.isEmpty()) {
            return null;
        }
        return new Budget(new BigDecimal(text), month);
    }

    private void fillTable(List<Transaction> list) {
        tableModel.setRowCount(0);
        for (Transaction t : list) {
            tableModel.addRow(new Object[]{
                    t.getTransactionId(),
                    t.getType(),
                    t.getAmount(),
                    t.getDescription(),
                    t.getDate()
            });
        }
    }

    private int nextId() {
        int max = 0;
        for (Transaction t : manager.getTransactions()) {
            max = Math.max(max, t.getTransactionId());
        }
        return max + 1;
    }

    private void showError(String message) {
        JOptionPane.showMessageDialog(this, message, "Error",
                JOptionPane.ERROR_MESSAGE);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new FinanceGUI().setVisible(true));
    }
}