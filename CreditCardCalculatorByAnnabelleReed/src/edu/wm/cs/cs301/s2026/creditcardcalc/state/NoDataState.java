package edu.wm.cs.cs301.s2026.creditcardcalc.state;

public class NoDataState implements ApplicationState {

    public boolean canLoadData(){ return true; }
    public boolean canRunSimulation(){ return false; }
}