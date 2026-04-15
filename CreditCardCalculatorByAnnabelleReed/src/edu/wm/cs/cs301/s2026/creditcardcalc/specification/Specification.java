package edu.wm.cs.cs301.s2026.creditcardcalc.specification;

/**
 * Defines validation rule.
 *
 * Design Patterns:
 * - Specification
 */

public interface Specification<T> {

    boolean isSatisfiedBy(T candidate);
}