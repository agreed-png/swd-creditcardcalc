package edu.wm.cs.cs301.s2026.creditcardcalc.observer;

import java.util.ArrayList;
import java.util.List;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;

/**
 * Publishes simulation results to observers.
 *
 * Design Patterns:
 * - Observer (Subject)
 */

public class SimulationResultPublisher {
	

    private final List<SimulationListener> listeners =
            new ArrayList<>();

    public void addListener(SimulationListener l) {
        listeners.add(l);
    }

    public void publish(List<DailyBalance> balances) {
    	
    	System.out.print("publish");

        for(SimulationListener l : listeners)
            l.onSimulationUpdated(balances);
    }
}