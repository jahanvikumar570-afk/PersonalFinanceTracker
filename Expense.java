package finance;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Expense extends Transaction {

    public Expense(int id, BigDecimal amount,
                   String description, LocalDate date) {
        super(id, amount, description, date);
    }

    @Override
    public String getType() {
        return "EXPENSE";
    }
}