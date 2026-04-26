package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import edu.wm.cs.cs301.s2026.creditcardcalc.iterator.TransactionIterator;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.InterestCalculationStrategy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/**
 * Template defining the invariant workflow for computing daily balances
 * across a date range.
 *
 * <p>The algorithm skeleton is:
 * <ol>
 *   <li>Apply transactions for the current day ({@link #applyTransactions})</li>
 *   <li>Compute the new running balance ({@link #computeBalance})</li>
 *   <li>Apply interest to that balance ({@link #applyInterest})</li>
 *   <li>Record the completed daily result ({@link #recordDailyResult})</li>
 * </ol>
 *
 * <p>Concrete subclasses may override individual steps to alter behavior
 * (e.g., to apply a grace period before charging interest).
 *
 * <p>Design Pattern: Template Method
 */
public abstract class AbstractInterestCalculator {

    protected final InterestCalculationStrategy interestStrategy;

    /**
     * @param interestStrategy the algorithm used to compute per-day interest
     */
    protected AbstractInterestCalculator(InterestCalculationStrategy interestStrategy) {
        this.interestStrategy = interestStrategy;
    }

    /**
     * Runs the full calculation over {@code [startDate, endDate]}.
     *
     * @param account   the account whose transactions drive the balance
     * @param startDate first date of the simulation range (inclusive)
     * @param endDate   last date of the simulation range (inclusive)
     * @return ordered list of {@link DailyBalance} records, one per day
     */
    public final List<DailyBalance> calculate(Account account,
                                               LocalDate startDate,
                                               LocalDate endDate) {
        // Build a day-indexed lookup of transactions
        Map<LocalDate, List<Transaction>> byDate = indexTransactionsByDate(account);

        List<DailyBalance> results = new ArrayList<>();
        BigDecimal runningBalance  = BigDecimal.ZERO;

        for (LocalDate date = startDate; !date.isAfter(endDate); date = date.plusDays(1)) {
            BigDecimal opening = runningBalance;

            // Step 1 – apply transactions
            List<Transaction> todaysTransactions = byDate.getOrDefault(date, List.of());
            BigDecimal afterTransactions = applyTransactions(runningBalance, todaysTransactions);

            // Step 2 – compute balance
            BigDecimal balance = computeBalance(afterTransactions);

            // Step 3 – apply interest
            BigDecimal interest = applyInterest(balance, account.getConfiguration());
            BigDecimal closing  = balance.add(interest);

            // Step 4 – record result
            DailyBalance daily = recordDailyResult(date, opening, closing, interest, BigDecimal.ZERO);
            results.add(daily);

            runningBalance = closing;
        }
        return results;
    }

    // ─── Template steps (overridable) ───────────────────────────────────────

    /**
     * Step 1: Apply all transactions that occurred on the current day.
     *
     * @param currentBalance balance before today's transactions
     * @param transactions   transactions posted today (may be empty)
     * @return balance after applying today's purchases and payments
     */
    protected BigDecimal applyTransactions(BigDecimal currentBalance,
                                           List<Transaction> transactions) {
        BigDecimal result = currentBalance;
        for (Transaction t : transactions) {
            if (t.isDebit())  result = result.add(t.getAmount());
            if (t.isCredit()) result = result.subtract(t.getAmount());
        }
        return result.max(BigDecimal.ZERO); // balance cannot go negative
    }

    /**
     * Step 2: Compute or adjust the working balance before interest.
     * Default implementation is a pass-through; subclasses may apply grace periods.
     *
     * @param balance the post-transaction balance
     * @return the balance to use for interest calculation
     */
    protected BigDecimal computeBalance(BigDecimal balance) {
        return balance;
    }

    /**
     * Step 3: Apply the interest strategy to compute today's interest charge.
     *
     * @param balance       the balance on which interest accrues
     * @param configuration account configuration containing the APR
     * @return interest amount accrued today
     */
    protected BigDecimal applyInterest(BigDecimal balance,
                                       AccountConfiguration configuration) {
        return interestStrategy.calculateDailyInterest(balance, configuration);
    }

    /**
     * Step 4: Create and return the DailyBalance record for this day.
     * Subclasses may augment the record (e.g., attaching statement-cycle data).
     *
     * @param date            the calendar date
     * @param openingBalance  balance before any processing
     * @param closingBalance  balance after interest
     * @param interestAccrued interest charged today
     * @param paymentApplied  payment applied today
     * @return the completed DailyBalance record
     */
    protected DailyBalance recordDailyResult(LocalDate date,
                                              BigDecimal openingBalance,
                                              BigDecimal closingBalance,
                                              BigDecimal interestAccrued,
                                              BigDecimal paymentApplied) {
        return new DailyBalance(date, openingBalance, closingBalance,
                interestAccrued, paymentApplied);
    }

    // ─── Helper ─────────────────────────────────────────────────────────────

    private Map<LocalDate, List<Transaction>> indexTransactionsByDate(Account account) {
        Map<LocalDate, List<Transaction>> map = new HashMap<>();
        TransactionIterator it = account.transactionIterator();
        while (it.hasNext()) {
            Transaction t = it.next();
            map.computeIfAbsent(t.getDate(), d -> new ArrayList<>()).add(t);
        }
        return map;
    }
}