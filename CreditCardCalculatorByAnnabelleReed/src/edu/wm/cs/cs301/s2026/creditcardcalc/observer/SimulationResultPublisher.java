package edu.wm.cs.cs301.s2026.creditcardcalc.observer;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationResult;

import java.util.ArrayList;
import java.util.List;
import java.util.Objects;

/**
 * Publishes simulation results and errors to all registered {@link SimulationListener} instances.
 *
 * <p>Views register themselves via {@link #addListener(SimulationListener)}; services
 * publish outcomes via {@link #publishResult(SimulationResult)} or
 * {@link #publishError(String)}.
 *
 * <p>Design Pattern: Observer (Subject / Publisher)
 */
public class SimulationResultPublisher {

    private final List<SimulationListener> listeners = new ArrayList<>();

    /**
     * Registers a listener to receive simulation events.
     *
     * @param listener the observer to add; must not be null
     */
    public void addListener(SimulationListener listener) {
        Objects.requireNonNull(listener, "listener must not be null");
        if (!listeners.contains(listener)) {
            listeners.add(listener);
        }
    }

    /**
     * Removes a previously registered listener.
     *
     * @param listener the observer to remove
     */
    public void removeListener(SimulationListener listener) {
        listeners.remove(listener);
    }

    /**
     * Notifies all registered listeners that a simulation has completed.
     *
     * @param result the result to broadcast; must not be null
     */
    public void publishResult(SimulationResult result) {
        Objects.requireNonNull(result, "result must not be null");
        for (SimulationListener listener : List.copyOf(listeners)) {
            listener.onSimulationComplete(result);
        }
    }

    /**
     * Notifies all registered listeners that a simulation has failed.
     *
     * @param message the error description
     */
    public void publishError(String message) {
        for (SimulationListener listener : List.copyOf(listeners)) {
            listener.onSimulationError(message);
        }
    }

    /** @return the current number of registered listeners */
    public int listenerCount() {
        return listeners.size();
    }
}