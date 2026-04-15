package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest;

import java.math.BigDecimal;

public interface InterestCalculationStrategy {

    BigDecimal applyDailyInterest(BigDecimal balance, BigDecimal apr);
}