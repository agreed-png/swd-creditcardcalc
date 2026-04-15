package edu.wm.cs.cs301.s2026.creditcardcalc.model.statement;

import java.math.BigDecimal;

/**
 * Represents a billing cycle.
 *
 * Responsibilities:
 * - Defines statement boundaries.
 * - Stores statement balance.
 * - Calculates minimum payment.
 */

public class StatementCycle {

    private final BigDecimal balance;

    public StatementCycle(BigDecimal balance) {
        this.balance = balance;
    }

    public BigDecimal getBalance() {
        return balance;
    }
}