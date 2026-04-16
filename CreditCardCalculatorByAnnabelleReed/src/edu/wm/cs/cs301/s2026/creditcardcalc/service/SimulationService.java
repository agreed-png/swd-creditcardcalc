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

    public SimulationService(InterestCalculationService interestService) {
        this.interestService = interestService;
    }

    public List<DailyBalance> runSimulation() {

        return interestService.calculate();
    }
}