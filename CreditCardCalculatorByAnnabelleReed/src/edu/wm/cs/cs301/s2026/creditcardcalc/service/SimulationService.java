package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.InterestCalculationStrategy;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

public class SimulationService {

    public List<DailyBalance> simulate(
            Account account,
            InterestCalculationStrategy strategy,
            BigDecimal apr) {

        List<DailyBalance> timeline = new ArrayList<>();

        BigDecimal balance = BigDecimal.ZERO;

        for (var t : account.getTransactions()) {
            balance = balance.add(t.getAmount());

            BigDecimal interest =
                    strategy.applyDailyInterest(balance, apr);

            timeline.add(
                    new DailyBalance(
                            LocalDate.now(),
                            balance,
                            interest));
        }

        return timeline;
    }
}