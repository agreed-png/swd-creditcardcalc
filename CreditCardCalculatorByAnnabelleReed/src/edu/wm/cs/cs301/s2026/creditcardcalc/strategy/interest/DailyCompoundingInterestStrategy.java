package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest;

import java.math.BigDecimal;

public class DailyCompoundingInterestStrategy implements InterestCalculationStrategy {

    private final BigDecimal annualRate;

    public DailyCompoundingInterestStrategy(BigDecimal annualRate) {
        this.annualRate = annualRate;
    }

    @Override
    public BigDecimal calculateInterest(BigDecimal balance) {
        BigDecimal dailyRate = annualRate.divide(BigDecimal.valueOf(365), 10, BigDecimal.ROUND_HALF_UP);
        return balance.multiply(dailyRate);
    }
}