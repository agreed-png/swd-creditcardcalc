package edu.wm.cs.cs301.s2026.creditcardcalc.state;

/**
 * Data is loaded and all required simulation parameters have been supplied.
 * The user may run a simulation or a strategy comparison.
 *
 * <p>Design Pattern: State (Concrete)
 */
class ConfiguredState implements ApplicationState {
    @Override public boolean canLoadData()       { return true;  }
    @Override public boolean canConfigure()      { return true;  }
    @Override public boolean canRunSimulation()  { return true;  }
    @Override public boolean canCompare()        { return true;  }
    @Override public boolean canExportResults()  { return false; }
    @Override public String  getStatusLabel()    { return "Configuration ready — run simulation when ready."; }
}
