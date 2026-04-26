package edu.wm.cs.cs301.s2026.creditcardcalc.observer;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationResult;

/**
 * Observer interface for receiving simulation lifecycle events.
 *
 * <p>Implement this interface in any view or component that needs to
 * react when a simulation completes or fails.
 *
 * <p>Design Pattern: Observer (Subscriber)
 */
public interface SimulationListener {

    /**
     * Called when a simulation run has completed successfully.
     *
     * @param result the completed simulation result; never null
     */
    void onSimulationComplete(SimulationResult result);

    /**
     * Called when a simulation run fails with an error.
     *
     * @param message a human-readable error description
     */
    void onSimulationError(String message);
}