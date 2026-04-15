package edu.wm.cs.cs301.s2026.creditcardcalc.builder;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationConfiguration;

import java.math.BigDecimal;

public class SimulationConfigurationBuilder {

    private BigDecimal apr;

    public SimulationConfigurationBuilder apr(BigDecimal apr) {
        this.apr = apr;
        return this;
    }

    public SimulationConfiguration build() {
        return new SimulationConfiguration(apr);
    }
}