package edu.wm.cs.cs301.s2026.creditcardcalc.specification;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;

public class ValidTransactionSpecification
        implements Specification<Transaction> {

    @Override
    public boolean isSatisfiedBy(Transaction t) {
        return t != null && t.getAmount() != null;
    }
}