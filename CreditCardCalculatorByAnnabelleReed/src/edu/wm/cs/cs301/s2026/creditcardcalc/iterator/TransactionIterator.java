package edu.wm.cs.cs301.s2026.creditcardcalc.iterator;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;

/**
 * Provides safe, type-safe traversal over a collection of {@link Transaction} objects.
 *
 * <p>Design Pattern: Iterator
 */
public interface TransactionIterator {

    /**
     * Returns {@code true} if there are more transactions to traverse.
     *
     * @return true if a subsequent call to {@link #next()} will succeed
     */
    boolean hasNext();

    /**
     * Returns the next {@link Transaction} in the sequence.
     *
     * @return the next transaction
     * @throws java.util.NoSuchElementException if no more transactions remain
     */
    Transaction next();
}