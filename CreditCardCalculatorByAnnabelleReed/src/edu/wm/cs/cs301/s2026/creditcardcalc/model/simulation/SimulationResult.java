package edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycle;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategy;

import java.math.BigDecimal;
import java.util.Collections;
import java.util.List;

/**
 * Holds the complete output of a single simulation run.
 *
 * <p>Produced by {@link edu.wm.cs.cs301.s2026.creditcardcalc.service.SimulationService}
 * and broadcast to observers via
 * {@link edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationResultPublisher}.
 */
public class SimulationResult {

    private final String strategyLabel;
    private final List<DailyBalance> dailyBalances;
    private final List<StatementCycle> statementCycles;
    private final BigDecimal totalInterestPaid;
    private final BigDecimal totalPrincipalPaid;
    private final int monthsToPayoff;
    private final BigDecimal totalPurchases;

    /**
     * Constructs a completed SimulationResult.
     *
     * @param strategyLabel      display name of the payment strategy used
     * @param dailyBalances      day-by-day balance records
     * @param statementCycles    billing cycle summaries
     * @param totalInterestPaid  sum of all interest charged during the simulation
     * @param totalPrincipalPaid sum of all principal paid down
     * @param monthsToPayoff     number of billing cycles until balance reaches zero
     */
    public SimulationResult(String strategyLabel,
                             List<DailyBalance> dailyBalances,
                             List<StatementCycle> statementCycles,
                             BigDecimal totalInterestPaid,
                             BigDecimal totalPrincipalPaid,
                             int monthsToPayoff, BigDecimal totalPurchases) {
        this.strategyLabel      = strategyLabel;
        this.dailyBalances      = Collections.unmodifiableList(dailyBalances);
        this.statementCycles    = Collections.unmodifiableList(statementCycles);
        this.totalInterestPaid  = totalInterestPaid;
        this.totalPrincipalPaid = totalPrincipalPaid;
        this.monthsToPayoff     = monthsToPayoff;
        this.totalPurchases     = totalPurchases != null ? totalPurchases : BigDecimal.ZERO;
    }

    public String getStrategyLabel()              { return strategyLabel; }
    public List<DailyBalance> getDailyBalances()  { return dailyBalances; }
    public List<StatementCycle> getStatementCycles() { return statementCycles; }
    public BigDecimal getTotalInterestPaid()      { return totalInterestPaid; }
    public BigDecimal getTotalPrincipalPaid()     { return totalPrincipalPaid; }
    public int getMonthsToPayoff()                { return monthsToPayoff; }
    public BigDecimal getTotalPurchases()           { return totalPurchases; }

}