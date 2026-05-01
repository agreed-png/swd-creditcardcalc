package edu.wm.cs.cs301.s2026.creditcardcalc.model.account;

import java.math.BigDecimal;
import java.util.Objects;

/**
 * Holds user-defined account parameters required for interest and
 * minimum-payment calculations.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Stores the Annual Percentage Rate (APR) and billing cycle length.</li>
 *   <li>Provides the daily periodic rate derived from APR.</li>
 *   <li>Defines minimum payment calculation rules (percentage-based floor).</li>
 * </ul>
 */
public class AccountConfiguration {

    /** Number of days used for daily-rate conversion (365 or 360 depending on card agreement). */
    public static final int DAYS_IN_YEAR = 365;

    private final BigDecimal annualPercentageRate;
    private final int billingCycleDays;
    private final BigDecimal minimumPaymentPercent;
    private final BigDecimal minimumPaymentFloor;
    private final BigDecimal creditLimit;
    private final int gracePeriodDays;
    private final int dueDayOfMonth;

    /**
     * Constructs an account configuration.
     *
     * @param annualPercentageRate   APR as a decimal (e.g., 0.2499 for 24.99%); must be positive
     * @param billingCycleDays       number of days per billing cycle (typically 30)
     * @param minimumPaymentPercent  minimum payment as a fraction of the statement balance
     *                               (e.g., 0.02 for 2%)
     * @param minimumPaymentFloor    the minimum dollar amount ever billed (e.g., $25)
     * @param creditLimit            the credit limit for the account
     * @param gracePeriodDays        number of interest-free days after the billing cycle closes
     * @param dueDayOfMonth          day of month the payment is due (e.g., 20)
     */
    public AccountConfiguration(BigDecimal annualPercentageRate,
                                 int billingCycleDays,
                                 BigDecimal minimumPaymentPercent,
                                 BigDecimal minimumPaymentFloor,
                                 BigDecimal creditLimit,
                                 int gracePeriodDays,
                                 int dueDayOfMonth) {
        if (annualPercentageRate == null || annualPercentageRate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("APR must be positive");
        }
        this.annualPercentageRate  = annualPercentageRate;
        this.billingCycleDays      = billingCycleDays > 0 ? billingCycleDays : 30;
        this.minimumPaymentPercent = minimumPaymentPercent != null
                ? minimumPaymentPercent : new BigDecimal("0.035");
        this.minimumPaymentFloor   = minimumPaymentFloor != null
                ? minimumPaymentFloor : new BigDecimal("30.00");
        this.creditLimit           = creditLimit != null ? creditLimit : new BigDecimal("5000.00");
        this.gracePeriodDays       = gracePeriodDays >= 0 ? gracePeriodDays : 0;
        this.dueDayOfMonth         = (dueDayOfMonth >= 1 && dueDayOfMonth <= 31)
                ? dueDayOfMonth : 31;
    }

    /**
     * Returns the daily periodic rate (APR / 365).
     *
     * @return daily rate as a decimal
     */
    public BigDecimal getDailyPeriodicRate() {
        return annualPercentageRate.divide(
                BigDecimal.valueOf(DAYS_IN_YEAR), 10, java.math.RoundingMode.HALF_UP);
    }

    /** @return the APR as a decimal fraction */
    public BigDecimal getAnnualPercentageRate()  { return annualPercentageRate; }

    /** @return the number of days in each billing cycle */
    public int getBillingCycleDays()             { return billingCycleDays; }

    /** @return minimum payment percentage (e.g., 0.035 = 3.5%) */
    public BigDecimal getMinimumPaymentPercent() { return minimumPaymentPercent; }

    /** @return the floor dollar amount for minimum payments */
    public BigDecimal getMinimumPaymentFloor()   { return minimumPaymentFloor; }

    /** @return the credit limit */
    public BigDecimal getCreditLimit()           { return creditLimit; }

    /** @return number of interest-free grace period days after the cycle closes */
    public int getGracePeriodDays()              { return gracePeriodDays; }

    /** @return the day of month on which payment is due (1–28) */
    public int getDueDayOfMonth()                { return dueDayOfMonth; }
}