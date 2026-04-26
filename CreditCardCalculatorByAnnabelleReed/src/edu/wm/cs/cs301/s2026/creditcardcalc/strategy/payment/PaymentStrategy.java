package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycle;

import java.math.BigDecimal;

/**
 * Defines the payment behavior applied at the end of each billing cycle.
 *
 * <p>Implementations determine how much of the statement balance is paid,
 * which directly affects both the next cycle's opening balance and the
 * total interest paid over the life of the simulation.
 *
 * <p>Design Pattern: Strategy
 */
public interface PaymentStrategy {

    /**
     * Calculates the payment amount for a given billing cycle.
     *
     * @param cycle         the completed billing cycle being paid
     * @param configuration the account configuration (APR, min-payment rules, etc.)
     * @return the non-negative dollar amount to apply as a payment
     */
    BigDecimal calculatePayment(StatementCycle cycle, AccountConfiguration configuration);

    /**
     * Returns a human-readable label for this payment strategy,
     * used in UI dropdowns and chart legends.
     *
     * @return display name
     */
    String getDisplayName();
}