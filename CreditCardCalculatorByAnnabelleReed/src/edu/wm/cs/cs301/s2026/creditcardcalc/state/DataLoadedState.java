package edu.wm.cs.cs301.s2026.creditcardcalc.state;

/**
 * A CSV has been loaded and parsed successfully.
 * The user may now configure the simulation.
 *
 * <p>Design Pattern: State (Concrete)
 */
class DataLoadedState implements ApplicationState {
    @Override public boolean canLoadData()       { return true;  }
    @Override public boolean canConfigure()      { return true;  }
    @Override public boolean canRunSimulation()  { return false; }
    @Override public boolean canCompare()        { return false; }
    @Override public boolean canExportResults()  { return false; }
    @Override public String  getStatusLabel()    { return "Data loaded — configure simulation parameters."; }
}