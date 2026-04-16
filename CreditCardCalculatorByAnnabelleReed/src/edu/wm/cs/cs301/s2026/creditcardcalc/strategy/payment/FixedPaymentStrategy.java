package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment;

import java.math.BigDecimal;
import java.time.LocalDate;

public class FixedPaymentStrategy implements PaymentStrategy {

    private final BigDecimal payment;

    public FixedPaymentStrategy(BigDecimal payment) {
        this.payment = payment;
    }

    @Override
    public BigDecimal calculatePayment(BigDecimal balance) {
        return payment;
    }
}