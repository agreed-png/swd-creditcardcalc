package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment;

import java.math.BigDecimal;

/**
 * Defines payment behavior for simulations.
 *
 * Design Patterns:
 * - Strategy
 */

public interface PaymentStrategy {
    BigDecimal calculatePayment(BigDecimal balance);
}