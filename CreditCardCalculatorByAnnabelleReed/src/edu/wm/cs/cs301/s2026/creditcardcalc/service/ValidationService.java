package edu.wm.cs.cs301.s2026.creditcardcalc.service;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;
import edu.wm.cs.cs301.s2026.creditcardcalc.specification.ValidConfigurationSpecification;
import edu.wm.cs.cs301.s2026.creditcardcalc.specification.ValidTransactionSpecification;

import java.util.ArrayList;
import java.util.List;

/**
 * Validates CSV input and user-supplied configuration using
 * {@link edu.wm.cs.cs301.s2026.creditcardcalc.specification.Specification} objects.
 *
 * <p>All validation results are collected and returned together so the UI
 * can display every problem at once rather than failing on the first error.
 *
 * <p>Design Pattern: Service Object
 */
public class ValidationService {

    private final ValidTransactionSpecification transactionSpec;
    private final ValidConfigurationSpecification configSpec;

    /** Constructs a ValidationService with default specification instances. */
    public ValidationService() {
        this.transactionSpec = new ValidTransactionSpecification();
        this.configSpec      = new ValidConfigurationSpecification();
    }

    /**
     * Validates every transaction in the given account.
     *
     * @param account the account whose transactions should be validated
     * @return a list of human-readable error messages; empty if all pass
     */
    public List<String> validateAccount(Account account) {
        List<String> errors = new ArrayList<>();
        if (account == null) {
            errors.add("Account is null");
            return errors;
        }
        int lineNumber = 1;
        for (Transaction t : account.getTransactions()) {
            if (!transactionSpec.isSatisfiedBy(t)) {
                errors.add("Transaction " + lineNumber + ": "
                        + transactionSpec.failureReason(t));
            }
            lineNumber++;
        }
        return errors;
    }

    /**
     * Validates an {@link AccountConfiguration}.
     *
     * @param configuration the configuration to validate
     * @return a list of human-readable error messages; empty if valid
     */
    public List<String> validateConfiguration(AccountConfiguration configuration) {
        List<String> errors = new ArrayList<>();
        if (!configSpec.isSatisfiedBy(configuration)) {
            errors.add(configSpec.failureReason(configuration));
        }
        return errors;
    }

    /**
     * Convenience method: returns true if an account passes all validation rules.
     *
     * @param account the account to check
     * @return true if no errors found
     */
    public boolean isAccountValid(Account account) {
        return validateAccount(account).isEmpty();
    }

    /**
     * Convenience method: returns true if a configuration passes all validation rules.
     *
     * @param configuration the configuration to check
     * @return true if no errors found
     */
    public boolean isConfigurationValid(AccountConfiguration configuration) {
        return validateConfiguration(configuration).isEmpty();
    }
}