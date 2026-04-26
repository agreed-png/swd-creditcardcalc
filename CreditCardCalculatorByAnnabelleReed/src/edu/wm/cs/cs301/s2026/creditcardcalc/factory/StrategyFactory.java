package edu.wm.cs.cs301.s2026.creditcardcalc.factory;

import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.InterestCalculationStrategy;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.InterestStrategyType;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategy;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategyType;

import java.math.BigDecimal;

/**
 * Creates {@link PaymentStrategy} and {@link InterestCalculationStrategy}
 * instances based on user selections from the UI.
 *
 * <p>Controllers call this factory with an enum value (which maps directly
 * to a UI dropdown choice) and receive back the correct strategy instance.
 * No service or controller needs a {@code new} keyword for strategies —
 * all creation is centralized here.
 *
 * <p>Design Pattern: Factory Method
 */
public class StrategyFactory {

    /**
     * Creates a {@link PaymentStrategy} for the given type.
     *
     * @param type        the payment strategy type selected by the user
     * @param fixedAmount required when {@code type == FIXED}; ignored otherwise
     * @return a concrete PaymentStrategy implementation
     * @throws IllegalArgumentException if type is null or FIXED without a valid amount
     */
    public PaymentStrategy createPaymentStrategy(PaymentStrategyType type,
                                                  BigDecimal fixedAmount) {
        if (type == null) throw new IllegalArgumentException("type must not be null");

        return switch (type) {
            case FULL_PAYMENT      -> new edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.FullPaymentStrategy();
            case MINIMUM_ONLY      -> new edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.MinimumPaymentOnlyStrategy();
            case NO_PAYMENT        -> new edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.NoPaymentStrategy();
            case FIXED_AMOUNT      -> {
                if (fixedAmount == null || fixedAmount.compareTo(BigDecimal.ZERO) <= 0) {
                    throw new IllegalArgumentException(
                            "fixedAmount must be positive for FIXED_AMOUNT strategy");
                }
                yield new edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.FixedPaymentStrategy(fixedAmount);
            }
        };
    }

    /**
     * Creates an {@link InterestCalculationStrategy} for the given type.
     *
     * @param type the interest strategy type selected by the user
     * @return a concrete InterestCalculationStrategy implementation
     */
    public InterestCalculationStrategy createInterestStrategy(InterestStrategyType type) {
        if (type == null) throw new IllegalArgumentException("type must not be null");

        return switch (type) {
            case DAILY_COMPOUNDING     -> new edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.DailyCompoundingInterestStrategy();
            case AVERAGE_DAILY_BALANCE -> new edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.AverageDailyBalanceStrategy();
        };
    }
}