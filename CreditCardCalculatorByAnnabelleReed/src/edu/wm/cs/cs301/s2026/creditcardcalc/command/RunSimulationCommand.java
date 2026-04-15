package edu.wm.cs.cs301.s2026.creditcardcalc.command;

import edu.wm.cs.cs301.s2026.creditcardcalc.controller.SimulationController;

public class RunSimulationCommand implements Command {

    private final SimulationController controller;

    public RunSimulationCommand(
            SimulationController controller) {
        this.controller = controller;
    }

    @Override
    public void execute() {
        controller.runSimulation();
    }
}