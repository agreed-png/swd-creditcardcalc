package edu.wm.cs.cs301.s2026.creditcardcalc.controller;

import java.util.List;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;

/**
 * Converts simulation results into chart datasets.
 *
 * Design Patterns:
 * - MVC Controller
 */

public class ChartController {

    public void updateChart(List<DailyBalance> balances) {
        System.out.println("Updating chart dataset");
    }
}