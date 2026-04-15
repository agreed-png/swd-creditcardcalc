package edu.wm.cs.cs301.s2026.creditcardcalc.app;

import javax.swing.SwingUtilities;

import edu.wm.cs.cs301.s2026.creditcardcalc.controller.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationResultPublisher;
import edu.wm.cs.cs301.s2026.creditcardcalc.repository.AccountRepository;
import edu.wm.cs.cs301.s2026.creditcardcalc.repository.CSVAccountRepository;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.view.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.command.*;

public class ApplicationBootstrap {

    public static void main(String[] args) {

        SwingUtilities.invokeLater(() -> {

        	InterestCalculationService interestService =
        	        new InterestCalculationService();
        	SimulationResultPublisher publisher =
        	        new SimulationResultPublisher();
        	
            // SERVICES
        	SimulationService simulationService =
        	        new SimulationService(interestService);
            ValidationService validationService = new ValidationService();
            AccountRepository repository = new CSVAccountRepository();

            // APPLICATION FACADE
            ApplicationController appController =
                    new ApplicationController(
                            repository,
                            simulationService,
                            validationService);

            // MAIN CONTROLLER
            MainController mainController =
                    new MainController(appController);

            // VIEWS
            ChartPanelView chartPanel = new ChartPanelView();

            // SIMULATION CONTROLLER
            SimulationController simulationController =
                    new SimulationController(simulationService, publisher);

            // COMMAND
            RunSimulationCommand runCommand =
                    new RunSimulationCommand(simulationController);

            // CONFIG PANEL
            ConfigurationPanel configurationPanel =
                    new ConfigurationPanel(
                            mainController,
                            runCommand);

            // MAIN FRAME
            MainFrame frame =
                    new MainFrame(configurationPanel, chartPanel);

            frame.setVisible(true);
        });
    }
}