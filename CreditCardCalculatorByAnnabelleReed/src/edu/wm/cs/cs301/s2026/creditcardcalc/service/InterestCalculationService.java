package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.InterestCalculationStrategy;

import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

/**
 * Concrete interest calculation service that executes the
 * {@link AbstractInterestCalculator} template for a given date range.
 *
 * <p>This is the class controllers and {@link SimulationService} should
 * instantiate. The Template Method's algorithm skeleton is inherited from
 * {@link AbstractInterestCalculator} and is not changed here.
 *
 * <p>Extension point: override {@link #computeBalance} to add a grace period
 * (e.g., return zero during the first 25 days of a new cycle).
 *
 * <p>Design Pattern: Domain Service, Template Method (Concrete Implementor)
 */
public class InterestCalculationService extends AbstractInterestCalculator {

    /**
     * @param interestStrategy          the algorithm used to compute per-day interest
     * @param includeHistoricalPayments true for Historical View; false for What-if Simulator
     */
    public InterestCalculationService(InterestCalculationStrategy interestStrategy,
                                       boolean includeHistoricalPayments) {
        super(Objects.requireNonNull(interestStrategy,
                "interestStrategy must not be null"),
              includeHistoricalPayments);
    }

    /**
     * Convenience overload: computes daily balances from the earliest
     * transaction date to today.
     *
     * @param account the account to calculate against
     * @return ordered list of DailyBalance records
     */
    public List<DailyBalance> calculateToDate(Account account) {
        Objects.requireNonNull(account, "account must not be null");

        LocalDate earliest = account.getTransactions().stream()
                .map(t -> t.getDate())
                .min(LocalDate::compareTo)
                .orElse(LocalDate.now());

        return calculate(account, earliest, LocalDate.now());
    }
}