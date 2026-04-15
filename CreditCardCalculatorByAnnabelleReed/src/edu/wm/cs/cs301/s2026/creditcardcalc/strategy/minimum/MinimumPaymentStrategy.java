package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.minimum;

import java.math.BigDecimal;

public interface MinimumPaymentStrategy {
    BigDecimal calculateMinimum(BigDecimal balance);
}