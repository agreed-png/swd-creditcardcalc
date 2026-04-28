package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import edu.wm.cs.cs301.s2026.creditcardcalc.iterator.TransactionIterator;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.InterestCalculationStrategy;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.TreeSet;

/**
 * Template defining the invariant workflow for computing daily balances.
 *
 * <p>This implementation matches the assignment's spreadsheet model exactly:
 * interest is compounded for the NUMBER OF DAYS between transaction events,
 * not charged on every individual calendar day. This produces the same
 * results as the Challenge 1 spreadsheet in the assignment.
 *
 * <p>Algorithm for each gap between events:
 * <ol>
 *   <li>Compute interest accrued over the gap using compound interest formula</li>
 *   <li>Apply transactions that occur on the event date</li>
 *   <li>Record a DailyBalance for each calendar day in the gap</li>
 * </ol>
 *
 * <p>Design Pattern: Template Method
 */
public abstract class AbstractInterestCalculator {

    protected final InterestCalculationStrategy interestStrategy;

    /**
     * When true, CSV PAYMENT transactions are included in the daily balance timeline
     * (Historical View). When false they are skipped — the PaymentStrategy in Phase 3
     * is the sole source of payments (What-if Simulator).
     */
    protected final boolean includeHistoricalPayments;

    protected AbstractInterestCalculator(InterestCalculationStrategy interestStrategy,
                                          boolean includeHistoricalPayments) {
        this.interestStrategy          = interestStrategy;
        this.includeHistoricalPayments = includeHistoricalPayments;
    }

    /**
     * Runs the full calculation over {@code [startDate, endDate]}.
     *
     * <p>Interest is compounded gap-by-gap between transaction dates,
     * matching the Synchrony Bank daily compounding model from the assignment.
     *
     * @param account   the account whose transactions drive the balance
     * @param startDate first date of the simulation range (inclusive)
     * @param endDate   last date of the simulation range (inclusive)
     * @return ordered list of {@link DailyBalance} records, one per day
     */
    public final List<DailyBalance> calculate(Account account,
                                               LocalDate startDate,
                                               LocalDate endDate) {
        Map<LocalDate, List<Transaction>> byDate = indexTransactionsByDate(account);
        AccountConfiguration config = account.getConfiguration();

        // Collect all event dates (transaction dates) within the range,
        // plus the start and end dates as boundaries
        TreeSet<LocalDate> eventDates = new TreeSet<>();
        eventDates.add(startDate);
        eventDates.add(endDate);
        for (LocalDate date : byDate.keySet()) {
            if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
                eventDates.add(date);
            }
        }

        List<DailyBalance> results = new ArrayList<>();
        BigDecimal runningBalance = BigDecimal.ZERO;

        LocalDate[] dates = eventDates.toArray(new LocalDate[0]);

        for (int i = 0; i < dates.length; i++) {
            LocalDate eventDate = dates[i];

            // Calculate the gap from this event to the next event (or end of range)
            LocalDate nextEvent = (i + 1 < dates.length) ? dates[i + 1] : endDate.plusDays(1);
            long gapDays = ChronoUnit.DAYS.between(eventDate, nextEvent);

            // Step 1: Apply transactions on this event date FIRST (before interest)
            List<Transaction> todaysTx = byDate.getOrDefault(eventDate, List.of());
            BigDecimal balanceAfterTx = applyTransactions(runningBalance, todaysTx);

            // Step 2: Compute compound interest for the gap period on the post-transaction balance
            // Formula: interest = balance * ((1 + dailyRate)^days - 1)
            BigDecimal interestForGap = computeCompoundInterest(
                    balanceAfterTx, config, (int) gapDays);

            // Step 3: Fill in a DailyBalance record for every calendar day in the gap
            BigDecimal dailyInterest = gapDays > 0
                    ? interestForGap.divide(BigDecimal.valueOf(gapDays), 6, RoundingMode.HALF_UP)
                    : BigDecimal.ZERO;

            for (long d = 0; d < gapDays; d++) {
                LocalDate day = eventDate.plusDays(d);
                BigDecimal openingForDay = balanceAfterTx.add(
                        dailyInterest.multiply(BigDecimal.valueOf(d)));
                BigDecimal closingForDay = openingForDay.add(dailyInterest);

                // Only record transaction amounts on the actual event date (d == 0)
                BigDecimal txAmount = (d == 0)
                        ? todaysTx.stream()
                                   .map(t -> t.isDebit() ? t.getAmount() : t.getAmount().negate())
                                   .reduce(BigDecimal.ZERO, BigDecimal::add)
                        : BigDecimal.ZERO;

                results.add(recordDailyResult(day,
                        d == 0 ? runningBalance : openingForDay,
                        closingForDay,
                        dailyInterest,
                        BigDecimal.ZERO));
            }

            // Move running balance forward: post-transaction balance + all gap interest
            runningBalance = balanceAfterTx.add(interestForGap);
        }

        return results;
    }

    // ─── Template steps (overridable) ─────────────────────────────────────────

    /**
     * Applies transactions on the current event date to the running balance.
     *
     * <p>In Historical mode ({@code includeHistoricalPayments = true}), all
     * transaction types — including PAYMENT rows from the CSV — are applied,
     * faithfully replaying what actually happened.
     *
     * <p>In What-if mode ({@code includeHistoricalPayments = false}), PAYMENT
     * rows are skipped entirely. The chosen PaymentStrategy in Phase 3 of
     * {@link SimulationService} is the sole source of payments, so the simulation
     * can model "what if Carl had paid differently?"
     */
    protected BigDecimal applyTransactions(BigDecimal currentBalance,
                                           List<Transaction> transactions) {
        BigDecimal result = currentBalance;
        for (Transaction t : transactions) {
            if (!includeHistoricalPayments && t.getType() == Transaction.Type.PAYMENT) continue;
            if (t.isDebit())  result = result.add(t.getAmount());
            if (t.isCredit()) result = result.subtract(t.getAmount());
        }
        return result.max(BigDecimal.ZERO);
    }

    /**
     * Computes compound interest for a given number of days.
     * Formula: {@code balance * ((1 + dailyRate)^days - 1)}
     * This matches the Synchrony Bank agreement and the assignment spreadsheet.
     */
    protected BigDecimal computeCompoundInterest(BigDecimal balance,
                                                  AccountConfiguration config,
                                                  int days) {
        if (balance.compareTo(BigDecimal.ZERO) <= 0 || days <= 0) return BigDecimal.ZERO;

        double dailyRate   = config.getDailyPeriodicRate().doubleValue();
        double compounded  = Math.pow(1 + dailyRate, days) - 1;
        return balance.multiply(BigDecimal.valueOf(compounded))
                      .setScale(6, RoundingMode.HALF_UP);
    }

    /**
     * Records a single day's result. Subclasses may override to attach
     * additional metadata.
     */
    protected DailyBalance recordDailyResult(LocalDate date,
                                              BigDecimal openingBalance,
                                              BigDecimal closingBalance,
                                              BigDecimal interestAccrued,
                                              BigDecimal paymentApplied) {
        return new DailyBalance(date, openingBalance, closingBalance,
                interestAccrued, paymentApplied);
    }

    // ─── Helper ───────────────────────────────────────────────────────────────

    private Map<LocalDate, List<Transaction>> indexTransactionsByDate(Account account) {
        Map<LocalDate, List<Transaction>> map = new HashMap<>();
        TransactionIterator it = account.transactionIterator();
        while (it.hasNext()) {
            Transaction t = it.next();
            map.computeIfAbsent(t.getDate(), d -> new ArrayList<>()).add(t);
        }
        return map;
    }
}