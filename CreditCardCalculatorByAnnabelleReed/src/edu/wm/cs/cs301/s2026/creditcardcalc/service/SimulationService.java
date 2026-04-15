package edu.wm.cs.cs301.s2026.creditcardcalc.service;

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

    public void runSimulation() {
        System.out.println("Simulation running...");
    }
}