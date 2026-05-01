package edu.wm.cs.cs301.s2026.creditcardcalc.controller;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.builder.SimulationConfigurationBuilder;
import edu.wm.cs.cs301.s2026.creditcardcalc.command.CommandException;
import edu.wm.cs.cs301.s2026.creditcardcalc.command.RunSimulationCommand;
import edu.wm.cs.cs301.s2026.creditcardcalc.factory.StrategyFactory;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationListener;
import edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationResultPublisher;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.SimulationService;
import edu.wm.cs.cs301.s2026.creditcardcalc.state.ApplicationStateContext;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.InterestStrategyType;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategy;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategyType;

import javax.swing.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Reads configuration from the {@link edu.wm.cs.cs301.s2026.creditcardcalc.view.ConfigurationPanel},
 * constructs a {@link SimulationConfiguration} via the {@link SimulationConfigurationBuilder},
 * and fires the appropriate command.
 *
 * <p>Also registers itself as a {@link SimulationListener} so it can update the
 * {@link ApplicationStateContext} when a run finishes.
 *
 * <p>Design Pattern: MVC Controller
 */
public class SimulationController implements SimulationListener {

    private final SimulationService        simulationService;
    private final SimulationResultPublisher publisher;
    private final StrategyFactory          strategyFactory;
    private final ApplicationStateContext  stateContext;

    /** Set by MainController after a successful CSV load. */
    private Account currentAccount;

    public SimulationController(SimulationService simulationService,
                                  SimulationResultPublisher publisher,
                                  StrategyFactory strategyFactory,
                                  ApplicationStateContext stateContext) {
        this.simulationService = Objects.requireNonNull(simulationService);
        this.publisher         = Objects.requireNonNull(publisher);
        this.strategyFactory   = Objects.requireNonNull(strategyFactory);
        this.stateContext      = Objects.requireNonNull(stateContext);

        publisher.addListener(this);
    }

    // ─── Public action handlers ───────────────────────────────────────────────

    /**
     * Runs the Historical View — replays the CSV transactions exactly as they
     * occurred. End date is derived from the last transaction in the CSV.
     */
    public void onViewHistorical(LocalDate startDate,
                                  InterestStrategyType interestType,
                                  java.awt.Component parentComponent) {
        if (!stateContext.canRunSimulation()) {
            showError(parentComponent, "Please load a CSV file first.");
            return;
        }
        try {
            SimulationConfiguration config = new SimulationConfigurationBuilder()
                    .startDate(earliestTransactionDate(startDate))
                    .endDate(latestTransactionDate(startDate)
                    .withDayOfMonth(latestTransactionDate(startDate).lengthOfMonth()))
                    .addPaymentStrategy(new edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.NoPaymentStrategy() {
                        @Override public String getDisplayName() { return "Historical"; }
                    })
                    .interestStrategy(strategyFactory.createInterestStrategy(interestType))
                    .compareMode(false)
                    .historicalMode(true)
                    .build();

            stateContext.transitionToSimulationRunning();
            RunSimulationCommand cmd = new RunSimulationCommand(currentAccount, config, simulationService);

            new javax.swing.SwingWorker<Void, Void>() {
                @Override protected Void doInBackground() throws Exception { cmd.execute(); return null; }
                @Override protected void done() {
                    try { get(); }
                    catch (Exception e) {
                        showError(parentComponent, "Historical view error: " + e.getMessage());
                        stateContext.transitionToConfigured();
                    }
                }
            }.execute();

        } catch (IllegalStateException | IllegalArgumentException e) {
            showError(parentComponent, "Configuration error: " + e.getMessage());
        }
    }

