package edu.wm.cs.cs301.s2026.creditcardcalc.model.balance;

import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Represents computed financial state for a single day.
 *
 * Responsibilities:
 * - Stores balance value.
 * - Tracks accrued interest.
 * - Records applied payments.
 */

public class DailyBalance {

    private final LocalDate date;
    private final BigDecimal balance;
    private final BigDecimal interest;

    public DailyBalance(LocalDate date,
                        BigDecimal balance,
                        BigDecimal interest) {
        this.date = date;
        this.balance = balance;
        this.interest = interest;
    }

    public LocalDate getDate() { return date; }
    public BigDecimal getBalance() { return balance; }
    public BigDecimal getInterest() { return interest; }
}