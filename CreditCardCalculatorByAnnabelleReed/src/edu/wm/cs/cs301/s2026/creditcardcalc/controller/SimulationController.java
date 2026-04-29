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
                    .endDate(latestTransactionDate(startDate))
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
     * Runs all provided strategies in compare mode.
     * End date is computed as 50 years from the CSV start (matches MAX_CYCLES cap).
     */
    public void onCompareStrategies(List<PaymentStrategyType> paymentTypes,
                                     InterestStrategyType interestType,
                                     LocalDate startDate,
                                     BigDecimal fixedAmount,
                                     java.awt.Component parentComponent,
                                     Runnable onComplete) {
        if (!stateContext.canCompare()) {
            showError(parentComponent, "Cannot compare strategies in the current state.");
            return;
        }

        // What-if runs until payoff; cap at 50 years to match MAX_CYCLES in SimulationService
        LocalDate whatIfEndDate = earliestTransactionDate(startDate).plusYears(50);

        try {
            List<PaymentStrategy> strategies = new ArrayList<>();
            for (PaymentStrategyType type : paymentTypes) {
                // NO_PAYMENT is an internal implementation detail for historical mode — never compare it
                if (type == PaymentStrategyType.NO_PAYMENT) continue;
                // FIXED_AMOUNT requires a dollar value; skip silently if none was provided
                if (type == PaymentStrategyType.FIXED_AMOUNT) {
                    if (fixedAmount == null || fixedAmount.compareTo(BigDecimal.ZERO) <= 0) continue;
                    strategies.add(strategyFactory.createPaymentStrategy(type, fixedAmount));
                    continue;
                }
                strategies.add(strategyFactory.createPaymentStrategy(type, null));
            }

            SimulationConfiguration baseConfig = new SimulationConfigurationBuilder()
                    .startDate(earliestTransactionDate(startDate))
                    .endDate(whatIfEndDate)
                    .addPaymentStrategy(strategies.get(0))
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