package edu.wm.cs.cs301.s2026.creditcardcalc.builder;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategy;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.InterestCalculationStrategy;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.minimum.MinimumPaymentStrategy;

/**
 * Builder used to construct SimulationConfiguration objects.
 *
 * Responsibilities:
 * - Prevents invalid configurations.
 * - Provides fluent API for setup.
 *
 * Design Patterns:
 * - Builder
 */

public class SimulationConfigurationBuilder {

    private PaymentStrategy paymentStrategy;
    private InterestCalculationStrategy interestStrategy;
    private MinimumPaymentStrategy minimumStrategy;

    public SimulationConfigurationBuilder payment(PaymentStrategy s) {
        this.paymentStrategy = s;
        return this;
    }

    public SimulationConfigurationBuilder interest(InterestCalculationStrategy s) {
        this.interestStrategy = s;
        return this;
    }

    public SimulationConfigurationBuilder minimum(MinimumPaymentStrategy s) {
        this.minimumStrategy = s;
        return this;
    }

    public SimulationConfiguration build() {

        if(paymentStrategy == null || interestStrategy == null)
            throw new IllegalStateException("Missing strategies");

        return new SimulationConfiguration(
                paymentStrategy,
                interestStrategy,
                minimumStrategy
        );
    }
}