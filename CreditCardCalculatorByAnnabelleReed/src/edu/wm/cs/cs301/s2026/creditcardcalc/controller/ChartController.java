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
 * <p>This controller registers as a {@link SimulationListener} and is notified
 * automatically when the {@link SimulationResultPublisher} fires. It builds
 * lightweight data-transfer objects (simple parallel arrays) from the domain
 * model so the view layer has no dependency on domain classes.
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
        public final double[] days;
        public final double[] balances;
        public final double[] cumulativeInterest;
        public final double[] monthlyInterest;
        public final int      monthsToPayoff;

        ChartDataset(String seriesLabel,
                     double[] days,
                     double[] balances,
                     double[] cumulativeInterest,
                     double[] monthlyInterest,
                     int monthsToPayoff) {
            this.seriesLabel        = seriesLabel;
            this.days               = days;
            this.balances           = balances;
            this.cumulativeInterest = cumulativeInterest;
            this.monthlyInterest    = monthlyInterest;
            this.monthsToPayoff     = monthsToPayoff;
        }
    }

    private final Consumer<List<ChartDataset>> onDatasetsReady;

    /** Accumulates results when running in compare mode. */
    private final List<ChartDataset> pendingDatasets = new ArrayList<>();
    private boolean compareMode = false;

    /**
     * @param publisher       the publisher to subscribe to
     * @param onDatasetsReady callback invoked on the EDT when datasets are ready;
     *                        receives the full list of series to render
     */
    public ChartController(SimulationResultPublisher publisher,
                            Consumer<List<ChartDataset>> onDatasetsReady) {
        Objects.requireNonNull(publisher);
        this.onDatasetsReady = Objects.requireNonNull(onDatasetsReady);
        publisher.addListener(this);
    }

    /**
     * Signals that the next batch of results should be accumulated and
     * delivered together (compare mode) or singly (single-run mode).
     *
     * @param compareMode true to accumulate; false to deliver immediately
     */
    public void setCompareMode(boolean compareMode) {
        this.compareMode = compareMode;
        if (!compareMode) pendingDatasets.clear();
    }

    // ─── SimulationListener ───────────────────────────────────────────────────

    @Override
    public void onSimulationComplete(SimulationResult result) {
        ChartDataset dataset = buildDataset(result);

        SwingUtilities.invokeLater(() -> {
            if (compareMode) {
                pendingDatasets.add(dataset);
                // The caller flushes via flushPendingDatasets() after all strategies finish
            } else {
                pendingDatasets.clear();
                pendingDatasets.add(dataset);
                onDatasetsReady.accept(new ArrayList<>(pendingDatasets));
            }
        });
    }

    @Override
    public void onSimulationError(String message) {
        // Clear any partial compare-mode accumulation
        SwingUtilities.invokeLater(pendingDatasets::clear);
    }

    /**
     * In compare mode, delivers all accumulated datasets to the view at once.
     * Call this after all strategies have finished running.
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

    /**
     * Converts a {@link SimulationResult} into a {@link ChartDataset}.
     *
     * <p>Daily balance data is used for the balance-over-time series;
     * statement cycle data drives the monthly interest bar chart.
     *
     * @param result the completed simulation result
     * @return chart-ready data
     */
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

        // Monthly interest from statement cycles
        List<StatementCycle> cycles = result.getStatementCycles();
        double[] monthlyInterest    = new double[cycles.size()];
        for (int i = 0; i < cycles.size(); i++) {
            monthlyInterest[i] = cycles.get(i).getTotalInterest().doubleValue();
        }

        return new ChartDataset(
                result.getStrategyLabel(),
                days,
                balances,
                cumulativeInterest,
                monthlyInterest,
                result.getMonthsToPayoff());
    }
}