package edu.wm.cs.cs301.s2026.creditcardcalc.specification;

/**
 * Defines a single, composable validation or business rule.
 *
 * <p>Specifications can be combined with {@link #and(Specification)} and
 * {@link #or(Specification)} to build complex rules from simple ones.
 *
 * <p>Design Pattern: Specification
 *
 * @param <T> the type of object this specification evaluates
 */
public interface Specification<T> {

    /**
     * Returns true if the candidate satisfies this specification.
     *
     * @param candidate the object to test; must not be null
     * @return true if the rule is satisfied
     */
    boolean isSatisfiedBy(T candidate);

    /**
     * Returns a human-readable explanation of why a candidate failed.
     * Returns an empty string if the candidate satisfies this specification.
     *
     * @param candidate the object to describe
     * @return failure reason, or empty string on success
     */
    String failureReason(T candidate);

    /**
     * Combines this specification with another using logical AND.
     *
     * @param other the specification to AND with; must not be null
     * @return a new specification that requires both to be satisfied
     */
    default Specification<T> and(Specification<T> other) {
        return new Specification<T>() {
            @Override
            public boolean isSatisfiedBy(T candidate) {
                return Specification.this.isSatisfiedBy(candidate)
                        && other.isSatisfiedBy(candidate);
            }

            @Override
            public String failureReason(T candidate) {
                String left  = Specification.this.failureReason(candidate);
                String right = other.failureReason(candidate);
                if (!left.isEmpty() && !right.isEmpty()) return left + "; " + right;
                return left.isEmpty() ? right : left;
            }
        };
    }

    /**
     * Combines this specification with another using logical OR.
     *
     * @param other the specification to OR with; must not be null
     * @return a new specification satisfied when either rule passes
     */
    default Specification<T> or(Specification<T> other) {
        return new Specification<T>() {
            @Override
            public boolean isSatisfiedBy(T candidate) {
                return Specification.this.isSatisfiedBy(candidate)
                        || other.isSatisfiedBy(candidate);
            }

            @Override
            public String failureReason(T candidate) {
                if (isSatisfiedBy(candidate)) return "";
                return Specification.this.failureReason(candidate)
                        + " OR " + other.failureReason(candidate);
            }
        };
    }
}