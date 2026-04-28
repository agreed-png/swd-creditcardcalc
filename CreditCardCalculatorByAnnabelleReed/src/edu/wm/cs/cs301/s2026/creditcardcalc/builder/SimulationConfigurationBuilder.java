package edu.wm.cs.cs301.s2026.creditcardcalc.builder;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.InterestCalculationStrategy;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategy;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Builder for {@link SimulationConfiguration}.
 *
 * <p>Prevents invalid or incomplete configurations by enforcing required fields
 * at {@link #build()} time. Provides a fluent API for readable setup code:
 *
 * <pre>{@code
 * SimulationConfiguration config = new SimulationConfigurationBuilder()
 *     .startDate(LocalDate.of(2024, 1, 1))
 *     .endDate(LocalDate.of(2025, 1, 1))
 *     .addPaymentStrategy(PaymentStrategy.FULL)
 *     .interestStrategy(new DailyCompoundingInterestStrategy())
 *     .compareMode(true)
 *     .build();
 * }</pre>
 *
 * <p>Design Pattern: Builder
 */
public class SimulationConfigurationBuilder {

    private LocalDate startDate;
    private LocalDate endDate;
    private final List<PaymentStrategy> paymentStrategies = new ArrayList<>();
    private InterestCalculationStrategy interestStrategy;
    private boolean compareMode = false;
    private boolean historicalMode = false;

    /** Sets the first day of the simulation range. */
    public SimulationConfigurationBuilder startDate(LocalDate startDate) {
        this.startDate = startDate;
        return this;
    }

    /** Sets the last day of the simulation range. */
    public SimulationConfigurationBuilder endDate(LocalDate endDate) {
        this.endDate = endDate;
        return this;
    }

    /**
     * Adds one payment strategy to run during the simulation.
     * Call multiple times to compare strategies side-by-side.
     */
    public SimulationConfigurationBuilder addPaymentStrategy(PaymentStrategy strategy) {
        Objects.requireNonNull(strategy, "strategy must not be null");
        this.paymentStrategies.add(strategy);
        return this;
    }

    /** Sets the interest calculation algorithm. */
    public SimulationConfigurationBuilder interestStrategy(InterestCalculationStrategy strategy) {
        this.interestStrategy = strategy;
        return this;
    }

    /**
     * When true, runs all registered payment strategies and returns
     * a multi-series comparison result.
     */
    public SimulationConfigurationBuilder compareMode(boolean compareMode) {
        this.compareMode = compareMode;
        return this;
    }

    /**
     * When true, CSV payment transactions are replayed as-is (Historical View).
     * When false, CSV payments are ignored and the PaymentStrategy drives payments
     * (What-if Simulator). Defaults to false.
     */
    public SimulationConfigurationBuilder historicalMode(boolean historicalMode) {
        this.historicalMode = historicalMode;
        return this;
    }

    /**
     * Validates and assembles the {@link SimulationConfiguration}.
     *
     * @return a fully validated configuration object
     * @throws IllegalStateException if required fields are missing or invalid
     */
    public SimulationConfiguration build() {
        if (startDate == null)       throw new IllegalStateException("startDate is required");
        if (endDate == null)         throw new IllegalStateException("endDate is required");
        if (endDate.isBefore(startDate))
            throw new IllegalStateException("endDate must be on or after startDate");
        if (interestStrategy == null)
            throw new IllegalStateException("interestStrategy is required");
        if (paymentStrategies.isEmpty())
            throw new IllegalStateException("at least one payment strategy is required");

        return new SimulationConfiguration(
                startDate, endDate, paymentStrategies, interestStrategy,
                compareMode, historicalMode);
    }
}