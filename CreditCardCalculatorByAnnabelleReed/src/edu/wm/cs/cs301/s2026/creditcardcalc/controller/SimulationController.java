package edu.wm.cs.cs301.s2026.creditcardcalc.controller;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.builder.SimulationConfigurationBuilder;
import edu.wm.cs.cs301.s2026.creditcardcalc.command.CommandException;
import edu.wm.cs.cs301.s2026.creditcardcalc.command.CompareStrategiesCommand;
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

    /**
     * @param simulationService the facade that runs calculations
     * @param publisher         used to register this controller as an observer
     * @param strategyFactory   creates strategy instances from UI enum values
     * @param stateContext      manages state transitions around simulation lifecycle
     */
    public SimulationController(SimulationService simulationService,
                                  SimulationResultPublisher publisher,
                                  StrategyFactory strategyFactory,
                                  ApplicationStateContext stateContext) {
        this.simulationService = Objects.requireNonNull(simulationService);
        this.publisher         = Objects.requireNonNull(publisher);
        this.strategyFactory   = Objects.requireNonNull(strategyFactory);
        this.stateContext      = Objects.requireNonNull(stateContext);

        // Register for lifecycle transitions
        publisher.addListener(this);
    }

    // ─── Public action handlers ───────────────────────────────────────────────

    /**
     * Runs the Historical View — replays the CSV transactions exactly as they
     * occurred, including real payment rows. No what-if strategy is applied.
     * This corresponds to step 7–8 in the Use Case.
     */
    public void onViewHistorical(LocalDate startDate,
                                  LocalDate endDate,
                                  InterestStrategyType interestType,
                                  java.awt.Component parentComponent) {
        if (!stateContext.canRunSimulation()) {
            showError(parentComponent, "Please load a CSV file first.");
            return;
        }
        try {
            SimulationConfiguration config = new SimulationConfigurationBuilder()
                    .startDate(startDate)
                    .endDate(endDate)
                    // NoPaymentStrategy is a safe placeholder — Phase 3 payments are
                    // irrelevant in historical mode because CSV payments drive the balance.
                    .addPaymentStrategy(new edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.NoPaymentStrategy() {
                        @Override public String getDisplayName() { return "Historical"; }
                    })
                    .interestStrategy(strategyFactory.createInterestStrategy(interestType))
                    .compareMode(false)
                    .historicalMode(true)   // Historical: include CSV payment rows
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
     * Runs a single simulation for the given strategy type.
     *
     * @param paymentType     the payment strategy selected by the user
     * @param interestType    the interest algorithm selected by the user
     * @param fixedAmount     required when paymentType == FIXED_AMOUNT; null otherwise
     * @param startDate       simulation start date
     * @param endDate         simulation end date
     * @param parentComponent Swing parent for error dialogs
     */
    public void onRunSimulation(PaymentStrategyType paymentType,
                                 InterestStrategyType interestType,
                                 BigDecimal fixedAmount,
                                 LocalDate startDate,
                                 LocalDate endDate,
                                 java.awt.Component parentComponent) {
        if (!stateContext.canRunSimulation()) {
            showError(parentComponent, "Please load a CSV and configure the simulation first.");
            return;
        }

        try {
            SimulationConfiguration config = new SimulationConfigurationBuilder()
                    .startDate(startDate)
                    .endDate(endDate)
                    .addPaymentStrategy(
                            strategyFactory.createPaymentStrategy(paymentType, fixedAmount))
                    .interestStrategy(
                            strategyFactory.createInterestStrategy(interestType))
                    .compareMode(false)
                    .historicalMode(false)   // What-if: CSV payments ignored, strategy drives payments
                    .build();

            stateContext.transitionToSimulationRunning();

            RunSimulationCommand cmd = new RunSimulationCommand(
                    currentAccount, config, simulationService);

            // Run on a background thread to keep the UI responsive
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
     * Runs all provided strategies in compare mode so the chart overlays them.
     *
     * @param paymentTypes    the payment strategies to compare
     * @param interestType    the interest algorithm to use for all runs
     * @param startDate       simulation start date
     * @param endDate         simulation end date
     * @param parentComponent Swing parent for error dialogs
     */
    public void onCompareStrategies(List<PaymentStrategyType> paymentTypes,
                                     InterestStrategyType interestType,
                                     LocalDate startDate,
                                     LocalDate endDate,
                                     java.awt.Component parentComponent,
                                     Runnable onComplete) {
        if (!stateContext.canCompare()) {
            showError(parentComponent, "Cannot compare strategies in the current state.");
            return;
        }

        try {
            List<PaymentStrategy> strategies = new ArrayList<>();
            for (PaymentStrategyType type : paymentTypes) {
                // Bug 2 fix: FIXED_AMOUNT requires a user-supplied dollar amount,
                // so it cannot be included in a general "compare all" run where
                // no amount has been chosen. Skip it here; users can run it
                // individually via the Run Simulation button with a fixed amount set.
                if (type == PaymentStrategyType.FIXED_AMOUNT) continue;
                strategies.add(strategyFactory.createPaymentStrategy(type, null));
            }

            SimulationConfiguration baseConfig = new SimulationConfigurationBuilder()
                    .startDate(startDate)
                    .endDate(endDate)
                    .addPaymentStrategy(strategies.get(0))   // required by builder validation
                    .interestStrategy(strategyFactory.createInterestStrategy(interestType))
                    .compareMode(true)
                    .build();

            stateContext.transitionToSimulationRunning();

            CompareStrategiesCommand cmd = new CompareStrategiesCommand(
                    currentAccount, baseConfig, strategies, simulationService);

            SwingWorker<Void, Void> worker = new SwingWorker<>() {
                @Override protected Void doInBackground() throws Exception {
                    cmd.execute();
                    return null;
                }
                @Override protected void done() {
                    try {
                        get();
                        // Deliver all accumulated datasets to the chart view now
                        // that every strategy has finished running.
                        if (onComplete != null) onComplete.run();
                    } catch (Exception e) {
                        showError(parentComponent, "Comparison error: " + e.getMessage());
                        stateContext.transitionToConfigured();
                    }
                }
            };
            worker.execute();

        } catch (Exception e) {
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
        // Must update Swing components on the EDT
        SwingUtilities.invokeLater(stateContext::transitionToResultsAvailable);
    }

    @Override
    public void onSimulationError(String message) {
        SwingUtilities.invokeLater(stateContext::transitionToConfigured);
    }

    // ─── Helper ──────────────────────────────────────────────────────────────

    private void showError(java.awt.Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
}