package edu.wm.cs.cs301.s2026.creditcardcalc.iterator;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Objects;

/**
 * Iterates over a list of {@link Transaction} objects in chronological
 * (oldest-first) order.
 *
 * <p>The source list is defensively copied and sorted at construction time,
 * so external mutations do not affect traversal.
 *
 * <p>Design Pattern: Iterator Implementation
 */
public final class ChronologicalTransactionIterator implements TransactionIterator {

    private final List<Transaction> sorted;
    private int cursor;

    /**
     * Constructs an iterator over the provided transactions,
     * sorted from earliest to latest date.
     *
     * @param transactions the source list; must not be null
     */
    public ChronologicalTransactionIterator(List<Transaction> transactions) {
        Objects.requireNonNull(transactions, "transactions must not be null");
        this.sorted = new ArrayList<>(transactions);
        this.sorted.sort(Comparator.comparing(Transaction::getDate));
        this.cursor = 0;
    }

    @Override
    public boolean hasNext() {
        return cursor < sorted.size();
    }

    @Override
    public Transaction next() {
        if (!hasNext()) {
            throw new NoSuchElementException("No more transactions in iterator");
        }
        return sorted.get(cursor++);
    }
}