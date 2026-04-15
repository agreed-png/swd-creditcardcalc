package edu.wm.cs.cs301.s2026.creditcardcalc.app;

import javax.swing.SwingUtilities;

import edu.wm.cs.cs301.s2026.creditcardcalc.controller.ApplicationController;
import edu.wm.cs.cs301.s2026.creditcardcalc.controller.MainController;
import edu.wm.cs.cs301.s2026.creditcardcalc.repository.AccountRepository;
import edu.wm.cs.cs301.s2026.creditcardcalc.repository.CSVAccountRepository;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.InterestCalculationService;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.SimulationService;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.ValidationService;
import edu.wm.cs.cs301.s2026.creditcardcalc.view.MainFrame;

/**
 * ApplicationBootstrap is the composition root of the application.
 *
 * Responsibilities:
 * - Initializes application components.
 * - Wires dependencies using constructor injection.
 * - Creates MVC components.
 * - Starts the Swing UI.
 *
 * Design Patterns:
 * - Composition Root
 * - Dependency Injection
 */

public class ApplicationBootstrap {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

            AccountRepository repository =
                    new CSVAccountRepository();

            ValidationService validationService =
                    new ValidationService();

            InterestCalculationService interestService =
                    new InterestCalculationService();

            SimulationService simulationService =
                    new SimulationService(interestService);

            ApplicationController appController =
                    new ApplicationController(
                            repository,
                            simulationService,
                            validationService
                    );

            MainController mainController =
                    new MainController(appController);

            MainFrame frame =
                    new MainFrame(mainController, appController);

            frame.setVisible(true);
        });
    }
}