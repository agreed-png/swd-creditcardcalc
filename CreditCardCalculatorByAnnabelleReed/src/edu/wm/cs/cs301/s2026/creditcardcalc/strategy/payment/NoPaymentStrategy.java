package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment;

import java.math.BigDecimal;

public class NoPaymentStrategy implements PaymentStrategy {

    @Override
    public BigDecimal calculatePayment(BigDecimal balance) {
        return BigDecimal.ZERO;
    }
}