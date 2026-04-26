package edu.wm.cs.cs301.s2026.creditcardcalc.specification;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;

import java.math.BigDecimal;

/**
 * Validates that a {@link Transaction} has all required fields in legal ranges.
 *
 * <p>Rules enforced:
 * <ul>
 *   <li>Date must not be null.</li>
 *   <li>Amount must be greater than zero.</li>
 *   <li>Type must not be null.</li>
 *   <li>Category must not be null or blank.</li>
 * </ul>
 *
 * <p>Design Pattern: Specification (Concrete)
 */
public class ValidTransactionSpecification implements Specification<Transaction> {

    @Override
    public boolean isSatisfiedBy(Transaction candidate) {
        if (candidate == null)                            return false;
        if (candidate.getDate() == null)                  return false;
        if (candidate.getType() == null)                  return false;
        if (candidate.getCategory() == null
                || candidate.getCategory().isBlank())     return false;
        if (candidate.getAmount() == null
                || candidate.getAmount().compareTo(BigDecimal.ZERO) <= 0) return false;
        return true;
    }

    @Override
    public String failureReason(Transaction candidate) {
        if (candidate == null) return "Transaction is null";

        StringBuilder sb = new StringBuilder();
        if (candidate.getDate() == null)
            sb.append("date is null; ");
        if (candidate.getType() == null)
            sb.append("type is null; ");
        if (candidate.getCategory() == null || candidate.getCategory().isBlank())
            sb.append("category is blank; ");
        if (candidate.getAmount() == null
                || candidate.getAmount().compareTo(BigDecimal.ZERO) <= 0)
            sb.append("amount must be positive; ");

        return sb.toString().stripTrailing();
    }
}