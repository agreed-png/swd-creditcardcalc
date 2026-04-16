package edu.wm.cs.cs301.s2026.creditcardcalc.repository;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;

/**
 * Abstract data source for accounts.
 *
 * Design Patterns:
 * - Repository
 */

public interface AccountRepository {

    Account load(String source);
    
    Account getAccount();
}