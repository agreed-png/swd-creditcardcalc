package edu.wm.cs.cs301.s2026.creditcardcalc.model.statement;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Constructs billing cycles by grouping a timeline of {@link DailyBalance} objects
 * into discrete {@link StatementCycle} periods.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Groups daily balances into statement-cycle-length windows.</li>
 *   <li>Calculates per-cycle summary figures (total interest, minimum payment).</li>
 * </ul>
 *
 * <p>Design Pattern: Domain Service
 */
public class StatementCycleManager {

    private final AccountConfiguration config;

    /**
     * Constructs a StatementCycleManager for the given account configuration.
     *
     * @param config account parameters controlling cycle length and minimum-payment rules
     */
    public StatementCycleManager(AccountConfiguration config) {
        this.config = Objects.requireNonNull(config, "config must not be null");
    }

    /**
     * Partitions a flat list of daily balances into a sequence of
     * {@link StatementCycle} objects, one per billing period.
     *
     * @param dailyBalances chronological list of all daily balance records
     * @return list of statement cycles in chronological order
     */
    public List<StatementCycle> buildCycles(List<DailyBalance> dailyBalances) {
        Objects.requireNonNull(dailyBalances, "dailyBalances must not be null");
        List<StatementCycle> cycles = new ArrayList<>();
        if (dailyBalances.isEmpty()) return cycles;

        int dueDayOfMonth = config.getDueDayOfMonth();
        LocalDate firstDate = dailyBalances.get(0).getDate();

        LocalDate cycleEnd = firstDueDateOnOrAfter(firstDate, dueDayOfMonth);

        int dayIndex = 0;
        while (dayIndex < dailyBalances.size()) {
            List<DailyBalance> window = new ArrayList<>();

            while (dayIndex < dailyBalances.size()
                    && !dailyBalances.get(dayIndex).getDate().isAfter(cycleEnd)) {
                window.add(dailyBalances.get(dayIndex));
                dayIndex++;
            }

            if (!window.isEmpty()) {
                LocalDate cycleStart  = window.get(0).getDate();
                LocalDate actualEnd   = window.get(window.size() - 1).getDate();

                BigDecimal totalInterest = window.stream()
                        .map(DailyBalance::getInterestAccrued)
                        .reduce(BigDecimal.ZERO, BigDecimal::add);

                BigDecimal statementBalance = window.get(window.size() - 1).getClosingBalance();
                BigDecimal minPayment       = calculateMinimumPayment(statementBalance, totalInterest);

                cycles.add(new StatementCycle(
                        cycleStart, actualEnd, window,
                        statementBalance, totalInterest, minPayment));
            }

            cycleEnd = cycleEnd.plusMonths(1);
            int maxDay = cycleEnd.lengthOfMonth();
            if (dueDayOfMonth > maxDay) {
                cycleEnd = cycleEnd.withDayOfMonth(maxDay);
            }
        }

        return cycles;
    }

    private LocalDate firstDueDateOnOrAfter(LocalDate date, int dueDayOfMonth) {
        int effectiveDay = Math.min(dueDayOfMonth, date.lengthOfMonth());
        LocalDate candidate = date.withDayOfMonth(effectiveDay);
        if (candidate.isBefore(date)) {
            candidate = candidate.plusMonths(1);
            candidate = candidate.withDayOfMonth(
                    Math.min(dueDayOfMonth, candidate.lengthOfMonth()));
        }
        return candidate;
    }

    /**
     * Computes the minimum payment for a given statement balance.
     *
     * <p>Formula: {@code max( floor, balance × 3.5%, balance × 1% + cycleInterest )}
     * rounded up to the next whole dollar, capped at the new balance.
     *
     * @param statementBalance the closing balance for the statement
     * @return the minimum payment amount
     */
    private BigDecimal calculateMinimumPayment(BigDecimal statementBalance,
            BigDecimal cycleInterest) {
    	if (statementBalance.compareTo(BigDecimal.ZERO) <= 0) 
    		return BigDecimal.ZERO;
    	BigDecimal floor     = config.getMinimumPaymentFloor();          // $30
    	// If balance is at or below the floor, the full balance is due
    	if (statementBalance.compareTo(floor) <= 0)
    		return statementBalance;
    	BigDecimal optionII  = statementBalance.multiply(config.getMinimumPaymentPercent());  // 3.5% × balance
    	BigDecimal optionIII = statementBalance.multiply(new BigDecimal("0.01")).add(cycleInterest);   // 1% × balance + interest
    	BigDecimal minimum = floor.max(optionII).max(optionIII);
    	
    	// Synchrony: round UP to next highest whole dollar
    	minimum = minimum.setScale(0, RoundingMode.CEILING);
    	
    	// Never more than the full balance
    	return minimum.min(statementBalance);
}
}