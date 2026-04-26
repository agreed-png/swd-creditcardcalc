package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment;
 
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycle;
 
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Pays the full statement balance each cycle — the optimal strategy
 * for eliminating interest charges entirely.
 *
 * <p>Design Pattern: Strategy (Concrete)
 */
public class FullPaymentStrategy implements PaymentStrategy {
 
    @Override
    public BigDecimal calculatePayment(StatementCycle cycle,
                                       AccountConfiguration configuration) {
        Objects.requireNonNull(cycle);
        return cycle.getStatementBalance().max(BigDecimal.ZERO);
    }
 
    @Override
    public String getDisplayName() { return "Pay Full Balance"; }
}