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
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.time.LocalDate;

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

        // ── Historical mode: unchanged behaviour ─────────────────────────────
        // Compute the full timeline once, slice into cycles, then replace
        // strategy-computed payments with the real CSV payment rows.
        if (configuration.isHistoricalMode()) {
            List<DailyBalance> dailyBalances = calculator.calculate(
                    account,
                    configuration.getStartDate(),
                    configuration.getEndDate());

            List<StatementCycle> cycles = cycleManager.buildCycles(dailyBalances);
            List<StatementCycle> paid   = new ArrayList<>();
            BigDecimal csvTotal         = BigDecimal.ZERO;
            BigDecimal totalInterest    = BigDecimal.ZERO;

            for (StatementCycle cycle : cycles) {
                totalInterest = totalInterest.add(cycle.getTotalInterest());

                BigDecimal cyclePayment = account.getTransactions().stream()
                        .filter(t -> t.getType() == Transaction.Type.PAYMENT)
                        .filter(t -> !t.getDate().isBefore(cycle.getCycleStart())
                                  && !t.getDate().isAfter(cycle.getCycleEnd()))
                        .map(Transaction::getAmount)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                csvTotal = csvTotal.add(cyclePayment);
                paid.add(new StatementCycle(
                        cycle.getCycleStart(), cycle.getCycleEnd(),
                        cycle.getDailyBalances(),
                        cycle.getStatementBalance().add(cyclePayment),
                        cycle.getTotalInterest(),
                        cycle.getMinimumPaymentDue(),
                        cyclePayment));
            }

            return new SimulationResult(
                    paymentStrategy.getDisplayName(),
                    dailyBalances,
                    paid,
                    totalInterest,
                    csvTotal,
                    paid.size(),
                    totalPurchases);
        }

        // ── What-if mode: iterative cycle-by-cycle simulation ────────────────
        //
        // The root cause of the bug: previously the calculator was run once
        // over the entire 50-year horizon and payments were subtracted from
        // the resulting astronomical numbers.  The correct approach is to
        // simulate one billing cycle at a time, always starting from the
        // post-payment balance of the previous cycle.
        //
        // Algorithm for each cycle:
        //   1. Determine the cycle's date window.
        //   2. Call calculate() with the carry-forward balance as startingBalance,
        //      so interest compounds on what is actually owed.
        //   3. Ask the PaymentStrategy how much to pay on that cycle's balance.
        //   4. Carry (cycleEndBalance - payment) into the next cycle.
        //   5. Stop when the balance reaches $0 or MAX_CYCLES is hit.

        BigDecimal totalInterest  = BigDecimal.ZERO;
        BigDecimal totalPayments  = BigDecimal.ZERO;
        int        monthsToPayoff = 0;
        List<StatementCycle>  paid          = new ArrayList<>();
        List<DailyBalance>    allDailyBalances = new ArrayList<>();

        // Determine cycle boundaries up-front (same logic as StatementCycleManager)
        // by doing a dummy single-day calculation to get the first due date.
        LocalDate simStart = configuration.getStartDate();
        LocalDate simEnd   = configuration.getEndDate();

        // Build the list of cycle end-dates that span [simStart, simEnd]
        List<LocalDate> cycleEnds = buildCycleEndDates(
                simStart, simEnd, account.getConfiguration().getDueDayOfMonth());

        BigDecimal carryBalance = BigDecimal.ZERO; // post-payment balance entering each cycle
        LocalDate  cycleStart   = simStart;

        for (int i = 0; i < cycleEnds.size() && i < MAX_CYCLES; i++) {
            LocalDate cycleEnd = cycleEnds.get(i);

            // Skip cycles that lie entirely after the simulation end date
            if (cycleStart.isAfter(simEnd)) break;
            LocalDate effectiveCycleEnd = cycleEnd.isAfter(simEnd) ? simEnd : cycleEnd;

            // Step 1: compute daily balances for this cycle starting from carryBalance
            List<DailyBalance> cycleDailyBalances = calculator.calculate(
                    account, cycleStart, effectiveCycleEnd, carryBalance);

            allDailyBalances.addAll(cycleDailyBalances);

            // Step 2: summarise the cycle
            BigDecimal cycleInterest = cycleDailyBalances.stream()
                    .map(DailyBalance::getInterestAccrued)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);

            BigDecimal statementBalance = cycleDailyBalances.isEmpty()
                    ? carryBalance
                    : cycleDailyBalances.get(cycleDailyBalances.size() - 1).getClosingBalance();

            BigDecimal minPayment = calculateMinimumPayment(statementBalance, cycleInterest, account.getConfiguration());

            StatementCycle cycle = new StatementCycle(
                    cycleStart, effectiveCycleEnd,
                    cycleDailyBalances,
                    statementBalance,
                    cycleInterest,
                    minPayment);

            totalInterest = totalInterest.add(cycleInterest);

            // Step 3: ask the strategy how much to pay
            BigDecimal payment = paymentStrategy.calculatePayment(cycle, account.getConfiguration());
            payment = payment.min(statementBalance); // can't pay more than owed

            totalPayments  = totalPayments.add(payment);
            monthsToPayoff = i + 1;

            paid.add(new StatementCycle(
                    cycleStart, effectiveCycleEnd,
                    cycleDailyBalances,
                    statementBalance,
                    cycleInterest,
                    minPayment,
                    payment));

            // Step 4: carry forward the remaining balance
            carryBalance = statementBalance.subtract(payment).max(BigDecimal.ZERO);

            if (carryBalance.compareTo(BigDecimal.ZERO) == 0) {
                boolean hasFuturePurchases = account.getTransactions().stream()
                        .filter(t -> t.getType() == Transaction.Type.PURCHASE)
                        .anyMatch(t -> t.getDate().isAfter(effectiveCycleEnd));
                if (!hasFuturePurchases) {
                    if (cycleEnd.isBefore(simEnd)) {
                        padZeroBalances(allDailyBalances, effectiveCycleEnd.plusDays(1), simEnd);
                    }
                    break;
                }
                // Future purchases exist — continue; next cycle starts from $0
            }

            cycleStart = effectiveCycleEnd.plusDays(1);
        }

        return new SimulationResult(
                paymentStrategy.getDisplayName(),
                allDailyBalances,
                paid,
                totalInterest,
                totalPayments,
                monthsToPayoff,
                totalPurchases);
    }

    /**
     * Builds an ordered list of cycle-end dates that covers [simStart, simEnd],
     * advancing month-by-month from the first due date on or after simStart.
     */
    private List<LocalDate> buildCycleEndDates(LocalDate simStart,
                                                LocalDate simEnd,
                                                int dueDayOfMonth) {
        List<LocalDate> ends = new ArrayList<>();
        int effectiveDay = Math.min(dueDayOfMonth, simStart.lengthOfMonth());
        LocalDate cursor  = simStart.withDayOfMonth(effectiveDay);
        if (cursor.isBefore(simStart)) {
        	LocalDate next = cursor.plusMonths(1);
        	cursor = next.withDayOfMonth(Math.min(dueDayOfMonth, next.lengthOfMonth()));
        }
        while (!cursor.isAfter(simEnd)) {
            ends.add(cursor);
            LocalDate next = cursor.plusMonths(1);
            cursor = next.withDayOfMonth(Math.min(dueDayOfMonth, next.lengthOfMonth()));
        }
        // Always include simEnd as the last boundary
        if (ends.isEmpty() || !ends.get(ends.size() - 1).isEqual(simEnd)) {
            ends.add(simEnd);
        }
        return ends;
    }

    /**
     * Computes the minimum payment for a statement balance using the account rules.
     * Mirrors the logic in StatementCycleManager so the iterative simulator
     * produces consistent minimum-payment figures without needing to call that class.
     */
    private BigDecimal calculateMinimumPayment(BigDecimal statementBalance, 
    										   BigDecimal cycleInterest,
                                               edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration config) {
        if (statementBalance.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
        BigDecimal floor   = config.getMinimumPaymentFloor();
        BigDecimal optionII = statementBalance.multiply(config.getMinimumPaymentPercent());   
        BigDecimal optionIII = statementBalance.multiply(new BigDecimal("0.01")).add(cycleInterest);                  
        if (statementBalance.compareTo(floor) <= 0) return statementBalance;
        BigDecimal minimum = floor.max(optionII).max(optionIII);
        // Round UP to next whole dollar
        minimum = minimum.setScale(0, RoundingMode.CEILING);
        // Cap at full balance, never exceed what's owed
        return minimum.min(statementBalance);
    }

    /**
     * Appends zero-balance DailyBalance records for every calendar day in
     * [from, to] (inclusive).  Used to pad the daily-balance list when the
     * debt is paid off before the simulation end date.
     */
    private void padZeroBalances(List<DailyBalance> target, LocalDate from, LocalDate to) {
        LocalDate d = from;
        while (!d.isAfter(to)) {
            target.add(new DailyBalance(d, BigDecimal.ZERO, BigDecimal.ZERO,
                    BigDecimal.ZERO, BigDecimal.ZERO));
            d = d.plusDays(1);
        }
    }

}