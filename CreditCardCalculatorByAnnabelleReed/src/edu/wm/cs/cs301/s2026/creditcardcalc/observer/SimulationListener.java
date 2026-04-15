package edu.wm.cs.cs301.s2026.creditcardcalc.observer;

import java.util.List;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;

/**
 * Observer receiving simulation updates.
 *
 * Design Patterns:
 * - Observer
 */

public interface SimulationListener {

    void onSimulationUpdated(List<DailyBalance> balances);
}