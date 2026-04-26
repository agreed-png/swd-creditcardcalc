package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment;
 
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycle;
 
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Makes no payment — demonstrates unchecked compounding growth.
 * Also serves as a safe default (Null Object) where a payment strategy
 * is required but none has been configured.
 *
 * <p>Design Patterns: Strategy (Concrete), Null Object
 */
public class NoPaymentStrategy implements PaymentStrategy {
 
    @Override
    public BigDecimal calculatePayment(StatementCycle cycle,
                                       AccountConfiguration configuration) {
        return BigDecimal.ZERO;
    }
 
    @Override
    public String getDisplayName() { return "No Payment"; }
}
 