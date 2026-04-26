package edu.wm.cs.cs301.s2026.creditcardcalc.repository;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;

import java.io.File;

/**
 * Abstract data source for loading {@link Account} objects.
 *
 * <p>Decouples the rest of the application from any particular storage format.
 * Swap implementations (CSV, JSON, database) without touching service code.
 *
 * <p>Design Pattern: Repository
 */
public interface AccountRepository {

    /**
     * Loads an {@link Account} — including all its transactions — from the
     * given source file.
     *
     * @param source the file to read; must not be null and must exist
     * @return a fully populated Account
     * @throws RepositoryException if the file cannot be read or parsed
     */
    Account load(File source) throws RepositoryException;

    /**
     * Returns true if this repository implementation can handle the given file.
     * Used by a factory to pick the right repository at runtime.
     *
     * @param source the candidate file
     * @return true if this repository supports the file format
     */
    boolean supports(File source);
}