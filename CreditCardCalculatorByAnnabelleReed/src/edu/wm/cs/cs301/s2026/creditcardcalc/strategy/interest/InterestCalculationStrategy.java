package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest;
 
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
 
import java.math.BigDecimal;
import java.math.RoundingMode;
 
/**
 * Defines the algorithm for computing daily interest on a carried balance.
 *
 * <p>Design Pattern: Strategy
 */
public interface InterestCalculationStrategy {
 
    /**
     * Computes the interest accrued on a given daily balance.
     *
     * @param currentBalance the outstanding balance for the day
     * @param configuration  account parameters, including the APR
     * @return the interest amount to add to the balance; must not be negative
     */
    BigDecimal calculateDailyInterest(BigDecimal currentBalance,
                                      AccountConfiguration configuration);
 
    /** @return display name for this interest strategy */
    String getDisplayName();
}