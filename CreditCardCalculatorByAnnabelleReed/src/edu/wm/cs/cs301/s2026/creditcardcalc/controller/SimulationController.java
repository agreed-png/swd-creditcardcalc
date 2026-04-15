package edu.wm.cs.cs301.s2026.creditcardcalc.controller;

import edu.wm.cs.cs301.s2026.creditcardcalc.service.SimulationService;

/**
 * Starts simulations and manages configuration submission.
 *
 * Design Patterns:
 * - MVC Controller
 */

public class SimulationController {

    private final SimulationService service;

    public SimulationController(SimulationService service) {
        this.service = service;
    }

    public void runSimulation() {
        service.runSimulation();
    }
}