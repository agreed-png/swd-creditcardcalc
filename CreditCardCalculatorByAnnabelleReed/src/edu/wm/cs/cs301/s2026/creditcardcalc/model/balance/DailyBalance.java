package edu.wm.cs.cs301.s2026.creditcardcalc.model.balance;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents the computed financial state for a single calendar day.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Records the opening and closing balance for the day.</li>
 *   <li>Tracks interest accrued on this day.</li>
 *   <li>Records any payment applied on this day.</li>
 * </ul>
 */
public class DailyBalance {

    private final LocalDate date;
    private final BigDecimal openingBalance;
    private final BigDecimal closingBalance;
    private final BigDecimal interestAccrued;
    private final BigDecimal paymentApplied;

    /**
     * Constructs a DailyBalance snapshot.
     *
     * @param date            the calendar date this record covers
     * @param openingBalance  balance at the start of the day
     * @param closingBalance  balance at the end of the day
     * @param interestAccrued interest charged on this day
     * @param paymentApplied  payment amount applied on this day (0 if none)
     */
    public DailyBalance(LocalDate date,
                        BigDecimal openingBalance,
                        BigDecimal closingBalance,
                        BigDecimal interestAccrued,
                        BigDecimal paymentApplied) {
        this.date            = Objects.requireNonNull(date);
        this.openingBalance  = openingBalance  != null ? openingBalance  : BigDecimal.ZERO;
        this.closingBalance  = closingBalance  != null ? closingBalance  : BigDecimal.ZERO;
        this.interestAccrued = interestAccrued != null ? interestAccrued : BigDecimal.ZERO;
        this.paymentApplied  = paymentApplied  != null ? paymentApplied  : BigDecimal.ZERO;
    }

    /** @return the date for this daily record */
    public LocalDate getDate()             { return date; }

    /** @return the opening balance before transactions or interest are applied */
    public BigDecimal getOpeningBalance()  { return openingBalance; }

    /** @return the closing balance after all adjustments */
    public BigDecimal getClosingBalance()  { return closingBalance; }

    /** @return interest accrued on this day */
    public BigDecimal getInterestAccrued() { return interestAccrued; }

    /** @return payment applied on this day; zero if no payment was made */
    public BigDecimal getPaymentApplied()  { return paymentApplied; }

    @Override
    public String toString() {
        return String.format(
                "DailyBalance{date=%s, open=%s, close=%s, interest=%s, payment=%s}",
                date, openingBalance, closingBalance, interestAccrued, paymentApplied);
    }
}