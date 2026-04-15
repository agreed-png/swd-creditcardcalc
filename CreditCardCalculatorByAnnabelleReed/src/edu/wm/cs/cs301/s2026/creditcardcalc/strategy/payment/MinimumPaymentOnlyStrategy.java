package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment;

import java.math.BigDecimal;

public class MinimumPaymentOnlyStrategy implements PaymentStrategy {

    @Override
    public BigDecimal calculatePayment(BigDecimal balance) {
        return balance.multiply(BigDecimal.valueOf(0.02));
    }
}