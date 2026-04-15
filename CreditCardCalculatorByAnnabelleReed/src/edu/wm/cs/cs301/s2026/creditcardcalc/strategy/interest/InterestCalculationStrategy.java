package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest;

import java.math.BigDecimal;

/**
 * Defines algorithm for computing interest.
 *
 * Design Patterns:
 * - Strategy
 */

public interface InterestCalculationStrategy {

    BigDecimal computeDailyInterest(
            BigDecimal balance,
            BigDecimal apr);
}