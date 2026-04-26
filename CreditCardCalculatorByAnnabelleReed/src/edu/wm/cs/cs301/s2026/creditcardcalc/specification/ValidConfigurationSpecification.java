package edu.wm.cs.cs301.s2026.creditcardcalc.specification;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;

import java.math.BigDecimal;

/**
 * Validates that an {@link AccountConfiguration} is within legal ranges.
 *
 * <p>Rules enforced:
 * <ul>
 *   <li>APR must be between 0 (exclusive) and 1.00 (100%) inclusive.</li>
 *   <li>Billing cycle days must be between 1 and 365.</li>
 *   <li>Minimum payment percent must be between 0 (exclusive) and 1.0.</li>
 *   <li>Minimum payment floor must be non-negative.</li>
 *   <li>Credit limit must be positive.</li>
 * </ul>
 *
 * <p>Design Pattern: Specification (Concrete)
 */
public class ValidConfigurationSpecification implements Specification<AccountConfiguration> {

    private static final BigDecimal MAX_APR = new BigDecimal("1.00");

    @Override
    public boolean isSatisfiedBy(AccountConfiguration candidate) {
        if (candidate == null) return false;
        if (candidate.getAnnualPercentageRate() == null
                || candidate.getAnnualPercentageRate().compareTo(BigDecimal.ZERO) <= 0
                || candidate.getAnnualPercentageRate().compareTo(MAX_APR) > 0) return false;
        if (candidate.getBillingCycleDays() < 1
                || candidate.getBillingCycleDays() > 365) return false;
        if (candidate.getMinimumPaymentPercent() == null
                || candidate.getMinimumPaymentPercent().compareTo(BigDecimal.ZERO) <= 0
                || candidate.getMinimumPaymentPercent().compareTo(BigDecimal.ONE) > 0) return false;
        if (candidate.getMinimumPaymentFloor() == null
                || candidate.getMinimumPaymentFloor().compareTo(BigDecimal.ZERO) < 0) return false;
        if (candidate.getCreditLimit() == null
                || candidate.getCreditLimit().compareTo(BigDecimal.ZERO) <= 0) return false;
        return true;
    }

    @Override
    public String failureReason(AccountConfiguration candidate) {
        if (candidate == null) return "Configuration is null";

        StringBuilder sb = new StringBuilder();

        if (candidate.getAnnualPercentageRate() == null
                || candidate.getAnnualPercentageRate().compareTo(BigDecimal.ZERO) <= 0
                || candidate.getAnnualPercentageRate().compareTo(MAX_APR) > 0)
            sb.append("APR must be between 0 and 100%; ");

        if (candidate.getBillingCycleDays() < 1 || candidate.getBillingCycleDays() > 365)
            sb.append("billing cycle days must be 1–365; ");

        if (candidate.getMinimumPaymentPercent() == null
                || candidate.getMinimumPaymentPercent().compareTo(BigDecimal.ZERO) <= 0
                || candidate.getMinimumPaymentPercent().compareTo(BigDecimal.ONE) > 0)
            sb.append("minimum payment percent must be between 0 and 100%; ");

        if (candidate.getMinimumPaymentFloor() != null
                && candidate.getMinimumPaymentFloor().compareTo(BigDecimal.ZERO) < 0)
            sb.append("minimum payment floor must be non-negative; ");

        if (candidate.getCreditLimit() == null
                || candidate.getCreditLimit().compareTo(BigDecimal.ZERO) <= 0)
            sb.append("credit limit must be positive; ");

        return sb.toString().stripTrailing();
    }
}