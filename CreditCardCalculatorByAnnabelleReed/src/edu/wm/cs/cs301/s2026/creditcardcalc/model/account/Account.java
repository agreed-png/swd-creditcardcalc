package edu.wm.cs.cs301.s2026.creditcardcalc.model.account;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;

/**
 * Aggregate root representing a credit card account.
 *
 * Responsibilities:
 * - Stores transaction history.
 * - Provides controlled iteration over transactions.
 * - Initiates balance calculations.
 *
 * Design Patterns:
 * - Aggregate Root
 */

public class Account {

    private final List<Transaction> transactions =
            new ArrayList<>();

    public void addTransaction(Transaction t) {
        transactions.add(t);
    }

    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }
}