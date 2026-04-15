package edu.wm.cs.cs301.s2026.creditcardcalc.controller;

import edu.wm.cs.cs301.s2026.creditcardcalc.repository.AccountRepository;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.*;

/**
 * ApplicationController coordinates high-level workflows.
 *
 * Responsibilities:
 * - Manages application lifecycle.
 * - Delegates commands to services.
 * - Coordinates controllers and domain services.
 *
 * Design Patterns:
 * - Facade
 */

public class ApplicationController {

    private final AccountRepository repository;
    private final SimulationService simulationService;
    private final ValidationService validationService;

    public ApplicationController(
            AccountRepository repository,
            SimulationService simulationService,
            ValidationService validationService) {

        this.repository = repository;
        this.simulationService = simulationService;
        this.validationService = validationService;
    }

    public AccountRepository getRepository() {
        return repository;
    }

    public SimulationService getSimulationService() {
        return simulationService;
    }

    public ValidationService getValidationService() {
        return validationService;
    }
}