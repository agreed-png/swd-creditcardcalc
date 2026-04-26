package edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Immutable value object representing a financial transaction.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Stores transaction date, category, and amount.</li>
 *   <li>Differentiates purchases from payments.</li>
 * </ul>
 *
 * <p>Design Patterns: Value Object
 */
public final class Transaction {

    /** Distinguishes the nature of each transaction. */
    public enum Type {
        PURCHASE,
        PAYMENT,
        CREDIT
    }

    private final LocalDate date;
    private final String category;
    private final BigDecimal amount;
    private final Type type;
    private final String description;

    /**
     * Constructs a new Transaction.
     *
     * @param date        the date the transaction occurred; must not be null
     * @param category    the merchant category or label; must not be null
     * @param amount      the absolute monetary value; must be positive
     * @param type        the transaction type; must not be null
     * @param description a human-readable description
     */
    public Transaction(LocalDate date,
                       String category,
                       BigDecimal amount,
                       Type type,
                       String description) {
        this.date        = Objects.requireNonNull(date, "date must not be null");
        this.category    = Objects.requireNonNull(category, "category must not be null");
        this.type        = Objects.requireNonNull(type, "type must not be null");
        this.description = description == null ? "" : description;

        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("amount must be non-negative");
        }
        this.amount = amount;
    }

    /** @return the date this transaction was posted */
    public LocalDate getDate()        { return date; }

    /** @return the merchant or payment category */
    public String getCategory()       { return category; }

    /**
     * Returns the absolute value of this transaction.
     * To determine impact on balance, use {@link #isDebit()}.
     *
     * @return positive monetary amount
     */
    public BigDecimal getAmount()     { return amount; }

    /** @return the transaction type */
    public Type getType()             { return type; }

    /** @return human-readable description */
    public String getDescription()    { return description; }

    /**
     * Returns true if this transaction increases the outstanding balance
     * (i.e., a PURCHASE).
     *
     * @return true for purchases
     */
    public boolean isDebit()  { return type == Type.PURCHASE; }

    /**
     * Returns true if this transaction reduces the outstanding balance
     * (i.e., a PAYMENT or CREDIT).
     *
     * @return true for payments and credits
     */
    public boolean isCredit() { return type == Type.PAYMENT || type == Type.CREDIT; }

    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (!(o instanceof Transaction)) return false;
        Transaction that = (Transaction) o;
        return Objects.equals(date, that.date)
                && Objects.equals(amount, that.amount)
                && type == that.type
                && Objects.equals(description, that.description);
    }

    @Override
    public int hashCode() {
        return Objects.hash(date, amount, type, description);
    }

    @Override
    public String toString() {
        return String.format("Transaction{date=%s, type=%s, amount=%s, category='%s'}",
                date, type, amount, category);
    }
}