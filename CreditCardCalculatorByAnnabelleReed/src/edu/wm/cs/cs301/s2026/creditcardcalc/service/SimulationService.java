package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationResult;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycle;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycleManager;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;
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
                new InterestCalculationService(configuration.getInterestStrategy(),
                                               configuration.isHistoricalMode());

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

        // Compute total purchases from the account's transaction history
        BigDecimal totalPurchases = account.getTransactions().stream()
                .filter(t -> t.getType() == Transaction.Type.PURCHASE)
                .map(Transaction::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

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

            // Rebuild with the final payment amount recorded
            paid.add(new StatementCycle(
                    cycle.getCycleStart(),
                    cycle.getCycleEnd(),
                    cycle.getDailyBalances(),
                    effectiveBalance,
                    cycle.getTotalInterest(),
                    cycle.getMinimumPaymentDue(),
                    payment));

            // Check if fully paid off
            if (effectiveBalance.subtract(payment).compareTo(BigDecimal.ZERO) <= 0) {
                monthsToPayoff = i + 1;
                break;
            }
        }
        
	    // In historical mode the strategy pays $0 — actual payments came from CSV rows.
	    // Replace strategy-computed totals and per-cycle amounts with real CSV payment data.
	    if (configuration.isHistoricalMode()) {
	        List<StatementCycle> adjusted = new ArrayList<>();
	        BigDecimal csvTotal = BigDecimal.ZERO;
	        for (StatementCycle cycle : paid) {
	            BigDecimal cyclePayment = account.getTransactions().stream()
	                    .filter(t -> t.getType() == Transaction.Type.PAYMENT)
	                    .filter(t -> !t.getDate().isBefore(cycle.getCycleStart())
	                              && !t.getDate().isAfter(cycle.getCycleEnd()))
	                    .map(Transaction::getAmount)
	                    .reduce(BigDecimal.ZERO, BigDecimal::add);
	            csvTotal = csvTotal.add(cyclePayment);
	            adjusted.add(new StatementCycle(
	                    cycle.getCycleStart(), cycle.getCycleEnd(),
	                    cycle.getDailyBalances(),
	                    cycle.getStatementBalance(),
	                    cycle.getTotalInterest(),
	                    cycle.getMinimumPaymentDue(),
	                    cyclePayment));
	        }
	        paid = adjusted;
	        totalPayments = csvTotal;
	    }
       
        return new SimulationResult(
                paymentStrategy.getDisplayName(),
                buildAdjustedDailyBalances(dailyBalances, paid),
                paid,
                totalInterest,
                totalPayments,
                monthsToPayoff,
                totalPurchases);
    }

    /**
     * Builds a daily balance list that reflects post-payment balances so each
     * strategy's chart line diverges correctly.
     *
     * <p>The raw {@code dailyBalances} timeline has no payments baked in —
     * it is the same for every strategy. We use the effective statement balance
     * from each paid cycle to scale the closing balance of each day within that
     * cycle, producing a strategy-specific daily balance curve.
     *
     * @param rawDailyBalances the unmodified interest-only timeline
     * @param paidCycles       statement cycles with post-payment effective balances
     * @return adjusted daily balances reflecting this strategy's payments
     */
    private List<DailyBalance> buildAdjustedDailyBalances(
            List<DailyBalance> rawDailyBalances,
            List<StatementCycle> paidCycles) {

        if (paidCycles.isEmpty()) return rawDailyBalances;

        List<DailyBalance> adjusted = new ArrayList<>(rawDailyBalances.size());
        int dayIndex = 0;

        for (StatementCycle cycle : paidCycles) {
            // The effective balance at cycle end (after payment deduction)
            BigDecimal cycleEndBalance = cycle.getStatementBalance();
            int cycleDayCount = cycle.getDailyBalances().size();

            // Scale each day in this cycle proportionally to the effective end balance
            BigDecimal rawCycleEnd = cycle.getDailyBalances().isEmpty()
                    ? BigDecimal.ONE
                    : cycle.getDailyBalances().get(cycle.getDailyBalances().size() - 1)
                            .getClosingBalance();

            for (int d = 0; d < cycleDayCount && dayIndex < rawDailyBalances.size(); d++, dayIndex++) {
                DailyBalance raw = rawDailyBalances.get(dayIndex);
                BigDecimal adjustedClosing;
                if (rawCycleEnd.compareTo(BigDecimal.ZERO) <= 0) {
                    adjustedClosing = BigDecimal.ZERO;
                } else {
                    // Scale: adjustedClosing = raw.closing * (effectiveCycleEnd / rawCycleEnd)
                    adjustedClosing = raw.getClosingBalance()
                            .multiply(cycleEndBalance)
                            .divide(rawCycleEnd, 2, java.math.RoundingMode.HALF_UP)
                            .max(BigDecimal.ZERO);
                }
                adjusted.add(new edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance(
                        raw.getDate(),
                        raw.getOpeningBalance(),
                        adjustedClosing,
                        raw.getInterestAccrued(),
                        raw.getPaymentApplied()));
            }
        }

        // If simulation ended before the full date range (paid off early), pad with zeros
        while (dayIndex < rawDailyBalances.size()) {
            DailyBalance raw = rawDailyBalances.get(dayIndex++);
            adjusted.add(new edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance(
                    raw.getDate(), BigDecimal.ZERO, BigDecimal.ZERO,
                    BigDecimal.ZERO, BigDecimal.ZERO));
        }

        return adjusted;
    }
}