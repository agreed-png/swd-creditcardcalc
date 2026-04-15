package edu.wm.cs.cs301.s2026.creditcardcalc.model.balance;

import java.math.BigDecimal;
import java.time.LocalDate;

public class DailyBalance {

    private final LocalDate date;
    private BigDecimal balance;
    private BigDecimal interestAccrued;

    public DailyBalance(LocalDate date,
                        BigDecimal balance,
                        BigDecimal interest) {
        this.date = date;
        this.balance = balance;
        this.interestAccrued = interest;
    }

    public LocalDate getDate() { return date; }
    public BigDecimal getBalance() { return balance; }
    public BigDecimal getInterestAccrued() { return interestAccrued; }
}