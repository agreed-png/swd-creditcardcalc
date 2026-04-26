package edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment;

/**
 * Enumerates the payment strategies available in the UI dropdown.
 * Passed to {@link edu.wm.cs.cs301.s2026.creditcardcalc.factory.StrategyFactory}
 * to obtain a concrete implementation.
 */
public enum PaymentStrategyType {
    FULL_PAYMENT("Pay Full Balance"),
    MINIMUM_ONLY("Minimum Payment Only"),
    FIXED_AMOUNT("Fixed Monthly Amount"),
    NO_PAYMENT("No Payment (interest only)");

    private final String displayName;

    PaymentStrategyType(String displayName) {
        this.displayName = displayName;
    }

    /** @return the label shown in the UI dropdown */
    public String getDisplayName() { return displayName; }

    @Override
    public String toString() { return displayName; }
}