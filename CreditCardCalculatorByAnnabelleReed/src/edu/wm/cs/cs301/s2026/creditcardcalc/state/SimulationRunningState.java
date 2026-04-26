package edu.wm.cs.cs301.s2026.creditcardcalc.state;

/**
 * A simulation is actively running on a background thread.
 * All user actions are disabled to prevent concurrent modifications.
 *
 * <p>Design Pattern: State (Concrete)
 */
class SimulationRunningState implements ApplicationState {
    @Override public boolean canLoadData()       { return false; }
    @Override public boolean canConfigure()      { return false; }
    @Override public boolean canRunSimulation()  { return false; }
    @Override public boolean canCompare()        { return false; }
    @Override public boolean canExportResults()  { return false; }
    @Override public String  getStatusLabel()    { return "Simulation running — please wait…"; }
}