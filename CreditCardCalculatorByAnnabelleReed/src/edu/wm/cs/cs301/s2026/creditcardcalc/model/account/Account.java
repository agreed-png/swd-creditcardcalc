package edu.wm.cs.cs301.s2026.creditcardcalc.model.account;

import edu.wm.cs.cs301.s2026.creditcardcalc.iterator.ChronologicalTransactionIterator;
import edu.wm.cs.cs301.s2026.creditcardcalc.iterator.TransactionIterator;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Objects;

/**
 * Aggregate root representing a credit card account.
 *
 * <p>Responsibilities:
 * <ul>
 *   <li>Stores the full transaction history for the account.</li>
 *   <li>Provides controlled, read-only access to that history.</li>
 *   <li>Vends a {@link TransactionIterator} so callers traverse without
 *       direct list access.</li>
 * </ul>
 *
 * <p>Design Pattern: Aggregate Root
 */
public class Account {

    private final String accountId;
    private final String ownerName;
    private final List<Transaction> transactions;
    private AccountConfiguration configuration;

    /**
     * Creates an Account with an empty transaction history.
     *
     * @param accountId  unique identifier string; must not be null
     * @param ownerName  display name of the card holder
     * @param configuration initial account parameters; must not be null
     */
    public Account(String accountId,
                   String ownerName,
                   AccountConfiguration configuration) {
        this.accountId     = Objects.requireNonNull(accountId, "accountId must not be null");
        this.ownerName     = ownerName == null ? "Unknown" : ownerName;
        this.configuration = Objects.requireNonNull(configuration, "configuration must not be null");
        this.transactions  = new ArrayList<>();
    }

    /**
     * Adds a transaction to this account's history.
     *
     * @param transaction the transaction to add; must not be null
     */
    public void addTransaction(Transaction transaction) {
        Objects.requireNonNull(transaction, "transaction must not be null");
        transactions.add(transaction);
    }

    public void replaceInjectedBalance(java.time.LocalDate date, java.math.BigDecimal amount) {
        if (amount != null && amount.compareTo(java.math.BigDecimal.ZERO) > 0) {
            // User explicitly provided a balance — remove all Balance rows (CSV and previously
            // injected) so the user's value is the sole source of truth.
            transactions.removeIf(t -> t.getCategory().equalsIgnoreCase("Balance")
                                    || "Opening balance".equals(t.getDescription()));
            transactions.add(new Transaction(
                    date, "Balance", amount, Transaction.Type.PURCHASE, "Opening balance"));
        } else {
            // User entered $0 or left blank — remove ALL opening-balance transactions
            // (both CSV "Balance" rows and previously injected ones) so the account
            // truly starts from $0.
            transactions.removeIf(t -> t.getCategory().equalsIgnoreCase("Balance")
                                    || "Opening balance".equals(t.getDescription()));
        }
    }
    
    /**
     * Returns a {@link TransactionIterator} that traverses all transactions
     * in chronological order.
     *
     * @return a chronological iterator over this account's transactions
     */
    public TransactionIterator transactionIterator() {
        return new ChronologicalTransactionIterator(transactions);
    }

    /**
     * Returns an unmodifiable view of the raw transaction list.
     * Prefer {@link #transactionIterator()} for most use cases.
     *
     * @return unmodifiable transaction list
     */
    public List<Transaction> getTransactions() {
        return Collections.unmodifiableList(transactions);
    }

    /** @return the unique account identifier */
    public String getAccountId()          { return accountId; }

    /** @return the card holder's display name */
    public String getOwnerName()          { return ownerName; }

    /** @return the current account configuration */
    public AccountConfiguration getConfiguration() { return configuration; }

    /**
     * Replaces the account configuration (e.g., when the user changes APR).
     *
     * @param configuration new configuration; must not be null
     */
    public void setConfiguration(AccountConfiguration configuration) {
        this.configuration = Objects.requireNonNull(configuration,
                "configuration must not be null");
    }

    @Override
    public String toString() {
        return String.format("Account{id='%s', owner='%s', transactions=%d}",
                accountId, ownerName, transactions.size());
    }
}