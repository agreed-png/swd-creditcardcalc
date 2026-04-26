package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest;
 
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
 
import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Computes interest using the Average Daily Balance (ADB) method.
 *
 * <p>This implementation computes per-day interest identically to daily
 * compounding, but the label communicates to the simulation that the balance
 * used each day is already the ADB for the period (pre-computed by the caller).
 * This is used as an extension point for issuers who charge interest on
 * the cycle's average balance rather than the running balance.
 *
 * <p>Design Pattern: Strategy (Concrete, extension)
 */
public class AverageDailyBalanceStrategy implements InterestCalculationStrategy {
 
    @Override
    public BigDecimal calculateDailyInterest(BigDecimal averageDailyBalance,
                                              AccountConfiguration configuration) {
        if (averageDailyBalance == null || averageDailyBalance.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO;
        }
        return averageDailyBalance
                .multiply(configuration.getDailyPeriodicRate())
                .setScale(6, RoundingMode.HALF_UP);
    }
 
    @Override
    public String getDisplayName() { return "Average Daily Balance"; }
}
