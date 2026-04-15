package edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Immutable value object representing a financial transaction.
 *
 * Responsibilities:
 * - Stores transaction date, category, and amount.
 * - Differentiates purchases from payments.
 *
 * Design Patterns:
 * - Value Object
 */

public final class Transaction {

    public enum Type {
        PURCHASE,
        PAYMENT
    }

    private final LocalDate date;
    private final BigDecimal amount;
    private final Type type;

    public Transaction(LocalDate date,
                       BigDecimal amount,
                       Type type) {
        this.date = date;
        this.amount = amount;
        this.type = type;
    }

    public LocalDate getDate() { return date; }
    public BigDecimal getAmount() { return amount; }
    public Type getType() { return type; }
}