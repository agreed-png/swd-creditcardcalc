package edu.wm.cs.cs301.s2026.creditcardcalc.state;

/**
 * Represents current application state.
 *
 * Responsibilities:
 * - Controls allowed user actions.
 *
 * Design Patterns:
 * - State
 */

public interface ApplicationState {

    boolean canLoadData();
    boolean canRunSimulation();
}