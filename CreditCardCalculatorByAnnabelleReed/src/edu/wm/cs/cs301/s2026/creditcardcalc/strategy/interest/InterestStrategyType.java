package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest;

/**
 * Enumerates the interest calculation algorithms available in the UI.
 * Passed to {@link edu.wm.cs.cs301.s2026.creditcardcalc.factory.StrategyFactory}
 * to obtain a concrete implementation.
 */
public enum InterestStrategyType {
    DAILY_COMPOUNDING("Daily Compounding (standard)"),
    AVERAGE_DAILY_BALANCE("Average Daily Balance");

    private final String displayName;

    InterestStrategyType(String displayName) {
        this.displayName = displayName;
    }

    /** @return the label shown in the UI dropdown */
    public String getDisplayName() { return displayName; }

    @Override
    public String toString() { return displayName; }
}