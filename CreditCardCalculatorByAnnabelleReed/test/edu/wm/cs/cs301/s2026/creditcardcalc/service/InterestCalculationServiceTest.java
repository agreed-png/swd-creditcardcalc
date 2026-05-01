package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.DailyCompoundingInterestStrategy;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Tests for InterestCalculationService — Use Case Step 7 (system computes historical results).
 *
 * Covers: daily balance list, compound interest, grace period, payment exclusion.
 */
class InterestCalculationServiceTest {

    private static final LocalDate JAN_01 = LocalDate.of(2025, 1, 1);
    private static final LocalDate JAN_10 = LocalDate.of(2025, 1, 10);
    private static final LocalDate JAN_20 = LocalDate.of(2025, 1, 20);
    private static final LocalDate JAN_31 = LocalDate.of(2025, 1, 31);

    private AccountConfiguration config;
    private InterestCalculationService historicalService; // includeHistoricalPayments = true

    @BeforeEach
    void setUp() {
        config = makeConfig("0.35", 25, 20);
        historicalService = new InterestCalculationService(
                new DailyCompoundingInterestStrategy(), true);
    }

    // ── Basic output structure ────────────────────────────────────────────────

    @Test
    void calculate_returnsOneDailyBalancePerDay() {
        Account account = accountWithPurchase(JAN_01, "1000.00");
        List<DailyBalance> results = historicalService.calculate(account, JAN_01, JAN_10);
        assertEquals(10, results.size(), "Expect one record per day in [start, end]");
    }

    @Test
    void calculate_firstDayDateMatchesStartDate() {
        Account account = accountWithPurchase(JAN_01, "1000.00");
        List<DailyBalance> results = historicalService.calculate(account, JAN_01, JAN_10);
        assertEquals(JAN_01, results.get(0).getDate());
    }

    @Test
    void calculate_lastDayDateMatchesEndDate() {
        Account account = accountWithPurchase(JAN_01, "1000.00");
        List<DailyBalance> results = historicalService.calculate(account, JAN_01, JAN_10);
        assertEquals(JAN_10, results.get(results.size() - 1).getDate());
    }
    
    @Test
    void calculate_emptyAccount_allBalancesAreZero() {
        Account account = new Account("test", "Test", config);
        List<DailyBalance> results = historicalService.calculate(account, JAN_01, JAN_10);
        assertFalse(results.isEmpty());
        for (DailyBalance d : results) {
            assertEquals(0, d.getClosingBalance().compareTo(BigDecimal.ZERO),
                    "Closing balance must be $0 when no transactions exist");
            assertEquals(0, d.getInterestAccrued().compareTo(BigDecimal.ZERO),
                    "Interest must be $0 when balance is zero");
        }
    }

    // ── Interest accrual ─────────────────────────────────────────────────────

    @Test
    void calculate_interestAccrues_whenBalanceIsPositive() {
        Account account = accountWithPurchase(JAN_01, "1000.00");
        List<DailyBalance> results = historicalService.calculate(account, JAN_01, JAN_31);

        BigDecimal totalInterest = results.stream()
                .map(DailyBalance::getInterestAccrued)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertTrue(totalInterest.compareTo(BigDecimal.ZERO) > 0,
                "Interest must accrue on a positive balance");
    }
    
