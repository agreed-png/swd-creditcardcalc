package edu.wm.cs.cs301.s2026.creditcardcalc.command;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.repository.AccountRepository;
import edu.wm.cs.cs301.s2026.creditcardcalc.repository.RepositoryException;

import java.io.File;
import java.util.Objects;
import java.util.function.Consumer;

/**
 * Command that loads an {@link Account} from a CSV file via the
 * {@link AccountRepository} and delivers it to a callback.
 *
 * <p>The callback pattern keeps this command decoupled from any specific
 * controller field — the controller simply passes {@code this::setAccount}
 * as the consumer.
 *
 * <p>Design Pattern: Command
 */
public class LoadCSVCommand implements Command {

    private final File           sourceFile;
    private final AccountRepository repository;
    private final Consumer<Account> onSuccess;

    /**
     * @param sourceFile  the CSV file to load; must not be null
     * @param repository  the repository used to parse the file
     * @param onSuccess   callback invoked with the loaded Account on success
     */
    public LoadCSVCommand(File sourceFile,
                          AccountRepository repository,
                          Consumer<Account> onSuccess) {
        this.sourceFile = Objects.requireNonNull(sourceFile, "sourceFile must not be null");
        this.repository = Objects.requireNonNull(repository, "repository must not be null");
        this.onSuccess  = Objects.requireNonNull(onSuccess,  "onSuccess must not be null");
    }

    @Override
    public void execute() throws CommandException {
        if (!sourceFile.exists()) {
            throw new CommandException("File not found: " + sourceFile.getAbsolutePath());
        }
        if (!repository.supports(sourceFile)) {
            throw new CommandException("Unsupported file format: " + sourceFile.getName()
                    + ". Please select a .csv file.");
        }
        try {
            Account account = repository.load(sourceFile);
            onSuccess.accept(account);
        } catch (RepositoryException e) {
            throw new CommandException("Failed to load CSV: " + e.getMessage(), e);
        }
    }

    @Override
    public String getDescription() {
        return "Load CSV: " + sourceFile.getName();
    }
}