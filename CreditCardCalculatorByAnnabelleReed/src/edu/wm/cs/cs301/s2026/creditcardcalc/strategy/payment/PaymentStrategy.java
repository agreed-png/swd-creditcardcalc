package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment;

import java.math.BigDecimal;

public interface PaymentStrategy {
    BigDecimal calculatePayment(BigDecimal balance);
}