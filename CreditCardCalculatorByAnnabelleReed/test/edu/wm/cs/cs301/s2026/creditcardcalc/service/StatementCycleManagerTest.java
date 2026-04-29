package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycle;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.statement.StatementCycleManager;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.DailyCompoundingInterestStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for StatementCycleManager — Use Case Step 7 (billing cycles and minimum payments).
 */
class StatementCycleManagerTest {

    private static final LocalDate JAN_01 = LocalDate.of(2025, 1, 1);
    private static final LocalDate MAR_31 = LocalDate.of(2025, 3, 31);

    private AccountConfiguration config;
    private StatementCycleManager manager;
    private InterestCalculationService service;

    @BeforeEach
    void setUp() {
        // Due day = 20, grace = 25 days, minPct = 3.5%, floor = $30
        config = new AccountConfiguration(
                new BigDecimal("0.35"), 31, new BigDecimal("0.035"),
                new BigDecimal("30.00"), new BigDecimal("5000.00"),
                25, 20);
        manager = new StatementCycleManager(config);
        service = new InterestCalculationService(
                new DailyCompoundingInterestStrategy(), true);
    }

    // ── Basic structure ───────────────────────────────────────────────────────

    @Test
    void buildCycles_returnsEmptyList_forEmptyDailyBalances() {
        List<StatementCycle> cycles = manager.buildCycles(List.of());
        assertTrue(cycles.isEmpty());
    }

    @Test
    void buildCycles_producesAtLeastOneCycle_forOneMonthOfData() {
        List<DailyBalance> daily = computeDaily(JAN_01, JAN_01.plusMonths(1));
        List<StatementCycle> cycles = manager.buildCycles(daily);
        assertFalse(cycles.isEmpty());
    }

    @Test
    void buildCycles_cycleEnd_alignsToDueDayOfMonth() {
        // Due day = 20, so every cycle should end on the 20th of some month
        List<DailyBalance> daily = computeDaily(JAN_01, MAR_31);
        List<StatementCycle> cycles = manager.buildCycles(daily);

        for (StatementCycle cycle : cycles) {
            LocalDate end = cycle.getCycleEnd();
            assertTrue(end.getDayOfMonth() == 20
                            || end.getDayOfMonth() == end.lengthOfMonth(),
                    "Cycle end must be the 20th (or last day of month if shorter): " + end);
        }
    }

    @Test
    void buildCycles_allDaysAccountedFor_noGaps() {
        List<DailyBalance> daily = computeDaily(JAN_01, JAN_01.plusMonths(2));
        List<StatementCycle> cycles = manager.buildCycles(daily);

        int totalDays = cycles.stream()
                .mapToInt(c -> c.getDailyBalances().size())
                .sum();
        assertEquals(daily.size(), totalDays,
                "Every daily balance should belong to exactly one cycle");
    }

    @Test
    void buildCycles_cycleStartMatchesDayAfterPreviousCycleEnd() {
        List<DailyBalance> daily = computeDaily(JAN_01, MAR_31);
        List<StatementCycle> cycles = manager.buildCycles(daily);

        for (int i = 1; i < cycles.size(); i++) {
            LocalDate prevEnd   = cycles.get(i - 1).getCycleEnd();
            LocalDate thisStart = cycles.get(i).getCycleStart();
            assertEquals(prevEnd.plusDays(1), thisStart,
                    "Each cycle must start the day after the previous one ends");
        }
    }

    // ── Statement balance ─────────────────────────────────────────────────────

    @Test
    void buildCycles_statementBalance_equalsLastClosingBalanceInCycle() {
        List<DailyBalance> daily = computeDaily(JAN_01, JAN_01.plusMonths(1));
        List<StatementCycle> cycles = manager.buildCycles(daily);
        StatementCycle first = cycles.get(0);

        List<DailyBalance> days = first.getDailyBalances();
        BigDecimal lastClosing = days.get(days.size() - 1).getClosingBalance();
        assertEquals(0, lastClosing.compareTo(first.getStatementBalance()),
                "Statement balance must equal the last day's closing balance");
    }

