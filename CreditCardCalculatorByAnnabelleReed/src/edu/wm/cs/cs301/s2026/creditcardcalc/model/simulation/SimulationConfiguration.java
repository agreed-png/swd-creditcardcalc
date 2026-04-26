package edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation;

import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.InterestCalculationStrategy;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategy;

import java.time.LocalDate;
import java.util.List;

/**
 * Immutable configuration object produced by {@link SimulationConfigurationBuilder}.
 *
 * <p>Instances can only be obtained through the builder, which validates all
 * fields before constructing this object — guaranteeing it is always valid.
 */
public final class SimulationConfiguration {

    private final LocalDate startDate;
    private final LocalDate endDate;
    private final List<PaymentStrategy> paymentStrategies;
    private final InterestCalculationStrategy interestStrategy;
    private final boolean compareMode;

    /**
     * Package-private constructor — use {@link SimulationConfigurationBuilder} to create.
     */
    public SimulationConfiguration(LocalDate startDate,
                              LocalDate endDate,
                              List<PaymentStrategy> paymentStrategies,
                              InterestCalculationStrategy interestStrategy,
                              boolean compareMode) {
        this.startDate         = startDate;
        this.endDate           = endDate;
        this.paymentStrategies = List.copyOf(paymentStrategies);
        this.interestStrategy  = interestStrategy;
        this.compareMode       = compareMode;
    }

    /** @return the first day of the simulation date range */
    public LocalDate getStartDate()                       { return startDate; }

    /** @return the last day of the simulation date range */
    public LocalDate getEndDate()                         { return endDate; }

    /** @return all payment strategies to run (one result published per strategy) */
    public List<PaymentStrategy> getPaymentStrategies()   { return paymentStrategies; }

    /** @return the interest calculation algorithm to use */
    public InterestCalculationStrategy getInterestStrategy() { return interestStrategy; }

    /**
     * When true, {@link edu.wm.cs.cs301.s2026.creditcardcalc.service.SimulationService}
     * runs all strategies and the chart controller renders them on a single graph.
     *
     * @return true if compare mode is enabled
     */
    public boolean isCompareMode()                        { return compareMode; }
}