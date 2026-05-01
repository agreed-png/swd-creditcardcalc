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
        return calculate(account, startDate, endDate, BigDecimal.ZERO);
    }

    /**
     * Runs the calculation over {@code [startDate, endDate]} starting from
     * {@code startingBalance} instead of zero.
     *
     * <p>Used by the what-if simulator to begin each billing cycle from the
     * post-payment balance of the previous cycle, so interest compounds on the
     * correct remaining balance rather than the original principal.
     *
     * @param account         the account whose transactions drive the balance
     * @param startDate       first date of the simulation range (inclusive)
     * @param endDate         last date of the simulation range (inclusive)
     * @param startingBalance the carry-forward balance entering this range
     * @return ordered list of {@link DailyBalance} records, one per day
     */
    public final List<DailyBalance> calculate(Account account,
                                               LocalDate startDate,
                                               LocalDate endDate,
                                               BigDecimal startingBalance) {
        Map<LocalDate, List<Transaction>> byDate = indexTransactionsByDate(account);
        AccountConfiguration config = account.getConfiguration();

        TreeSet<LocalDate> eventDates = buildEventDates(byDate, startDate, endDate);

        List<DailyBalance> results = new ArrayList<>();
        BigDecimal runningBalance = (startingBalance != null)
                ? startingBalance : BigDecimal.ZERO;
        int gracePeriodDays = config.getGracePeriodDays();

        LocalDate suppressInterestUntil = initializeGracePeriod(byDate, startDate, config, runningBalance,
				gracePeriodDays);

        LocalDate[] dates = eventDates.toArray(new LocalDate[0]);

        for (int i = 0; i < dates.length; i++) {
            LocalDate eventDate = dates[i];

            LocalDate nextEvent = (i + 1 < dates.length) ? dates[i + 1] : endDate.plusDays(1);
            long gapDays = ChronoUnit.DAYS.between(eventDate, nextEvent);

            // Step 1: Apply transactions on this event date FIRST (before interest)
            List<Transaction> todaysTx = byDate.getOrDefault(eventDate, List.of());
            BigDecimal balanceAfterTx = applyTransactions(runningBalance, todaysTx);

            if (balanceAfterTx.compareTo(BigDecimal.ZERO) == 0 && gracePeriodDays > 0) {
                int due = config.getDueDayOfMonth();
                LocalDate cycleEnd = eventDate.withDayOfMonth(
                        Math.min(due, eventDate.lengthOfMonth()));
                if (!cycleEnd.isAfter(eventDate)) {
                    cycleEnd = cycleEnd.plusMonths(1);
                    cycleEnd = cycleEnd.withDayOfMonth(
                            Math.min(due, cycleEnd.lengthOfMonth()));
                }
                suppressInterestUntil = cycleEnd.plusDays(gracePeriodDays);
            }

            // Step 2: Compute interest — zero if still within the grace period
            boolean inGracePeriod = suppressInterestUntil != null
                    && !eventDate.isAfter(suppressInterestUntil);
            BigDecimal interestForGap = inGracePeriod
                    ? BigDecimal.ZERO
                    : computeCompoundInterest(balanceAfterTx, config, (int) gapDays);

            appendDailyBalancesForGap(eventDate, gapDays, runningBalance, balanceAfterTx, interestForGap, results);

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
    
    /**
     * Collects all transaction dates within [startDate, endDate] plus the
     * start and end boundaries into a sorted set of event dates.
     */
    private TreeSet<LocalDate> buildEventDates(Map<LocalDate, List<Transaction>> byDate, LocalDate startDate,
			LocalDate endDate) {
        TreeSet<LocalDate> eventDates = new TreeSet<>();
        eventDates.add(startDate);
        eventDates.add(endDate);
        for (LocalDate date : byDate.keySet()) {
            if (!date.isBefore(startDate) && !date.isAfter(endDate)) {
                eventDates.add(date);
            }
        }
		return eventDates;
	}
    
    /**
     * Returns the date until which interest should be suppressed at the start
     * of the simulation, or {@code null} if no initial grace period applies.
     *
     * <p>A grace period is activated only when the starting balance is genuinely
     * $0 AND there is no opening "Balance" transaction on the start date.
     * If a "Balance" transaction exists the account carries real debt from day
     * one and interest must accrue immediately.
     */
    private LocalDate initializeGracePeriod(Map<LocalDate, List<Transaction>> byDate, LocalDate startDate,
			AccountConfiguration config, BigDecimal runningBalance, int gracePeriodDays) {
        LocalDate suppressInterestUntil = null;
        
        boolean hasOpeningBalanceTx = byDate.getOrDefault(startDate, List.of())
                .stream()
                .anyMatch(t -> t.getCategory().equalsIgnoreCase("Balance"));

        if (runningBalance.compareTo(BigDecimal.ZERO) == 0
                && gracePeriodDays > 0
                && !hasOpeningBalanceTx) {
            int due = config.getDueDayOfMonth();
            LocalDate cycleEnd = startDate.withDayOfMonth(
                    Math.min(due, startDate.lengthOfMonth()));
            if (!cycleEnd.isAfter(startDate)) {
                LocalDate next = cycleEnd.plusMonths(1);
                cycleEnd = next.withDayOfMonth(Math.min(due, next.lengthOfMonth()));
            }
            suppressInterestUntil = cycleEnd.plusDays(gracePeriodDays);
        }
		return suppressInterestUntil;
	}	
    
    /**
     * Appends one {@link DailyBalance} record per calendar day in the gap
     * between two event dates, distributing the total gap interest evenly
     * across each day.
     */
    private void appendDailyBalancesForGap(LocalDate eventDate, long gapDays, BigDecimal runningBalance,
			BigDecimal balanceAfterTx, BigDecimal interestForGap, List<DailyBalance> results) {
		BigDecimal dailyInterest = gapDays > 0
		        ? interestForGap.divide(BigDecimal.valueOf(gapDays), 6, RoundingMode.HALF_UP)
		        : BigDecimal.ZERO;

		for (long d = 0; d < gapDays; d++) {
		    LocalDate day = eventDate.plusDays(d);
		    BigDecimal openingForDay = balanceAfterTx.add(
		            dailyInterest.multiply(BigDecimal.valueOf(d)));
		    BigDecimal closingForDay = openingForDay.add(dailyInterest);

		    results.add(recordDailyResult(day,
		            d == 0 ? runningBalance : openingForDay,
		            closingForDay,
		            dailyInterest,
		            BigDecimal.ZERO));
		}
	}
}