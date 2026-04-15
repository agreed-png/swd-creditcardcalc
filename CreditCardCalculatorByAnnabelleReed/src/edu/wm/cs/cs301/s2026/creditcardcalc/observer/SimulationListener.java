package edu.wm.cs.cs301.s2026.creditcardcalc.observer;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import java.util.List;

public interface SimulationListener {
    void onSimulationComplete(List<DailyBalance> result);
}