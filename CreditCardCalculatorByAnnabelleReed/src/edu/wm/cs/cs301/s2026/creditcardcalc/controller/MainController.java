package edu.wm.cs.cs301.s2026.creditcardcalc.controller;

import edu.wm.cs.cs301.s2026.creditcardcalc.command.Command;

/**
 * Handles main UI actions and command execution.
 *
 * Design Patterns:
 * - MVC Controller
 */

public class MainController {

    private final ApplicationController appController;

    public MainController(ApplicationController appController) {
        this.appController = appController;
    }

    public void execute(Command command) {
        command.execute();
    }
}