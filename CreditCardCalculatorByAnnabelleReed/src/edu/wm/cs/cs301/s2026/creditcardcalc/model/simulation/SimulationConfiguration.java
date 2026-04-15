package edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation;

import java.math.BigDecimal;

public class SimulationConfiguration {

    public final BigDecimal apr;

    public SimulationConfiguration(BigDecimal apr) {
        this.apr = apr;
    }
}