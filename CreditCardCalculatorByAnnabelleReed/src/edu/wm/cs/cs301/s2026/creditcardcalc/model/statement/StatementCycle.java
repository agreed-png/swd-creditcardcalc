package edu.wm.cs.cs301.s2026.creditcardcalc.model.statement;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Represents one billing cycle bounded by a start and end date.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Defines statement open and close dates.</li>
 *   <li>Stores the statement balance and total interest charged this cycle.</li>
 *   <li>Calculates the minimum payment due.</li>
 * </ul>
 */
public class StatementCycle {

    private final LocalDate cycleStart;
    private final LocalDate cycleEnd;
    private final List<DailyBalance> dailyBalances;
    private final BigDecimal statementBalance;
    private final BigDecimal totalInterest;
    private final BigDecimal minimumPaymentDue;
    private final BigDecimal paymentApplied;
    
    /**
     * Constructs a fully-computed StatementCycle with a known payment amount.
     *
     * @param cycleStart        first day of the billing period
     * @param cycleEnd          last day of the billing period
     * @param dailyBalances     the daily balance snapshots within this cycle
     * @param statementBalance  closing balance on the last day of the cycle
     * @param totalInterest     total interest charged across this cycle
     * @param minimumPaymentDue calculated minimum payment due
     * @param paymentApplied    payment amount applied at the end of this cycle
     */
    public StatementCycle(LocalDate cycleStart,
                          LocalDate cycleEnd,
                          List<DailyBalance> dailyBalances,
                          BigDecimal statementBalance,
                          BigDecimal totalInterest,
                          BigDecimal minimumPaymentDue,
                          BigDecimal paymentApplied) {
        this.cycleStart        = Objects.requireNonNull(cycleStart);
        this.cycleEnd          = Objects.requireNonNull(cycleEnd);
        this.dailyBalances     = dailyBalances != null
                ? Collections.unmodifiableList(new ArrayList<>(dailyBalances))
                : Collections.emptyList();
        this.statementBalance  = statementBalance  != null ? statementBalance  : BigDecimal.ZERO;
        this.totalInterest     = totalInterest     != null ? totalInterest     : BigDecimal.ZERO;
        this.minimumPaymentDue = minimumPaymentDue != null ? minimumPaymentDue : BigDecimal.ZERO;
        this.paymentApplied    = paymentApplied    != null ? paymentApplied    : BigDecimal.ZERO;
    }

    /**
     * Convenience overload used by {@link edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycleManager}
     * when the payment is not yet known. {@code paymentApplied} defaults to zero.
     */
    public StatementCycle(LocalDate cycleStart,
                          LocalDate cycleEnd,
                          List<DailyBalance> dailyBalances,
                          BigDecimal statementBalance,
                          BigDecimal totalInterest,
                          BigDecimal minimumPaymentDue) {
        this(cycleStart, cycleEnd, dailyBalances,
             statementBalance, totalInterest, minimumPaymentDue, BigDecimal.ZERO);
    }

    /** @return first day of this billing cycle */
    public LocalDate getCycleStart()          { return cycleStart; }

    /** @return last day of this billing cycle */
    public LocalDate getCycleEnd()            { return cycleEnd; }

    /** @return unmodifiable list of daily balance records within this cycle */
    public List<DailyBalance> getDailyBalances() { return dailyBalances; }

    /** @return the closing balance on the statement date */
    public BigDecimal getStatementBalance()   { return statementBalance; }

    /** @return total interest charged across all days in this cycle */
    public BigDecimal getTotalInterest()      { return totalInterest; }

    /** @return minimum payment required by the due date */
    public BigDecimal getMinimumPaymentDue()  { return minimumPaymentDue; }

    /** @return payment amount applied at the end of this billing cycle */
    public BigDecimal getPaymentApplied()     { return paymentApplied; }
    
    /**
     * Computes the average daily balance for this cycle.
     *
     * @return average daily balance, or ZERO if no daily records exist
     */
    public BigDecimal getAverageDailyBalance() {
        if (dailyBalances.isEmpty()) return BigDecimal.ZERO;
        BigDecimal sum = dailyBalances.stream()
                .map(DailyBalance::getClosingBalance)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        return sum.divide(BigDecimal.valueOf(dailyBalances.size()), 2, RoundingMode.HALF_UP);
    }
}