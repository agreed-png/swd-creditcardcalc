package edu.wm.cs.cs301.s2026.creditcardcalc.command;

/**
 * Checked exception thrown when a {@link Command} cannot complete its work.
 *
 * <p>Controllers catch this exception and display the message to the user
 * rather than allowing a raw runtime exception to propagate into the Swing
 * event-dispatch thread.
 */
public class CommandException extends Exception {

    /**
     * Constructs a CommandException with a descriptive message.
     *
     * @param message explanation of why the command failed
     */
    public CommandException(String message) {
        super(message);
    }

    /**
     * Constructs a CommandException wrapping a lower-level cause.
     *
     * @param message explanation of why the command failed
     * @param cause   the underlying exception
     */
    public CommandException(String message, Throwable cause) {
        super(message, cause);
    }
}