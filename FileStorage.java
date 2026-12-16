package finance;

import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Saves and loads transactions as a CSV file.
 * Format per line: TYPE,ID,AMOUNT,DATE,DESCRIPTION
 * The description is last, so it may safely contain commas.
 */
public class FileStorage {

    private final Path file;

    public FileStorage(String fileName) {
        if (fileName == null || fileName.isBlank()) {
            throw new IllegalArgumentException("File name cannot be empty.");
        }
        this.file = Path.of(fileName);
    }

    public boolean exists() {
        return Files.exists(file);
    }

    // Write all transactions to the file (overwrites it)
    public void save(FinanceManager manager) throws IOException {

        Path parent = file.toAbsolutePath().getParent();
        if (parent != null) {
            Files.createDirectories(parent);
        }

        try (BufferedWriter writer =
                     Files.newBufferedWriter(file, StandardCharsets.UTF_8)) {

            for (Transaction t : manager.getTransactions()) {
                writer.write(t.getType() + ","
                        + t.getTransactionId() + ","
                        + t.getAmount().toPlainString() + ","
                        + t.getDate() + ","
                        + t.getDescription().replace("\n", " ").replace("\r", " "));
                writer.newLine();
            }
        }
    }

    // Read transactions from the file into the manager
    public void load(FinanceManager manager) throws IOException {

        if (!exists()) {
            return;
        }

        try (BufferedReader reader =
                     Files.newBufferedReader(file, StandardCharsets.UTF_8)) {

            String line;
            int lineNumber = 0;

            while ((line = reader.readLine()) != null) {
                lineNumber++;

                if (line.isBlank()) {
                    continue;
                }

                String[] parts = line.split(",", 5);
                if (parts.length < 5) {
                    throw new IOException(
                            "Invalid data on line " + lineNumber + ": " + line);
                }

                try {
                    int id = Integer.parseInt(parts[1].trim());
                    BigDecimal amount = new BigDecimal(parts[2].trim());
                    LocalDate date = LocalDate.parse(parts[3].trim());
                    String description = parts[4];

                    switch (parts[0].trim()) {
                        case "INCOME" ->
                                manager.addTransaction(
                                        new Income(id, amount, description, date));
                        case "EXPENSE" ->
                                manager.addTransaction(
                                        new Expense(id, amount, description, date));
                        default -> throw new IOException(
                                "Unknown type on line " + lineNumber + ": " + parts[0]);
                    }
                } catch (RuntimeException e) {
                    throw new IOException(
                            "Invalid data on line " + lineNumber + ": " + e.getMessage(), e);
                }
            }
        }
    }
}