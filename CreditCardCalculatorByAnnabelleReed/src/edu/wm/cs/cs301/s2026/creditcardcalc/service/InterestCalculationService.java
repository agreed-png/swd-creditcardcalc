package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import java.util.List;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;

/**
 * Executes interest calculations across time.
 *
 * Responsibilities:
 * - Computes daily balances.
 * - Applies payment and interest strategies.
 *
 * Design Patterns:
 * - Domain Service
 */

public class InterestCalculationService {

    public List<DailyBalance> runCalculator(
            AbstractInterestCalculator calculator) {

        return calculator.calculate();
    }
}