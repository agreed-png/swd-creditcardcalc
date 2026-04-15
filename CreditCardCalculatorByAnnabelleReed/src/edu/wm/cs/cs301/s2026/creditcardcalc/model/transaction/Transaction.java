package edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

public class Transaction {

    private final LocalDate date;
    private final String category;
    private final BigDecimal amount;

    public Transaction(LocalDate date, String category, BigDecimal amount) {
        this.date = date;
        this.category = category;
        this.amount = amount;
    }

    public LocalDate getDate() { return date; }

    public String getCategory() { return category; }

    public BigDecimal getAmount() { return amount; }

    public boolean isPayment() {
        return amount.signum() < 0;
    }
}