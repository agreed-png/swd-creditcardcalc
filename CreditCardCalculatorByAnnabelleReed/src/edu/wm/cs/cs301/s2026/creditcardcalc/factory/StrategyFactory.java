package edu.wm.cs.cs301.s2026.creditcardcalc.factory;

import java.math.BigDecimal;

import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.minimum.*;

public class StrategyFactory {

    public PaymentStrategy createPaymentStrategy(String type, BigDecimal value) {

        return switch (type) {
            case "FULL" -> new FullPaymentStrategy();
            case "FIXED" -> new FixedPaymentStrategy(value);
            case "MINIMUM" -> new MinimumPaymentOnlyStrategy();
            default -> new NoPaymentStrategy();
        };
    }

    public InterestCalculationStrategy createInterestStrategy(String type, BigDecimal rate) {

        return switch (type) {
            case "DAILY_COMPOUND" ->
                    new DailyCompoundingInterestStrategy(rate);
            default ->
                    new DailyCompoundingInterestStrategy(rate);
        };
    }

    public MinimumPaymentStrategy createMinimumStrategy(String type, BigDecimal rate) {

        return new PercentageMinimumPaymentStrategy();
    }
}