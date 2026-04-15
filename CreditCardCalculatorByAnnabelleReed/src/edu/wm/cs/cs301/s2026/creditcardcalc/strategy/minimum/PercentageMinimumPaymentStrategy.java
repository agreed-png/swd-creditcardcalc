package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.minimum;

import java.math.BigDecimal;

public class PercentageMinimumPaymentStrategy
        implements MinimumPaymentStrategy {

    @Override
    public BigDecimal computeMinimum(BigDecimal balance) {
        return balance.multiply(BigDecimal.valueOf(0.02));
    }
}