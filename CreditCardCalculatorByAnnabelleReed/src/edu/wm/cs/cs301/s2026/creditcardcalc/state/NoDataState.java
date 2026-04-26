package edu.wm.cs.cs301.s2026.creditcardcalc.state;

/**
 * Initial state: no CSV has been loaded yet.
 * Only the "Load CSV" action is available.
 *
 * <p>Design Pattern: State (Concrete)
 */
class NoDataState implements ApplicationState {
    @Override public boolean canLoadData()       { return true;  }
    @Override public boolean canConfigure()      { return false; }
    @Override public boolean canRunSimulation()  { return false; }
    @Override public boolean canCompare()        { return false; }
    @Override public boolean canExportResults()  { return false; }
    @Override public String  getStatusLabel()    { return "No data loaded — please open a CSV file."; }
}