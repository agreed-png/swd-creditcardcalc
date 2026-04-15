package edu.wm.cs.cs301.s2026.creditcardcalc.view;

import javax.swing.JButton;
import javax.swing.JPanel;

import edu.wm.cs.cs301.s2026.creditcardcalc.command.RunSimulationCommand;
import edu.wm.cs.cs301.s2026.creditcardcalc.controller.ApplicationController;
import edu.wm.cs.cs301.s2026.creditcardcalc.controller.MainController;

/**
 * Collects user configuration inputs.
 *
 * Design Patterns:
 * - MVC View
 */

public class ConfigurationPanel extends JPanel {

    public ConfigurationPanel(MainController mainController, ApplicationController appController) {

        JButton runButton =
                new JButton("Run Simulation");

        runButton.addActionListener(e ->
                mainController.execute(
                        new RunSimulationCommand(appController.getSimulationService())));

        add(runButton);
    }
}