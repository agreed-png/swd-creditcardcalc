package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationResult;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycle;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycleManager;
import edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationResultPublisher;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategy;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Executes historical and what-if payment simulations.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Runs one or more payment strategies against a loaded account.</li>
 *   <li>Builds statement cycles from the daily balance timeline.</li>
 *   <li>Applies payments at the end of each cycle and re-simulates forward.</li>
 *   <li>Publishes each {@link SimulationResult} to registered observers.</li>
 * </ul>
 *
 * <p>Design Pattern: Facade — hides the complexity of wiring
 * {@link InterestCalculationService}, {@link StatementCycleManager},
 * and {@link SimulationResultPublisher} together.
 */
public class SimulationService {

    private static final int MAX_CYCLES = 600; // 50-year safety cap

    private final SimulationResultPublisher publisher;

    /**
     * @param publisher the observer hub that views listen on; must not be null
     */
    public SimulationService(SimulationResultPublisher publisher) {
        this.publisher = Objects.requireNonNull(publisher, "publisher must not be null");
    }

    /**
     * Runs a simulation for each payment strategy contained in the configuration,
     * publishing one {@link SimulationResult} per strategy.
     *
     * <p>Each simulation starts from the account's earliest transaction and
     * iterates billing cycles until the balance is zero or {@code MAX_CYCLES}
     * is reached.
     *
     * @param account       the account whose transaction history drives the simulation
     * @param configuration built via
     *                      {@link edu.wm.cs.cs301.s2026.creditcardcalc.builder.SimulationConfigurationBuilder}
     */
    public void runSimulation(Account account, SimulationConfiguration configuration) {
        Objects.requireNonNull(account,       "account must not be null");
        Objects.requireNonNull(configuration, "configuration must not be null");

        InterestCalculationService calculator =
                new InterestCalculationService(configuration.getInterestStrategy());

        StatementCycleManager cycleManager =
                new StatementCycleManager(account.getConfiguration());

        for (PaymentStrategy paymentStrategy : configuration.getPaymentStrategies()) {
            try {
                SimulationResult result = simulateSingleStrategy(
                        account, calculator, cycleManager, paymentStrategy, configuration);
                publisher.publishResult(result);
            } catch (Exception e) {
                publisher.publishError("Simulation failed for strategy '"
                        + paymentStrategy.getDisplayName() + "': " + e.getMessage());
            }
        }
    }

    // ─── Private simulation engine ────────────────────────────────────────────

    private SimulationResult simulateSingleStrategy(
            Account account,
            InterestCalculationService calculator,
            StatementCycleManager cycleManager,
            PaymentStrategy paymentStrategy,
            SimulationConfiguration configuration) {

        // Phase 1: compute full daily balance timeline using actual transactions
        List<DailyBalance> dailyBalances = calculator.calculate(
                account,
                configuration.getStartDate(),
                configuration.getEndDate());

        // Phase 2: slice into billing cycles
        List<StatementCycle> cycles = cycleManager.buildCycles(dailyBalances);

        // Phase 3: apply the payment strategy at the end of each cycle and
        //          accumulate summary totals
        BigDecimal totalInterest  = BigDecimal.ZERO;
        BigDecimal totalPayments  = BigDecimal.ZERO;
        int        monthsToPayoff = cycles.size();
        List<StatementCycle> paid = new ArrayList<>();

        for (int i = 0; i < cycles.size() && i < MAX_CYCLES; i++) {
            StatementCycle cycle = cycles.get(i);
            totalInterest = totalInterest.add(cycle.getTotalInterest());

            BigDecimal payment = paymentStrategy.calculatePayment(
                    cycle, account.getConfiguration());
            totalPayments = totalPayments.add(payment);

            paid.add(cycle);

            // If balance after payment is zero or negative, payoff has occurred
            BigDecimal remaining = cycle.getStatementBalance().subtract(payment);
            if (remaining.compareTo(BigDecimal.ZERO) <= 0) {
                monthsToPayoff = i + 1;
                break;
            }
        }

        return new SimulationResult(
                paymentStrategy.getDisplayName(),
                dailyBalances,
                paid,
                totalInterest,
                totalPayments,
                monthsToPayoff);
    }
}