package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest;
 
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
 
import java.math.BigDecimal;
import java.math.RoundingMode;
 
/**
 * Computes interest using the standard daily compounding method:
 * {@code interest = balance × (APR / 365)}.
 *
 * <p>This is the most common method used by U.S. credit card issuers.
 *
 * <p>Design Pattern: Strategy (Concrete)
 */
public class DailyCompoundingInterestStrategy implements InterestCalculationStrategy {
 
    @Override
    public BigDecimal calculateDailyInterest(BigDecimal currentBalance,
                                              AccountConfiguration configuration) {
        if (currentBalance == null || currentBalance.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return currentBalance
                .multiply(configuration.getDailyPeriodicRate())
                .setScale(6, RoundingMode.HALF_UP);
    }
 
    @Override
    public String getDisplayName() { return "Daily Compounding"; }
}