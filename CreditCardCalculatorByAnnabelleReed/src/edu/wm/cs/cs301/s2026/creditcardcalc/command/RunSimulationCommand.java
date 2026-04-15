package edu.wm.cs.cs301.s2026.creditcardcalc.command;

import edu.wm.cs.cs301.s2026.creditcardcalc.service.SimulationService;

public class RunSimulationCommand implements Command {

    private final SimulationService service;

    public RunSimulationCommand(
            SimulationService service) {
        this.service = service;
    }

    @Override
    public void execute() {
        service.runSimulation();
    }
}