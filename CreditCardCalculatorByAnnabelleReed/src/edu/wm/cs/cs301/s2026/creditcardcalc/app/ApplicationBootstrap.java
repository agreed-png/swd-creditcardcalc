package edu.wm.cs.cs301.s2026.creditcardcalc.app;

import edu.wm.cs.cs301.s2026.creditcardcalc.controller.MainController;
import edu.wm.cs.cs301.s2026.creditcardcalc.repository.CSVAccountRepository;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.SimulationService;
import edu.wm.cs.cs301.s2026.creditcardcalc.view.MainFrame;

public class ApplicationBootstrap {

    public void start() {

        CSVAccountRepository repository = new CSVAccountRepository();
        SimulationService simulationService = new SimulationService();

        MainController controller =
                new MainController(repository, simulationService);

        MainFrame frame = new MainFrame(controller);

        frame.setVisible(true);
    }

    public static void main(String[] args) {
        new ApplicationBootstrap().start();
    }
}