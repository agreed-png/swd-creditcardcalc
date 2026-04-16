package edu.wm.cs.cs301.s2026.creditcardcalc.model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.DailyCompoundingInterestStrategy;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.FixedPaymentStrategy;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.InterestCalculationService;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;

import edu.wm.cs.cs301.s2026.creditcardcalc.builder.SimulationConfigurationBuilder;

import java.time.LocalDate;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class CreditCardCalculatorTest {

    private Account account;
    private InterestCalculationService service;

    @BeforeEach
    void setup() {
        // Create strategies
        DailyCompoundingInterestStrategy interestStrategy =
                new DailyCompoundingInterestStrategy();

        FixedPaymentStrategy paymentStrategy =
                new FixedPaymentStrategy(200);

        // Create service
        service = new InterestCalculationService(
                interestStrategy,
                paymentStrategy
        );

        // Create account with transactions
        account = new Account();

        account.addTransaction(new Transaction(
                LocalDate.of(2025, 1, 1),
                "INITIAL_BALANCE",
                4000
        ));

        account.addTransaction(new Transaction(
                LocalDate.of(2025, 1, 15),
                "PURCHASE",
                500
        ));

        account.addTransaction(new Transaction(
                LocalDate.of(2025, 1, 20),
                "PAYMENT",
                -300
        ));
    }

    // 🔥 FULL SYSTEM TEST
    @Test
    void shouldComputeDailyBalancesCorrectly() {
        List<DailyBalance> results = service.calculate(account);

        assertNotNull(results);
        assertFalse(results.isEmpty());

        // Check that balances exist and grow with interest
        DailyBalance firstDay = results.get(0);
        DailyBalance lastDay = results.get(results.size() - 1);

        assertTrue(firstDay.getBalance() > 0);
        assertTrue(lastDay.getBalance() >= firstDay.getBalance());
    }

    // 🔥 BUILDER + CONFIG TEST
    @Test
    void shouldBuildValidSimulationConfiguration() {
        SimulationConfiguration config =
                new SimulationConfigurationBuilder()
                        .withApr(0.35)
                        .withInitialBalance(4000)
                        .build();

        assertNotNull(config);
        assertEquals(0.35, config.getApr());
        assertEquals(4000, config.getInitialBalance());
    }

    // ⚠️ EDGE CASE: ZERO APR
    @Test
    void shouldNotAccrueInterestWhenAprIsZero() {
        DailyCompoundingInterestStrategy strategy =
                new DailyCompoundingInterestStrategy();

        double result = strategy.calculate(1000, 0.0, 30);

        assertEquals(1000, result);
    }

    // ⚠️ EDGE CASE: PAYMENT GREATER THAN BALANCE
    @Test
    void shouldNotAllowNegativeBalance() {
        FixedPaymentStrategy strategy = new FixedPaymentStrategy(5000);

        double payment = strategy.calculatePayment(1000);

        assertEquals(1000, payment);
    }

    // ⚠️ EDGE CASE: EMPTY ACCOUNT
    @Test
    void shouldHandleEmptyAccount() {
        Account emptyAccount = new Account();

        List<DailyBalance> results = service.calculate(emptyAccount);

        assertNotNull(results);
    }
}