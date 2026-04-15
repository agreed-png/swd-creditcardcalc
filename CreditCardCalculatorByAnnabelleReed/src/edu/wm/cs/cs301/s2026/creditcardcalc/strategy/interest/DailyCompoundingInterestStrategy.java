package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest;

import java.math.BigDecimal;

public class DailyCompoundingInterestStrategy
        implements InterestCalculationStrategy {

    @Override
    public BigDecimal computeDailyInterest(
            BigDecimal balance,
            BigDecimal apr) {

        return balance
                .multiply(apr)
                .divide(BigDecimal.valueOf(365),
                        BigDecimal.ROUND_HALF_UP);
    }
}