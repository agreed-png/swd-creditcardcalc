package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class DailyCompoundingInterestStrategy
        implements InterestCalculationStrategy {

    private static final BigDecimal DAYS =
            new BigDecimal("365");

    @Override
    public BigDecimal applyDailyInterest(
            BigDecimal balance,
            BigDecimal apr) {

        BigDecimal dailyRate =
                apr.divide(DAYS, 10, RoundingMode.HALF_UP);

        return balance.multiply(dailyRate);
    }
}
