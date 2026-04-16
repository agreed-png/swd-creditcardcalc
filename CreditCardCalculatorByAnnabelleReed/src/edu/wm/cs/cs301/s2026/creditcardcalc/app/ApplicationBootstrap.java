package edu.wm.cs.cs301.s2026.creditcardcalc.app;

import java.math.BigDecimal;

import javax.swing.SwingUtilities;

import edu.wm.cs.cs301.s2026.creditcardcalc.controller.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.factory.StrategyFactory;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationResultPublisher;
import edu.wm.cs.cs301.s2026.creditcardcalc.repository.AccountRepository;
import edu.wm.cs.cs301.s2026.creditcardcalc.repository.CSVAccountRepository;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.view.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.command.*;

public class ApplicationBootstrap {

    public static void main(String[] args) {

    	SwingUtilities.invokeLater(() -> {

    		StrategyFactory factory = new StrategyFactory();

    		// STRATEGIES (configured via factory)
    		InterestCalculationStrategy interest =
    		        factory.createInterestStrategy(
    		                "DAILY_COMPOUND",
    		                BigDecimal.valueOf(0.02)
    		        );

    		PaymentStrategy payment =
    		        factory.createPaymentStrategy(
    		                "FIXED",
    		                BigDecimal.valueOf(50)
    		        );
    		
    		 // OTHER SERVICES
    	    ValidationService validationService = new ValidationService();
    	    AccountRepository repository = new CSVAccountRepository();

    	    LoadCSVCommand loader = new LoadCSVCommand(repository);
    	    loader.execute();
    	    Account account = repository.getAccount();

    		// ENGINE
    		InterestCalculationService engine =
    		        new InterestCalculationService(interest, payment, account);

    		// FACADE
    		SimulationService simulationService =
    		        new SimulationService(engine);

    	   

    	    // CONTROLLERS
    	    ApplicationController appController =
    	            new ApplicationController(
    	                    repository,
    	                    simulationService,
    	                    validationService);

    	    MainController mainController =
    	            new MainController(appController);

    	    ChartPanelView chartPanel = new ChartPanelView();
    	 // OBSERVER
    	    SimulationResultPublisher publisher = new SimulationResultPublisher();
    	    publisher.addListener(chartPanel);

    	    SimulationController simulationController =
    	            new SimulationController(simulationService, publisher);

    	    RunSimulationCommand runCommand =
    	            new RunSimulationCommand(simulationController);

    	    ConfigurationPanel configurationPanel =
    	            new ConfigurationPanel(mainController, runCommand);

    	    MainFrame frame =
    	            new MainFrame(configurationPanel, chartPanel);

    	    frame.setVisible(true);
    	});
    }
}