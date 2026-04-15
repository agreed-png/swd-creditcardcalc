package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import java.util.ArrayList;
import java.util.List;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;

/**
 * Template defining interest calculation workflow.
 *
 * Steps:
 * 1. Apply transactions
 * 2. Compute balance
 * 3. Apply interest
 * 4. Record daily result
 *
 * Design Patterns:
 * - Template Method
 */

public abstract class AbstractInterestCalculator {

    public final List<DailyBalance> calculate() {

        List<DailyBalance> balances = new ArrayList<>();

        initialize();

        while(hasNextDay()) {

            applyTransactions();
            computeBalance();
            applyInterest();

            balances.add(recordDay());
        }

        return balances;
    }

    protected abstract void initialize();
    protected abstract boolean hasNextDay();
    protected abstract void applyTransactions();
    protected abstract void computeBalance();
    protected abstract void applyInterest();
    protected abstract DailyBalance recordDay();
}