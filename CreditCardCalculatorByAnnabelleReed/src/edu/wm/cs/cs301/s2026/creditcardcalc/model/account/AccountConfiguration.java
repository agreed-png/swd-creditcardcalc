package edu.wm.cs.cs301.s2026.creditcardcalc.model.account;

import java.math.BigDecimal;

/**
 * Holds user-defined account parameters.
 *
 * Responsibilities:
 * - Stores APR and billing configuration.
 * - Defines minimum payment rules.
 */

public class AccountConfiguration {

    private BigDecimal apr;

    public AccountConfiguration(BigDecimal apr) {
        this.apr = apr;
    }

    public BigDecimal getApr() {
        return apr;
    }
}