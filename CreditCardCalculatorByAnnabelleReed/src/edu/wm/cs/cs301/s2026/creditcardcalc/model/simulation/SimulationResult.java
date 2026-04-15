package edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation;

public class SimulationResult {

    private final int months;
    private final double finalBalance;

    public SimulationResult(int months, double finalBalance) {
        this.months = months;
        this.finalBalance = finalBalance;
    }

    public int getMonths() {
        return months;
    }

    public double getFinalBalance() {
        return finalBalance;
    }
}