    @Test
    void buildCycles_totalInterest_equalsSumOfDailyInterestInCycle() {
        List<DailyBalance> daily = computeDaily(JAN_01, JAN_01.plusMonths(1));
        List<StatementCycle> cycles = manager.buildCycles(daily);
        StatementCycle first = cycles.get(0);

        BigDecimal sumInterest = first.getDailyBalances().stream()
                .map(DailyBalance::getInterestAccrued)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, sumInterest.compareTo(first.getTotalInterest()),
                "Cycle total interest must equal sum of daily interest records");
    }

    // ── Minimum payment ───────────────────────────────────────────────────────

    @Test
    void minimumPayment_isAtLeastFloor_whenBalanceExceedsFloor() {
        List<DailyBalance> daily = computeDaily(JAN_01, JAN_01.plusMonths(1));
        List<StatementCycle> cycles = manager.buildCycles(daily);

        for (StatementCycle cycle : cycles) {
            if (cycle.getStatementBalance().compareTo(new BigDecimal("30.00")) > 0) {
                assertTrue(cycle.getMinimumPaymentDue()
                                .compareTo(new BigDecimal("30.00")) >= 0,
                        "Minimum payment must not fall below the $30 floor");
            }
        }
    }

    @Test
    void minimumPayment_isBalanceItself_whenBalanceLessThanFloor() {
        // Create a tiny balance (less than $30 floor) manually
        List<DailyBalance> tinyBalance = List.of(
                new DailyBalance(JAN_01,
                        new BigDecimal("10.00"),
                        new BigDecimal("10.05"),
                        new BigDecimal("0.05"),
                        BigDecimal.ZERO));
        List<StatementCycle> cycles = manager.buildCycles(tinyBalance);
        StatementCycle cycle = cycles.get(0);

        // Statement balance ~ $10.05, which is less than the $30 floor.
        // Per the rule: if balance < floor, minimum payment = balance itself.
        assertEquals(0, cycle.getStatementBalance()
                        .compareTo(cycle.getMinimumPaymentDue()),
                "When balance < floor, minimum payment must equal the full balance");
    }

    @Test
    void minimumPayment_isZero_whenBalanceIsZero() {
        List<DailyBalance> zeroDays = List.of(
                new DailyBalance(JAN_01, BigDecimal.ZERO, BigDecimal.ZERO,
                        BigDecimal.ZERO, BigDecimal.ZERO));
        List<StatementCycle> cycles = manager.buildCycles(zeroDays);
        assertEquals(0, BigDecimal.ZERO.compareTo(cycles.get(0).getMinimumPaymentDue()));
    }

    @Test
    void minimumPayment_usesPercentage_whenPercentExceedsFloor() {
        // With 3.5% min and $30 floor: need balance > $30 / 0.035 ≈ $857 for percent to win
        List<DailyBalance> highBalance = List.of(
                new DailyBalance(JAN_01,
                        new BigDecimal("2000.00"),
                        new BigDecimal("2000.00"),
                        BigDecimal.ZERO,
                        BigDecimal.ZERO));
        List<StatementCycle> cycles = manager.buildCycles(highBalance);
        StatementCycle cycle = cycles.get(0);

        BigDecimal expectedMin = new BigDecimal("2000.00")
                .multiply(new BigDecimal("0.035"))
                .setScale(2, java.math.RoundingMode.HALF_UP);
        assertEquals(0, expectedMin.compareTo(cycle.getMinimumPaymentDue()),
                "Minimum payment should be 3.5% of $2000 = $70.00");
    }

    // ── Multi-month scenario ──────────────────────────────────────────────────

    @Test
    void buildCycles_threeMonths_producesThreeOrMoreCycles() {
        List<DailyBalance> daily = computeDaily(JAN_01, MAR_31);
        List<StatementCycle> cycles = manager.buildCycles(daily);
        assertTrue(cycles.size() >= 3,
                "Three months of data spanning three due dates should produce >= 3 cycles");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private List<DailyBalance> computeDaily(LocalDate start, LocalDate end) {
        Account account = new Account("test", "Test", config);
        account.addTransaction(new Transaction(
                start, "Balance", new BigDecimal("1500.00"), Transaction.Type.PURCHASE, ""));
        return service.calculate(account, start, end);
    }
}