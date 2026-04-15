package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.minimum;

import java.math.BigDecimal;

/**
 * Computes minimum payment requirement.
 *
 * Design Patterns:
 * - Strategy
 */

public interface MinimumPaymentStrategy {

    BigDecimal computeMinimum(BigDecimal statementBalance);
}