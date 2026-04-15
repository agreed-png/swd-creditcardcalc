package edu.wm.cs.cs301.s2026.creditcardcalc.observer;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;

import java.util.ArrayList;
import java.util.List;

public class SimulationResultPublisher {

    private final List<SimulationListener> listeners =
            new ArrayList<>();

    public void addListener(SimulationListener l) {
        listeners.add(l);
    }

    public void publish(List<DailyBalance> result) {
        listeners.forEach(l -> l.onSimulationComplete(result));
    }
}