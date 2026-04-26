package edu.wm.cs.cs301.s2026.creditcardcalc.state;

/**
 * Represents the current application state and controls which user
 * actions are permitted at any given moment.
 *
 * <p>Each concrete state enables or disables UI actions by returning
 * true/false from its capability methods. The
 * {@link edu.wm.cs.cs301.s2026.creditcardcalc.controller.MainController}
 * queries the current state before executing any command.
 *
 * <p>State transitions follow this sequence:
 * <pre>
 *   NoData → DataLoaded → Configured → SimulationRunning → ResultsAvailable
 *                 ↑_____________________________________|
 * </pre>
 *
 * <p>Design Pattern: State
 */
public interface ApplicationState {

    /** @return true if the user may load a CSV file in this state */
    boolean canLoadData();

    /** @return true if the user may edit the simulation configuration */
    boolean canConfigure();

    /** @return true if the user may start a simulation run */
    boolean canRunSimulation();

    /** @return true if the user may request a strategy comparison */
    boolean canCompare();

    /** @return true if simulation results are available for export or inspection */
    boolean canExportResults();

    /**
     * Returns a short label displayed in the status bar to communicate
     * the current state to the user.
     *
     * @return human-readable state label
     */
    String getStatusLabel();
}