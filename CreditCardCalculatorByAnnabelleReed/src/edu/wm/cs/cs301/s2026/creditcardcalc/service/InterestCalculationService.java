package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.time.*;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.InterestCalculationStrategy;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategy;

/**
 * Executes interest calculations across time.
 *
 * Responsibilities:
 * - Computes daily balances.
 * - Applies payment and interest strategies.
 *
 * Design Patterns:
 * - Domain Service
 */

public class InterestCalculationService {

    private final InterestCalculationStrategy interestStrategy;
    private final PaymentStrategy paymentStrategy;
    private Account a;
    

    public InterestCalculationService(
            InterestCalculationStrategy interestStrategy,
            PaymentStrategy paymentStrategy, Account account) {

        this.interestStrategy = interestStrategy;
        this.paymentStrategy = paymentStrategy;
        this.a = account;
    }

    public List<DailyBalance> calculate() {
    	
    	List<Transaction> transactions= a.getTransactions();

        List<DailyBalance> balances = new ArrayList<>();

        BigDecimal balance = BigDecimal.valueOf(1000);
        LocalDate startDate = LocalDate.of(2026, 1, 1);
        LocalDate endDate = LocalDate.of(2026, 1, 1);
        Period period = Period.between(endDate, startDate);

        for (Transaction t: transactions) {
        	
        	BigDecimal amount = t.getAmount();

            BigDecimal interest = interestStrategy.calculateInterest(balance);
            BigDecimal payment = paymentStrategy.calculatePayment(amount);

            balance = balance.add(interest).subtract(payment);

            balances.add(new DailyBalance(
                    t.getDate(),
                    balance,
                    interest
            ));

            startDate = startDate.plusDays(1);
        }

        return balances;
    }
}