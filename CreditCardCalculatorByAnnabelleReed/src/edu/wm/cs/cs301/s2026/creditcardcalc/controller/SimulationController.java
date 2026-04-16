package edu.wm.cs.cs301.s2026.creditcardcalc.controller;

import java.util.List;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationListener;
import edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationResultPublisher;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.SimulationService;

public class SimulationController {

    private final SimulationService service;
    private final SimulationResultPublisher publisher;

    public SimulationController(
            SimulationService service,
            SimulationResultPublisher publisher) {

        this.service = service;
        this.publisher = publisher;
    }

    public void runSimulation() {

        List<DailyBalance> balances =
                service.runSimulation();
        
        System.out.print("run simulation");
        for(DailyBalance l : balances) {
        	System.out.println(l);
        }

        publisher.publish(balances);
    }
}