    @Test
    void calculate_noInterest_whenBalanceIsZero() {
        Account account = new Account("test", "Test", config);
        List<DailyBalance> results = historicalService.calculate(account, JAN_01, JAN_10);
        BigDecimal totalInterest = results.stream()
                .map(DailyBalance::getInterestAccrued)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, totalInterest.compareTo(BigDecimal.ZERO),
                "No interest should accrue when balance is always $0");
    }

    @Test
    void calculate_closingBalance_exceedsOpeningBalance_afterInterest() {
        Account account = accountWithPurchase(JAN_01, "1000.00");
        List<DailyBalance> results = historicalService.calculate(account, JAN_01, JAN_31);

        BigDecimal opening = results.get(0).getOpeningBalance();
        BigDecimal closing = results.get(results.size() - 1).getClosingBalance();
        assertTrue(closing.compareTo(opening) > 0,
                "Closing balance must exceed opening after interest accrues");
    }

    // ── Payment handling (historical mode: payments included) ─────────────────

    @Test
    void calculate_historicalMode_paymentReducesBalance() {
        Account account = new Account("test", "Test", config);
        account.addTransaction(new Transaction(
                JAN_01, "Balance", new BigDecimal("1000.00"), Transaction.Type.PURCHASE, ""));
        account.addTransaction(new Transaction(
                JAN_10, "Payment", new BigDecimal("500.00"), Transaction.Type.PAYMENT, ""));

        List<DailyBalance> results = historicalService.calculate(account, JAN_01, JAN_20);

        // Balance after Jan 10 payment should be roughly 500 (plus small interest)
        DailyBalance dayAfterPayment = results.stream()
                .filter(d -> d.getDate().equals(JAN_10))
                .findFirst().orElseThrow();
        assertTrue(dayAfterPayment.getClosingBalance().compareTo(new BigDecimal("600")) < 0,
                "Balance after $500 payment on a ~$1000 balance should be well below $600");
    }

    @Test
    void calculate_whatIfMode_paymentIgnored() {
        InterestCalculationService whatIfService = new InterestCalculationService(
                new DailyCompoundingInterestStrategy(), false);

        Account account = new Account("test", "Test", config);
        account.addTransaction(new Transaction(
                JAN_01, "Balance", new BigDecimal("1000.00"), Transaction.Type.PURCHASE, ""));
        account.addTransaction(new Transaction(
                JAN_10, "Payment", new BigDecimal("1000.00"), Transaction.Type.PAYMENT, ""));

        List<DailyBalance> results = whatIfService.calculate(account, JAN_01, JAN_20);

        // In what-if mode the payment is skipped; balance should remain near $1000
        DailyBalance lastDay = results.get(results.size() - 1);
        assertTrue(lastDay.getClosingBalance().compareTo(new BigDecimal("900")) > 0,
                "What-if mode must ignore PAYMENT rows — balance should stay near original");
    }

    // ── Grace period ──────────────────────────────────────────────────────────

    @Test
    void calculate_gracePeriod_suppressesInterestAfterPayInFull() {
        // Grace period = 25 days.  Pay balance to $0 on Jan 1, then make a new purchase Jan 2.
        // Interest should be zero during the 25-day grace window.
        AccountConfiguration graceConfig = makeConfig("0.35", 25, 20);
        Account account = new Account("test", "Test", graceConfig);
        // Start with $500 balance
        account.addTransaction(new Transaction(
                JAN_01, "Balance", new BigDecimal("500.00"), Transaction.Type.PURCHASE, ""));
        // Pay it off immediately (also on Jan 1 as a payment in same-day events)
        account.addTransaction(new Transaction(
                JAN_01, "Payment", new BigDecimal("500.00"), Transaction.Type.PAYMENT, ""));
        // New purchase on Jan 2
        account.addTransaction(new Transaction(
                JAN_01.plusDays(1), "Gas", new BigDecimal("200.00"), Transaction.Type.PURCHASE, ""));

        InterestCalculationService svc = new InterestCalculationService(
                new DailyCompoundingInterestStrategy(), true);
        List<DailyBalance> results = svc.calculate(account, JAN_01, JAN_01.plusDays(10));

        BigDecimal totalInterest = results.stream()
                .map(DailyBalance::getInterestAccrued)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertEquals(0, totalInterest.compareTo(BigDecimal.ZERO),
                "No interest should accrue within the grace period after paying in full");
    }

    @Test
    void calculate_noGracePeriod_interestAccruesImmediately() {
        AccountConfiguration noGraceConfig = makeConfig("0.35", 0, 20);
        Account account = new Account("test", "Test", noGraceConfig);
        account.addTransaction(new Transaction(
                JAN_01, "Balance", new BigDecimal("500.00"), Transaction.Type.PURCHASE, ""));
        account.addTransaction(new Transaction(
                JAN_01, "Payment", new BigDecimal("500.00"), Transaction.Type.PAYMENT, ""));
        account.addTransaction(new Transaction(
                JAN_01.plusDays(1), "Gas", new BigDecimal("200.00"), Transaction.Type.PURCHASE, ""));

        InterestCalculationService svc = new InterestCalculationService(
                new DailyCompoundingInterestStrategy(), true);
        List<DailyBalance> results = svc.calculate(account, JAN_01, JAN_01.plusDays(10));

        BigDecimal totalInterest = results.stream()
                .map(DailyBalance::getInterestAccrued)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertTrue(totalInterest.compareTo(BigDecimal.ZERO) > 0,
                "With no grace period, interest must accrue on the new purchase");
    }

    // ── Transaction ordering ──────────────────────────────────────────────────

    @Test
    void calculate_multipleTransactionsOnSameDay_allApplied() {
        Account account = new Account("test", "Test", config);
        account.addTransaction(new Transaction(
                JAN_01, "Groceries", new BigDecimal("300.00"), Transaction.Type.PURCHASE, ""));
        account.addTransaction(new Transaction(
                JAN_01, "Gas", new BigDecimal("200.00"), Transaction.Type.PURCHASE, ""));

        List<DailyBalance> results = historicalService.calculate(account, JAN_01, JAN_10);

        // Opening balance on Jan 1 should be $0 (before any transactions),
        // and the combined $500 purchase should be reflected from day 1 forward.
        BigDecimal lastClosing = results.get(results.size() - 1).getClosingBalance();
        // Balance should be at least $500 ($300 + $200); grace period may suppress
        // interest so we use >= rather than > to avoid a false failure.
        assertTrue(lastClosing.compareTo(new BigDecimal("500")) >= 0,
                "Both same-day purchases must be reflected in the running balance");
    }

    // ── Helpers ───────────────────────────────────────────────────────────────

    private Account accountWithPurchase(LocalDate date, String amount) {
        // Use "Balance" category so the grace-period pre-loop guard recognises this
        // as a pre-existing opening debt (not a new purchase from $0), which means
        // interest accrues from day one — matching the intent of the interest tests.
        Account account = new Account("test", "Test", config);
        account.addTransaction(new Transaction(
                date, "Balance", new BigDecimal(amount), Transaction.Type.PURCHASE, ""));
        return account;
    }

    private AccountConfiguration makeConfig(String apr, int graceDays, int dueDay) {
        return new AccountConfiguration(
                new BigDecimal(apr), 30, new BigDecimal("0.035"),
                new BigDecimal("30.00"), new BigDecimal("5000.00"),
                graceDays, dueDay);
    }
}