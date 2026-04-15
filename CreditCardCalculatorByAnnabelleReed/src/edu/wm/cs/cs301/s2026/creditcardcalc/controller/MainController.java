package edu.wm.cs.cs301.s2026.creditcardcalc.controller;

import edu.wm.cs.cs301.s2026.creditcardcalc.repository.CSVAccountRepository;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.SimulationService;

public class MainController {

    private final CSVAccountRepository repository;
    private final SimulationService simulationService;

    public MainController(
            CSVAccountRepository repository,
            SimulationService simulationService) {

        this.repository = repository;
        this.simulationService = simulationService;
    }

    public void loadCSV() {
        System.out.println("Loading CSV...");
    }
}