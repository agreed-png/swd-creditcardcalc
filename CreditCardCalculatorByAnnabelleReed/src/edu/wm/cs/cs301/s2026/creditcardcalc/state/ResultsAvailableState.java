package edu.wm.cs.cs301.s2026.creditcardcalc.state;

/**
 * A simulation has completed and results are displayed in the charts.
 * All actions including export are available; the user may also reconfigure
 * and run again.
 *
 * <p>Design Pattern: State (Concrete)
 */
class ResultsAvailableState implements ApplicationState {
    @Override public boolean canLoadData()       { return true;  }
    @Override public boolean canConfigure()      { return true;  }
    @Override public boolean canRunSimulation()  { return true;  }
    @Override public boolean canCompare()        { return true;  }
    @Override public boolean canExportResults()  { return true;  }
    @Override public String  getStatusLabel()    { return "Results available — reconfigure or export as needed."; }
}