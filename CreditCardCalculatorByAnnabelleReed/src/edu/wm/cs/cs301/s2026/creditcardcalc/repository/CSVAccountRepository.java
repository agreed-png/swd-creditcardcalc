package edu.wm.cs.cs301.s2026.creditcardcalc.repository;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;

import java.io.BufferedReader;
import java.io.FileReader;
import java.math.BigDecimal;
import java.time.LocalDate;

public class CSVAccountRepository {

    public Account load(String path) throws Exception {

        Account account = new Account();

        try (BufferedReader br =
                     new BufferedReader(new FileReader(path))) {

            String line;
            br.readLine();

            while ((line = br.readLine()) != null) {

                String[] parts = line.split(",");

                account.addTransaction(
                        new Transaction(
                                LocalDate.parse(parts[0]),
                                parts[1],
                                new BigDecimal(parts[2])
                        ));
            }
        }

        return account;
    }
}