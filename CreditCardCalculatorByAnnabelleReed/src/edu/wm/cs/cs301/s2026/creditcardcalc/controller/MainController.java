package edu.wm.cs.cs301.s2026.creditcardcalc.controller;

import edu.wm.cs.cs301.s2026.creditcardcalc.command.Command;
import edu.wm.cs.cs301.s2026.creditcardcalc.command.CommandException;
import edu.wm.cs.cs301.s2026.creditcardcalc.command.LoadCSVCommand;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.repository.AccountRepository;
import edu.wm.cs.cs301.s2026.creditcardcalc.state.ApplicationStateContext;

import javax.swing.*;
import java.io.File;
import java.util.Objects;

/**
 * Handles top-level UI actions: file loading, error display, and
 * delegating commands to the appropriate service layer.
 *
 * <p>This controller owns the {@link ApplicationStateContext} and updates it
 * after each significant action so that views can enable/disable controls
 * accordingly.
 *
 * <p>Design Pattern: MVC Controller
 */
public class MainController {

    private final AccountRepository      repository;
    private final ApplicationStateContext stateContext;
    private final SimulationController   simulationController;

    /** The currently loaded account; null until a CSV is loaded. */
    private Account currentAccount;

    /**
     * @param repository           used by {@link LoadCSVCommand} to parse files
     * @param stateContext         tracks and transitions the application state
     * @param simulationController delegate for running and comparing simulations
     */
    public MainController(AccountRepository repository,
                           ApplicationStateContext stateContext,
                           SimulationController simulationController) {
        this.repository           = Objects.requireNonNull(repository);
        this.stateContext         = Objects.requireNonNull(stateContext);
        this.simulationController = Objects.requireNonNull(simulationController);
    }

    // ─── Public action handlers (called by view button listeners) ────────────

    /**
     * Invoked when the user clicks "Open CSV".
     * Shows a file chooser, builds a {@link LoadCSVCommand}, and executes it.
     *
     * @param parentComponent the Swing parent for the file chooser dialog
     */
    public void onLoadCSV(java.awt.Component parentComponent) {
        if (!stateContext.canLoadData()) {
            showError(parentComponent, "Cannot load data while a simulation is running.");
            return;
        }

        JFileChooser chooser = new JFileChooser();
        chooser.setFileFilter(new javax.swing.filechooser.FileNameExtensionFilter(
                "CSV Files (*.csv)", "csv"));
        int result = chooser.showOpenDialog(parentComponent);

        if (result != JFileChooser.APPROVE_OPTION) return;

        File selectedFile = chooser.getSelectedFile();
        Command loadCommand = new LoadCSVCommand(selectedFile, repository, account -> {
            this.currentAccount = account;
            stateContext.transitionToDataLoaded();
            stateContext.transitionToConfigured();
            simulationController.setAccount(account);
            showLoadSummary(parentComponent, account);
            updateStatusBar();
        });

        executeCommand(loadCommand, parentComponent);
    }

    /**
     * Executes any {@link Command}, catching {@link CommandException} and
     * displaying the error message to the user.
     *
     * @param command         the command to run
     * @param parentComponent Swing parent for error dialogs
     */
    public void executeCommand(Command command, java.awt.Component parentComponent) {
        try {
            command.execute();
        } catch (CommandException e) {
            showError(parentComponent, e.getMessage());
        }
    }

    /** @return the currently loaded account, or null if none has been loaded */
    public Account getCurrentAccount() {
        return currentAccount;
    }

    /** @return the application state context for view binding */
    public ApplicationStateContext getStateContext() {
        return stateContext;
    }

    // ─── Private helpers ─────────────────────────────────────────────────────

    private void showError(java.awt.Component parent, String message) {
        JOptionPane.showMessageDialog(parent, message, "Error", JOptionPane.ERROR_MESSAGE);
    }
        
    /**
     * Step 4 (Use Case): after a successful CSV parse, confirm to the user:
     * number of records, total purchases, total payments, and date range.
     */
    private void showLoadSummary(java.awt.Component parent,
                                  edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account account) {
        java.math.BigDecimal totalPurchases = java.math.BigDecimal.ZERO;
        java.math.BigDecimal totalPayments  = java.math.BigDecimal.ZERO;
        java.time.LocalDate  earliest       = null;
        java.time.LocalDate  latest         = null;
        int recordCount = 0;

        for (edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction t
                : account.getTransactions()) {
            recordCount++;
            if (t.getType() == edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction.Type.PAYMENT) {
                totalPayments = totalPayments.add(t.getAmount());
            } else {
                totalPurchases = totalPurchases.add(t.getAmount());
            }
            if (earliest == null || t.getDate().isBefore(earliest)) earliest = t.getDate();
            if (latest   == null || t.getDate().isAfter(latest))    latest   = t.getDate();
        }

        String message = String.format(
                "File loaded successfully!%n%n" +
                "  Records parsed:   %d%n" +
                "  Total purchases:  $%,.2f%n" +
                "  Total payments:   $%,.2f%n" +
                "  Date range:       %s  →  %s%n%n" +
                "Please review your configuration and click 'Run Simulation'.",
                recordCount,
                totalPurchases,
                totalPayments,
                earliest != null ? earliest : "N/A",
                latest   != null ? latest   : "N/A");

        JOptionPane.showMessageDialog(parent, message,
                "File Loaded", JOptionPane.INFORMATION_MESSAGE);
    }

    /**
     * Notifies any interested listeners that the state label has changed.
     * In a full application this would fire a PropertyChangeEvent; for
     * simplicity it is a no-op hook that subclasses or the bootstrap can override.
     */
    protected void updateStatusBar() {
        // Overridden in ApplicationBootstrap wiring to update the status label
    }
}