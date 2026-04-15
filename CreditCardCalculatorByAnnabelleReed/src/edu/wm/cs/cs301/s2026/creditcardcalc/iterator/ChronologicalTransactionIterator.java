package edu.wm.cs.cs301.s2026.creditcardcalc.iterator;

import java.util.Iterator;
import java.util.List;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;

/**
 * Iterates transactions in chronological order.
 *
 * Design Patterns:
 * - Iterator Implementation
 */

public class ChronologicalTransactionIterator
        implements TransactionIterator {

    private final Iterator<Transaction> iterator;

    public ChronologicalTransactionIterator(List<Transaction> list) {
        list.sort((a,b)->a.getDate().compareTo(b.getDate()));
        iterator = list.iterator();
    }

    @Override
    public boolean hasNext() {
        return iterator.hasNext();
    }

    @Override
    public Transaction next() {
        return iterator.next();
    }
}