package edu.wm.cs.cs301.s2026.creditcardcalc.command;

/**
 * Represents an executable, self-contained user action.
 *
 * <p>Commands decouple UI event sources (buttons, menu items) from the
 * business logic that handles them. Each concrete command knows exactly
 * what service to call and what data it needs.
 *
 * <p>Benefits:
 * <ul>
 *   <li>UI components hold only a reference to a {@code Command}, not to services.</li>
 *   <li>Commands can be queued, logged, retried, or extended to support undo.</li>
 *   <li>Commands are independently unit-testable.</li>
 * </ul>
 *
 * <p>Design Pattern: Command
 */
public interface Command {

    /**
     * Executes the command.
     * Implementations should throw {@link CommandException} on failure
     * so the controller can display a meaningful error.
     *
     * @throws CommandException if the command cannot complete
     */
    void execute() throws CommandException;

    /**
     * Returns a short human-readable description used for logging and undo history.
     *
     * @return command description
     */
    String getDescription();
}