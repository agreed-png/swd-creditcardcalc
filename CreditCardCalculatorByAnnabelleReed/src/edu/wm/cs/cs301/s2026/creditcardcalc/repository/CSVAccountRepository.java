package edu.wm.cs.cs301.s2026.creditcardcalc.repository;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;

/**
 * Loads account data from CSV files.
 *
 * Design Patterns:
 * - Repository Implementation
 */

public class CSVAccountRepository
        implements AccountRepository {

    @Override
    public Account load(String source) {
        System.out.println("Loading CSV: " + source);
        return new Account();
    }
}