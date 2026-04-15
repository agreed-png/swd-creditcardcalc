package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationResult;

/**
 * Executes historical and what-if simulations.
 *
 * Responsibilities:
 * - Runs strategy scenarios.
 * - Produces comparison results.
 *
 * Design Patterns:
 * - Facade
 */

public class SimulationService {

    private final InterestCalculationService interestService;

    public SimulationService(
            InterestCalculationService interestService) {
        this.interestService = interestService;
    }

    public List<DailyBalance> runSimulation() {

        List<DailyBalance> balances = new ArrayList<>();

        double balance = 1000;
        double rate = 0.02;
        double payment = 50;

        int day = 0;

        while(balance > 0 && day < 365) {

            balance += balance * rate / 30;
            balance -= payment;

            balances.add(
                new DailyBalance(LocalDate.of(2026, 1, day), BigDecimal.valueOf(balance), BigDecimal.valueOf(rate)));

            day++;
        }

        return balances;
    }
}