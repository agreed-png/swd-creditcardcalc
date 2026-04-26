package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment;
 
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycle;
 
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Objects;

/**
 * Pays a user-specified fixed dollar amount each cycle.
 *
 * <p>If the statement balance is less than the fixed amount, only the
 * remaining balance is paid (prevents overpayment into credit territory).
 *
 * <p>Design Pattern: Strategy (Concrete)
 */
public class FixedPaymentStrategy implements PaymentStrategy {
 
    private final BigDecimal fixedAmount;
 
    /**
     * @param fixedAmount the dollar amount to pay each cycle; must be positive
     */
    public FixedPaymentStrategy(BigDecimal fixedAmount) {
        if (fixedAmount == null || fixedAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("fixedAmount must be positive");
        }
        this.fixedAmount = fixedAmount;
    }
 
    @Override
    public BigDecimal calculatePayment(StatementCycle cycle,
                                       AccountConfiguration configuration) {
        Objects.requireNonNull(cycle);
        BigDecimal balance = cycle.getStatementBalance();
        // Don't overpay — if balance < fixed amount, pay only the balance
        return balance.min(fixedAmount).max(BigDecimal.ZERO);
    }
 
    @Override
    public String getDisplayName() {
        return String.format("Fixed Payment ($%.2f)", fixedAmount);
    }
}