    /**
     * Runs a single what-if simulation for the given strategy type.
     * End date is computed as 50 years from the CSV start (matches MAX_CYCLES cap),
     * so the simulation always runs until payoff.
     */
    public void onRunSimulation(PaymentStrategyType paymentType,
                                 InterestStrategyType interestType,
                                 BigDecimal fixedAmount,
                                 LocalDate startDate,
                                 java.awt.Component parentComponent) {
        if (!stateContext.canRunSimulation()) {
            showError(parentComponent, "Please load a CSV and configure the simulation first.");
            return;
        }

        // What-if runs until payoff; cap at 50 years to match MAX_CYCLES in SimulationService
        LocalDate whatIfEndDate = earliestTransactionDate(startDate).plusYears(50);

        try {
            SimulationConfiguration config = new SimulationConfigurationBuilder()
                    .startDate(earliestTransactionDate(startDate))
                    .endDate(whatIfEndDate)
                    .addPaymentStrategy(
                            strategyFactory.createPaymentStrategy(paymentType, fixedAmount))
                    .interestStrategy(
                            strategyFactory.createInterestStrategy(interestType))
                    .compareMode(false)
                    .historicalMode(false)
                    .build();

            stateContext.transitionToSimulationRunning();

            RunSimulationCommand cmd = new RunSimulationCommand(
                    currentAccount, config, simulationService);

            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override protected Void doInBackground() throws Exception {
                    cmd.execute();
                    return null;
                }
                @Override protected void done() {
                    try { get(); }
                    catch (Exception e) {
                        showError(parentComponent, "Simulation error: " + e.getMessage());
                        stateContext.transitionToConfigured();
                    }
                }
            };
            worker.execute();

        } catch (IllegalStateException | IllegalArgumentException e) {
            showError(parentComponent, "Configuration error: " + e.getMessage());
        }
    }
    
    /**
     * Runs the Historical View and the selected what-if strategy back-to-back
     * on a single background thread, accumulating both results so the chart
     * can display them as overlapping series.
     *
     * <p>This implements Steps 10–11 of the Use Case: after the user selects a
     * payment strategy (Step 9), the system recalculates (Step 10) and displays
     * the comparison view (Step 11) — actual vs simulated balance trajectories,
     * total interest, total payments, and payoff duration side by side.
     *
     * <p>The caller is responsible for setting compare mode on the ChartController
     * before invoking this method, and passing {@code chartController::flushPendingDatasets}
     * as {@code onAllComplete}.
     *
     * @param paymentType     the what-if payment strategy the user selected
     * @param interestType    the interest algorithm to use for both runs
     * @param fixedAmount     required when paymentType == FIXED_AMOUNT; null otherwise
     * @param startDate       fallback start date if no account is loaded
     * @param parentComponent Swing parent for error dialogs
     * @param onAllComplete   called on the EDT after both simulations finish
     */
    public void onRunComparison(PaymentStrategyType paymentType,
                                 InterestStrategyType interestType,
                                 BigDecimal fixedAmount,
                                 LocalDate startDate,
                                 java.awt.Component parentComponent,
                                 Runnable onAllComplete) {
        if (!stateContext.canRunSimulation()) {
            showError(parentComponent, "Please load a CSV file first.");
            return;
        }

        LocalDate csvStart  = earliestTransactionDate(startDate);
        LocalDate csvEnd    = latestTransactionDate(startDate);
        LocalDate whatIfEnd = csvStart.plusYears(50);

        try {
            // Historical — replays actual CSV transactions over the CSV date range
            SimulationConfiguration historicalConfig = new SimulationConfigurationBuilder()
                    .startDate(csvStart)
                    .endDate(csvEnd)
                    .addPaymentStrategy(
                            new edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.NoPaymentStrategy() {
                                @Override public String getDisplayName() { return "Historical (Actual)"; }
                            })
                    .interestStrategy(strategyFactory.createInterestStrategy(interestType))
                    .compareMode(false)
                    .historicalMode(true)
                    .build();

            // What-if — applies the chosen strategy, running until payoff (50-year cap)
            SimulationConfiguration whatIfConfig = new SimulationConfigurationBuilder()
                    .startDate(csvStart)
                    .endDate(whatIfEnd)
                    .addPaymentStrategy(
                            strategyFactory.createPaymentStrategy(paymentType, fixedAmount))
                    .interestStrategy(strategyFactory.createInterestStrategy(interestType))
                    .compareMode(false)
                    .historicalMode(false)
                    .build();

            stateContext.transitionToSimulationRunning();

            RunSimulationCommand historicalCmd = new RunSimulationCommand(
                    currentAccount, historicalConfig, simulationService);
            RunSimulationCommand whatIfCmd = new RunSimulationCommand(
                    currentAccount, whatIfConfig, simulationService);

            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override protected Void doInBackground() throws Exception {
                    historicalCmd.execute(); // publishes Historical (Actual) result
                    whatIfCmd.execute();     // publishes what-if strategy result
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        // Both results are now in pendingDatasets — deliver them all at once
                        if (onAllComplete != null) onAllComplete.run();
                    } catch (Exception e) {
                        showError(parentComponent, "Comparison error: " + e.getMessage());
                        stateContext.transitionToConfigured();
                    }
                }
            };
            worker.execute();

        } catch (IllegalStateException | IllegalArgumentException e) {
            showError(parentComponent, "Configuration error: " + e.getMessage());
        }
    }

    /** Called by MainController when a new account is loaded. */
    public void setAccount(Account account) {
        this.currentAccount = account;
    }

    // ─── SimulationListener ───────────────────────────────────────────────────

    @Override
    public void onSimulationComplete(
            edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationResult result) {
        SwingUtilities.invokeLater(stateContext::transitionToResultsAvailable);
    }

    @Override
    public void onSimulationError(String message) {
        SwingUtilities.invokeLater(stateContext::transitionToConfigured);
    }

    // ─── Helpers ─────────────────────────────────────────────────────────────

    private void showError(java.awt.Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }

    /**
     * Returns the date of the earliest transaction in the loaded account,
     * falling back to {@code configured} if no account is loaded yet.
     */
    private LocalDate earliestTransactionDate(LocalDate configured) {
        if (currentAccount == null || currentAccount.getTransactions().isEmpty())
            return configured;
        return currentAccount.getTransactions().stream()
                .map(t -> t.getDate())
                .min(LocalDate::compareTo)
                .orElse(configured);
    }

    /**
     * Returns the date of the latest transaction in the loaded account,
     * falling back to {@code configured} if no account is loaded yet.
     * Used as the natural end date for the Historical View.
     */
    private LocalDate latestTransactionDate(LocalDate configured) {
        if (currentAccount == null || currentAccount.getTransactions().isEmpty())
            return configured;
        return currentAccount.getTransactions().stream()
                .map(t -> t.getDate())
                .max(LocalDate::compareTo)
                .orElse(configured);
    }
}