package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment;
 
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycle;
 
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Pays only the minimum payment required each cycle — typically the worst
 * long-term strategy, used to show the cost of minimum payments.
 *
 * <p>Design Pattern: Strategy (Concrete)
 */
public class MinimumPaymentOnlyStrategy implements PaymentStrategy {
 
    @Override
    public BigDecimal calculatePayment(StatementCycle cycle,
                                       AccountConfiguration configuration) {
        Objects.requireNonNull(cycle);
        Objects.requireNonNull(configuration);
 
        BigDecimal balance = cycle.getStatementBalance();
        if (balance.compareTo(BigDecimal.ZERO) <= 0) return BigDecimal.ZERO;
 
        BigDecimal floor   = configuration.getMinimumPaymentFloor();
        BigDecimal percent = balance
                .multiply(configuration.getMinimumPaymentPercent())
                .setScale(2, RoundingMode.HALF_UP);
 
        if (balance.compareTo(floor) <= 0) return balance;
 
        return percent.max(floor);
    }
 
    @Override
    public String getDisplayName() { return "Minimum Payment Only"; }
}