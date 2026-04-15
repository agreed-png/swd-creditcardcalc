package edu.wm.cs.cs301.s2026.creditcardcalc.command;

import edu.wm.cs.cs301.s2026.creditcardcalc.controller.MainController;

public class LoadCSVCommand implements Command {

    private final MainController controller;

    public LoadCSVCommand(MainController controller) {
        this.controller = controller;
    }

    @Override
    public void execute() {
        controller.loadCSV();
    }
}