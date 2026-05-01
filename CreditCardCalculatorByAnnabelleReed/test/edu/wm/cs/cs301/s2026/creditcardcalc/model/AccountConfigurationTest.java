package edu.wm.cs.cs301.s2026.creditcardcalc.model;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for AccountConfiguration — Use Case Step 5 (user enters configuration).
 */
class AccountConfigurationTest {

    // ── Step 5: user enters APR and billing rules ─────────────────────────────

    @Test
    void dailyPeriodicRate_isAprDividedBy365() {
        AccountConfiguration config = config("0.35", 30, "0.035", 25, 20);
        BigDecimal expected = new BigDecimal("0.35").divide(
                BigDecimal.valueOf(365), 10, java.math.RoundingMode.HALF_UP);
        assertEquals(0, expected.compareTo(config.getDailyPeriodicRate()),
                "Daily rate must equal APR / 365");
    }

    @Test
    void constructor_rejectsNullApr() {
        assertThrows(IllegalArgumentException.class, () ->
                new AccountConfiguration(null, 30, new BigDecimal("0.035"),
                        new BigDecimal("30"), new BigDecimal("5000"), 25, 20));
    }

    @Test
    void constructor_rejectsZeroApr() {
        assertThrows(IllegalArgumentException.class, () ->
                config("0", 30, "0.035", 25, 20));
    }

    @Test
    void constructor_rejectsNegativeApr() {
        assertThrows(IllegalArgumentException.class, () ->
                config("-0.10", 30, "0.035", 25, 20));
    }

    @Test
    void billingCycleDays_defaultsTo30_whenZeroProvided() {
        AccountConfiguration config = config("0.20", 0, "0.035", 25, 20);
        assertEquals(30, config.getBillingCycleDays());
    }

    @Test
    void gracePeriodDays_storedCorrectly() {
        AccountConfiguration config = config("0.20", 30, "0.035", 25, 20);
        assertEquals(25, config.getGracePeriodDays());
    }

    @Test
    void gracePeriodDays_clampedToZeroWhenNegative() {
        AccountConfiguration config = new AccountConfiguration(
                new BigDecimal("0.20"), 30, new BigDecimal("0.035"),
                new BigDecimal("30"), new BigDecimal("5000"), -5, 20);
        assertEquals(0, config.getGracePeriodDays());
    }

    @Test
    void dueDayOfMonth_storedCorrectly() {
        AccountConfiguration config = config("0.20", 30, "0.035", 25, 15);
        assertEquals(15, config.getDueDayOfMonth());
    }

    @Test
    void dueDayOfMonth_defaultsTo31_forOutOfRangeValue() {
        // Values outside [1, 31] fall back to the default of 31
        AccountConfiguration config = new AccountConfiguration(
                new BigDecimal("0.20"), 30, new BigDecimal("0.035"),
                new BigDecimal("30"), new BigDecimal("5000"), 25, 32);
        assertEquals(31, config.getDueDayOfMonth());
    }

    @Test
    void minimumPaymentFloor_storedCorrectly() {
        AccountConfiguration config = new AccountConfiguration(
                new BigDecimal("0.20"), 30, new BigDecimal("0.035"),
                new BigDecimal("30.00"), new BigDecimal("5000"), 25, 20);
        assertEquals(0, new BigDecimal("30.00").compareTo(config.getMinimumPaymentFloor()));
    }

    // ── Helper ────────────────────────────────────────────────────────────────

    private static AccountConfiguration config(String apr, int cycleDays,
                                                String minPct, int grace, int dueDay) {
        return new AccountConfiguration(
                new BigDecimal(apr), cycleDays, new BigDecimal(minPct),
                new BigDecimal("30.00"), new BigDecimal("5000.00"),
                grace, dueDay);
    }
}