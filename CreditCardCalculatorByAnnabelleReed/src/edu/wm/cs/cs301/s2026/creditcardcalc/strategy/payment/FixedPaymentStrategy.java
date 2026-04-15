package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment;

import java.math.BigDecimal;

public class FixedPaymentStrategy implements PaymentStrategy {

    private final BigDecimal amount;

    public FixedPaymentStrategy() {
        this.amount = BigDecimal.valueOf(100);
    }

    @Override
    public BigDecimal calculatePayment(BigDecimal balance) {
        return amount.min(balance);
    }
}