package edu.wm.cs.cs301.s2026.creditcardcalc.state;

/**
 * Manages the current {@link ApplicationState} and provides transition methods.
 *
 * <p>Controllers call the transition methods (e.g., {@link #transitionToDataLoaded()})
 * rather than setting a state directly, which keeps state-change logic in one place.
 *
 * <p>Design Pattern: State (Context)
 */
public class ApplicationStateContext {

    // Singleton state instances — states are stateless so safe to reuse
    private static final ApplicationState NO_DATA          = new NoDataState();
    private static final ApplicationState DATA_LOADED      = new DataLoadedState();
    private static final ApplicationState CONFIGURED       = new ConfiguredState();
    private static final ApplicationState SIM_RUNNING      = new SimulationRunningState();
    private static final ApplicationState RESULTS_AVAILABLE = new ResultsAvailableState();

    private ApplicationState currentState;

    /** Initialises the context in the {@link NoDataState}. */
    public ApplicationStateContext() {
        this.currentState = NO_DATA;
    }

    /** @return the current application state */
    public ApplicationState getCurrentState() {
        return currentState;
    }

    // ─── Convenience delegation methods ──────────────────────────────────────

    /** @return true if the current state permits loading data */
    public boolean canLoadData()      { return currentState.canLoadData(); }

    /** @return true if the current state permits configuration changes */
    public boolean canConfigure()     { return currentState.canConfigure(); }

    /** @return true if the current state permits running a simulation */
    public boolean canRunSimulation() { return currentState.canRunSimulation(); }

    /** @return true if the current state permits strategy comparison */
    public boolean canCompare()       { return currentState.canCompare(); }

    /** @return true if the current state permits exporting results */
    public boolean canExportResults() { return currentState.canExportResults(); }

    /** @return the status label for the current state */
    public String getStatusLabel()    { return currentState.getStatusLabel(); }

    // ─── State transitions ────────────────────────────────────────────────────

    /** Transitions to {@link DataLoadedState} after a CSV is parsed successfully. */
    public void transitionToDataLoaded() {
        currentState = DATA_LOADED;
    }

    /** Transitions to {@link ConfiguredState} when all required fields are filled. */
    public void transitionToConfigured() {
        currentState = CONFIGURED;
    }

    /** Transitions to {@link SimulationRunningState} when a simulation thread starts. */
    public void transitionToSimulationRunning() {
        currentState = SIM_RUNNING;
    }

    /** Transitions to {@link ResultsAvailableState} when a simulation completes. */
    public void transitionToResultsAvailable() {
        currentState = RESULTS_AVAILABLE;
    }

    /** Resets to the initial {@link NoDataState} (e.g., when the user loads a new file). */
    public void transitionToNoData() {
        currentState = NO_DATA;
    }
}