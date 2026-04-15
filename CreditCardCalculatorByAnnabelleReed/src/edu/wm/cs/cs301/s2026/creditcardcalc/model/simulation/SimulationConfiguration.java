package edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation;

import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategy;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.InterestCalculationStrategy;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.minimum.MinimumPaymentStrategy;

public class SimulationConfiguration {

    private final PaymentStrategy paymentStrategy;
    private final InterestCalculationStrategy interestStrategy;
    private final MinimumPaymentStrategy minimumStrategy;

    public SimulationConfiguration(
            PaymentStrategy paymentStrategy,
            InterestCalculationStrategy interestStrategy,
            MinimumPaymentStrategy minimumStrategy) {

        this.paymentStrategy = paymentStrategy;
        this.interestStrategy = interestStrategy;
        this.minimumStrategy = minimumStrategy;
    }

    public PaymentStrategy getPaymentStrategy() {
        return paymentStrategy;
    }

    public InterestCalculationStrategy getInterestStrategy() {
        return interestStrategy;
    }

    public MinimumPaymentStrategy getMinimumStrategy() {
        return minimumStrategy;
    }
}