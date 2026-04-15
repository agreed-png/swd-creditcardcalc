package edu.wm.cs.cs301.s2026.creditcardcalc.factory;

import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.minimum.*;

/**
 * Creates strategy implementations based on user selections.
 *
 * Design Patterns:
 * - Factory Method
 */

public class StrategyFactory {

    public PaymentStrategy createPaymentStrategy(String type) {

        return switch(type) {
            case "FULL" -> new FullPaymentStrategy();
            case "FIXED" -> new FixedPaymentStrategy();
            case "MINIMUM" -> new MinimumPaymentOnlyStrategy();
            default -> new NoPaymentStrategy();
        };
    }

    public InterestCalculationStrategy createInterestStrategy(String type) {

        return new DailyCompoundingInterestStrategy();
    }

    public MinimumPaymentStrategy createMinimumStrategy() {
        return new PercentageMinimumPaymentStrategy();
    }
}