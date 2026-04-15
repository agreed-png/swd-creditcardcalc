package edu.wm.cs.cs301.s2026.creditcardcalc.iterator;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;

/**
 * Provides safe traversal of transactions.
 *
 * Design Patterns:
 * - Iterator
 */

public interface TransactionIterator {

    boolean hasNext();
    Transaction next();
}