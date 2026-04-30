package edu.wm.cs.cs301.s2026.creditcardcalc.controller;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationResult;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycle;
import edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationListener;
import edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationResultPublisher;

import javax.swing.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Converts {@link SimulationResult} objects into chart-ready data structures
 * and delivers them to the view via callbacks.
 *
 * <p>Design Pattern: MVC Controller, Observer (Subscriber)
 */
public class ChartController implements SimulationListener {

    /**
     * Lightweight data-transfer object containing everything the view needs
     * to draw a single chart series.
     */
    public static class ChartDataset {
        public final String   seriesLabel;
        public final double[] days;               // daily index (0..N)
        public final double[] balances;           // daily closing balance
        public final double[] cumulativeInterest; // running interest total per day
        public final double[] monthlyInterest;    // interest charged per statement cycle
        public final int      monthsToPayoff;

        // ── Step 8: summary metrics and monthly series ────────────────────────
        public final double[] monthlyBalances;  // end-of-cycle effective balance, one per cycle
        public final double[] monthlyPayments;  // payment applied per cycle
        public final double   totalPurchases;   // sum of all PURCHASE transactions
        public final double   totalPayments;    // total paid across all cycles
        public final double   totalInterest;    // total interest charged
        public final double   endingBalance;    // balance at end of last cycle

        ChartDataset(String   seriesLabel,
                     double[] days,
                     double[] balances,
                     double[] cumulativeInterest,
                     double[] monthlyInterest,
                     int      monthsToPayoff,
                     double[] monthlyBalances,
                     double[] monthlyPayments,
                     double   totalPurchases,
                     double   totalPayments,
                     double   totalInterest,
                     double   endingBalance) {
            this.seriesLabel        = seriesLabel;
            this.days               = days;
            this.balances           = balances;
            this.cumulativeInterest = cumulativeInterest;
            this.monthlyInterest    = monthlyInterest;
            this.monthsToPayoff     = monthsToPayoff;
            this.monthlyBalances    = monthlyBalances;
            this.monthlyPayments    = monthlyPayments;
            this.totalPurchases     = totalPurchases;
            this.totalPayments      = totalPayments;
            this.totalInterest      = totalInterest;
            this.endingBalance      = endingBalance;
        }
    }

    private final Consumer<List<ChartDataset>> onDatasetsReady;

    /** Accumulates results when running in compare mode. */
    private final List<ChartDataset> pendingDatasets = new ArrayList<>();
    private boolean compareMode = false;

    /**
     * @param publisher       the publisher to subscribe to
     * @param onDatasetsReady callback invoked on the EDT when datasets are ready
     */
    public ChartController(SimulationResultPublisher publisher,
                            Consumer<List<ChartDataset>> onDatasetsReady) {
        Objects.requireNonNull(publisher);
        this.onDatasetsReady = Objects.requireNonNull(onDatasetsReady);
        publisher.addListener(this);
    }

    public void setCompareMode(boolean compareMode) {
        this.compareMode = compareMode;
        pendingDatasets.clear(); // always reset on any mode change
    }

    // ─── SimulationListener ───────────────────────────────────────────────────

    @Override
    public void onSimulationComplete(SimulationResult result) {
        ChartDataset dataset = buildDataset(result);

        SwingUtilities.invokeLater(() -> {
            if (compareMode) {
                pendingDatasets.add(dataset);
            } else {
                pendingDatasets.clear();
                pendingDatasets.add(dataset);
                onDatasetsReady.accept(new ArrayList<>(pendingDatasets));
            }
        });
    }

    @Override
    public void onSimulationError(String message) {
        SwingUtilities.invokeLater(pendingDatasets::clear);
    }

    /**
     * In compare mode, delivers all accumulated datasets to the view at once.
     */
    public void flushPendingDatasets() {
        SwingUtilities.invokeLater(() -> {
            if (!pendingDatasets.isEmpty()) {
                onDatasetsReady.accept(new ArrayList<>(pendingDatasets));
                pendingDatasets.clear();
            }
        });
    }

    // ─── Data conversion ─────────────────────────────────────────────────────

    private ChartDataset buildDataset(SimulationResult result) {
        List<DailyBalance> daily = result.getDailyBalances();

        double[] days               = new double[daily.size()];
        double[] balances           = new double[daily.size()];
        double[] cumulativeInterest = new double[daily.size()];

        double runningInterest = 0.0;
        for (int i = 0; i < daily.size(); i++) {
            DailyBalance db = daily.get(i);
            days[i]               = i;
            balances[i]           = db.getClosingBalance().doubleValue();
            runningInterest      += db.getInterestAccrued().doubleValue();
            cumulativeInterest[i] = runningInterest;
        }

        // Per-cycle data for monthly charts
        List<StatementCycle> cycles = result.getStatementCycles();
        double[] monthlyInterest = new double[cycles.size()];
        double[] monthlyBalances = new double[cycles.size()];
        double[] monthlyPayments = new double[cycles.size()];
        for (int i = 0; i < cycles.size(); i++) {
            monthlyInterest[i] = cycles.get(i).getTotalInterest().doubleValue();
            // Post-payment balance: what is actually owed after this cycle's payment.
            // statementBalance is before payment, so subtract paymentApplied and clamp to 0.
            monthlyBalances[i] = Math.max(0.0,
                    cycles.get(i).getStatementBalance()
                                 .subtract(cycles.get(i).getPaymentApplied())
                                 .doubleValue());
            monthlyPayments[i] = cycles.get(i).getPaymentApplied().doubleValue();
        }

        double endingBalance = monthlyBalances.length > 0
                ? monthlyBalances[monthlyBalances.length - 1] : 0.0;

        return new ChartDataset(
                result.getStrategyLabel(),
                days,
                balances,
                cumulativeInterest,
                monthlyInterest,
                result.getMonthsToPayoff(),
                monthlyBalances,
                monthlyPayments,
                result.getTotalPurchases().doubleValue(),
                result.getTotalPrincipalPaid().doubleValue(),
                result.getTotalInterestPaid().doubleValue(),
                endingBalance);
    }
}