package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationConfiguration;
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
 *   <li>Applies payments at the end of each billing cycle.</li>
 *   <li>Publishes each {@link SimulationResult} to registered observers.</li>
 * </ul>
 *
 * <p>Design Pattern: Facade
 */
public class SimulationService {

    private static final int MAX_CYCLES = 600; // 50-year safety cap

    private final SimulationResultPublisher publisher;

    public SimulationService(SimulationResultPublisher publisher) {
        this.publisher = Objects.requireNonNull(publisher, "publisher must not be null");
    }

    /**
     * Runs a simulation for each payment strategy in the configuration,
     * publishing one {@link SimulationResult} per strategy.
     *
     * @param account       the account whose transactions drive the simulation
     * @param configuration the validated simulation parameters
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

        // Phase 1: compute full daily balance timeline
        List<DailyBalance> dailyBalances = calculator.calculate(
                account,
                configuration.getStartDate(),
                configuration.getEndDate());

        // Phase 2: slice into billing cycles
        List<StatementCycle> cycles = cycleManager.buildCycles(dailyBalances);

        // Phase 3: walk cycles, apply payments, track totals
        // KEY FIX: we track the running balance after payment so each cycle
        // starts from the correct post-payment balance, not the full pre-payment balance.
        BigDecimal totalInterest   = BigDecimal.ZERO;
        BigDecimal totalPayments   = BigDecimal.ZERO;
        int        monthsToPayoff  = cycles.size();
        List<StatementCycle> paid  = new ArrayList<>();

        // This tracks the balance carried forward after each payment.
        // It starts at zero and accumulates — the daily balance timeline
        // already has purchases and interest baked in, so we just need to
        // track the payment reductions cycle by cycle.
        BigDecimal carryForwardReduction = BigDecimal.ZERO;

        for (int i = 0; i < cycles.size() && i < MAX_CYCLES; i++) {
            StatementCycle cycle = cycles.get(i);

            // Effective statement balance = what the timeline shows minus prior payments
            BigDecimal effectiveBalance = cycle.getStatementBalance()
                    .subtract(carryForwardReduction)
                    .max(BigDecimal.ZERO);

            totalInterest = totalInterest.add(cycle.getTotalInterest());

            // Build a temporary cycle with the effective balance for payment calculation
            StatementCycle effectiveCycle = new StatementCycle(
                    cycle.getCycleStart(),
                    cycle.getCycleEnd(),
                    cycle.getDailyBalances(),
                    effectiveBalance,
                    cycle.getTotalInterest(),
                    cycle.getMinimumPaymentDue()
            );

            BigDecimal payment = paymentStrategy.calculatePayment(
                    effectiveCycle, account.getConfiguration());

            // Cap payment at effective balance — can't pay more than you owe
            payment = payment.min(effectiveBalance);
            totalPayments        = totalPayments.add(payment);
            carryForwardReduction = carryForwardReduction.add(payment);

            paid.add(effectiveCycle);

            // Check if fully paid off
            if (effectiveBalance.subtract(payment).compareTo(BigDecimal.ZERO) <= 0) {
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