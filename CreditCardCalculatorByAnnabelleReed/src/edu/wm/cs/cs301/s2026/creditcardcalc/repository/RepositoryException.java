package edu.wm.cs.cs301.s2026.creditcardcalc.repository;

/**
 * Checked exception thrown when an {@link AccountRepository} cannot load data.
 */
public class RepositoryException extends Exception {

    public RepositoryException(String message) {
        super(message);
    }

    public RepositoryException(String message, Throwable cause) {
        super(message, cause);
    }
}