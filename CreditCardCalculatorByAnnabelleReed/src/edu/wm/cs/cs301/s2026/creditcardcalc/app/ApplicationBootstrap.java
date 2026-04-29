package edu.wm.cs.cs301.s2026.creditcardcalc.app;

import edu.wm.cs.cs301.s2026.creditcardcalc.controller.ChartController;
import edu.wm.cs.cs301.s2026.creditcardcalc.controller.MainController;
import edu.wm.cs.cs301.s2026.creditcardcalc.controller.SimulationController;
import edu.wm.cs.cs301.s2026.creditcardcalc.factory.StrategyFactory;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.Account;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.transaction.Transaction;
import edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationResultPublisher;
import edu.wm.cs.cs301.s2026.creditcardcalc.repository.CSVAccountRepository;
import edu.wm.cs.cs301.s2026.creditcardcalc.service.SimulationService;
import edu.wm.cs.cs301.s2026.creditcardcalc.state.ApplicationStateContext;
import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.interest.InterestStrategyType;
import edu.wm.cs.cs301.s2026.creditcardcalc.view.ChartPanelView;
import edu.wm.cs.cs301.s2026.creditcardcalc.view.ConfigurationPanel;
import edu.wm.cs.cs301.s2026.creditcardcalc.view.MainFrame;

import javax.swing.*;
import java.math.BigDecimal;
import java.time.LocalDate;

/**
 * Composition root of the Credit Card Interest Calculator application.
 *
 * <p>This is the ONLY class allowed to call {@code new} on services,
 * controllers, and views. All other classes receive their dependencies
 * via constructor injection.
 *
 * <p>Design Patterns: Composition Root, Dependency Injection
 */
public class ApplicationBootstrap {

    // ── Synchrony Bank agreement constants ────────────────────────────────────
    private static final BigDecimal SYNCHRONY_MIN_PAYMENT_FLOOR = new BigDecimal("30.00");
    private static final BigDecimal SYNCHRONY_CREDIT_LIMIT      = new BigDecimal("5000.00");

    public static void main(String[] args) {
        SwingUtilities.invokeLater(ApplicationBootstrap::bootstrap);
    }

    private static void bootstrap() {

        // ── 1. Infrastructure ──────────────────────────────────────────────

        AccountConfiguration defaultConfig = new AccountConfiguration(
                new BigDecimal("0.35"),
                30,
                new BigDecimal("0.035"), // this needs to be the user input
                SYNCHRONY_MIN_PAYMENT_FLOOR,
                SYNCHRONY_CREDIT_LIMIT,
                25,   // default grace period days
                20    // default due day of month
        );

        CSVAccountRepository      repository = new CSVAccountRepository(defaultConfig);
        SimulationResultPublisher publisher  = new SimulationResultPublisher();

        // ── 2. Services ────────────────────────────────────────────────────

        SimulationService simulationService = new SimulationService(publisher);
        StrategyFactory   strategyFactory   = new StrategyFactory();

        // ── 3. State management ────────────────────────────────────────────

        ApplicationStateContext stateContext = new ApplicationStateContext();

        // ── 4. Controllers ─────────────────────────────────────────────────

        SimulationController simulationController = new SimulationController(
                simulationService, publisher, strategyFactory, stateContext);

        MainController mainController = new MainController(
                repository, stateContext, simulationController);

        // ── 5. Views ───────────────────────────────────────────────────────

        ConfigurationPanel configPanel = new ConfigurationPanel();
        ChartPanelView     chartPanel  = new ChartPanelView();

        ChartController chartController = new ChartController(
                publisher,
                datasets -> chartPanel.renderDatasets(datasets));

        publisher.addListener(chartPanel);

        MainFrame mainFrame = new MainFrame(configPanel, chartPanel);

        // ── 6. Connect listeners ───────────────────────────────────────────

        mainFrame.addOpenCsvListener(e -> mainController.onLoadCSV(mainFrame));
        mainFrame.addExitListener(e -> System.exit(0));

        // "Confirm & Proceed" button — Step 6 of the Use Case.
        // Shows a confirmation dialog summarising the loaded CSV data and the
        // current configuration, then runs the historical simulation (Step 7).
        configPanel.getHistoricalButton().addActionListener(e -> {
            if (!stateContext.canRunSimulation()) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Please load a CSV file first.",
                        "No Data", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                AccountConfiguration cfg = buildConfigFromPanel(configPanel);
                Account account = mainController.getCurrentAccount();
                if (account != null) {
                    account.setConfiguration(cfg);
                    injectStartingBalance(account, configPanel); // was missing for historical mode
                }
            } catch (NumberFormatException | java.time.format.DateTimeParseException ex) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Invalid input: " + ex.getMessage(),
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            // Step 6: confirm CSV data and configuration before computing
            String confirmMsg = buildStep6ConfirmationMessage(
                    mainController.getCurrentAccount(), configPanel);
            int choice = JOptionPane.showConfirmDialog(
                    mainFrame, confirmMsg,
                    "Step 6 – Confirm Data & Configuration",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.INFORMATION_MESSAGE);
            if (choice != JOptionPane.OK_OPTION) return;

            // Step 7: compute historical results
            chartController.setCompareMode(false);
            simulationController.onViewHistorical(
                    configPanel.getBillingCycleStartDate(),
                    configPanel.getEndDate(),
                    InterestStrategyType.DAILY_COMPOUNDING,
                    mainFrame);
        });

        // Run Simulation button
        configPanel.getRunButton().addActionListener(e -> {
            if (!stateContext.canRunSimulation()) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Please load a CSV file first.",
                        "No Data", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                AccountConfiguration cfg = buildConfigFromPanel(configPanel);
                Account account = mainController.getCurrentAccount();
                if (account != null) {
                    account.setConfiguration(cfg);
                    injectStartingBalance(account, configPanel);
                }
            } catch (NumberFormatException | java.time.format.DateTimeParseException ex) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Invalid input: " + ex.getMessage(),
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (configPanel.getSelectedPaymentStrategy()
                    == edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategyType.FIXED_AMOUNT
                    && configPanel.getFixedAmount().compareTo(java.math.BigDecimal.ZERO) <= 0) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Please enter a fixed payment amount greater than $0.",
                        "Input Required", JOptionPane.WARNING_MESSAGE);
                return;
            }
            
            chartController.setCompareMode(false);
            simulationController.onRunSimulation(
                    configPanel.getSelectedPaymentStrategy(),
                    InterestStrategyType.DAILY_COMPOUNDING,
                    configPanel.getFixedAmount(),
                    configPanel.getBillingCycleStartDate(),
                    configPanel.getEndDate(),
                    mainFrame);
        });

        // Compare All Strategies button
        configPanel.getCompareButton().addActionListener(e -> {
            if (!stateContext.canCompare()) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Please load a CSV file first.",
                        "No Data", JOptionPane.WARNING_MESSAGE);
                return;
            }
            try {
                AccountConfiguration cfg = buildConfigFromPanel(configPanel);
                Account account = mainController.getCurrentAccount();
                if (account != null) {
                    account.setConfiguration(cfg);
                    injectStartingBalance(account, configPanel);
                }
            } catch (NumberFormatException | java.time.format.DateTimeParseException ex) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Invalid input: " + ex.getMessage(),
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            chartController.setCompareMode(true);
            simulationController.onCompareStrategies(
                    java.util.Arrays.asList(
                            edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategyType.values()),
                    InterestStrategyType.DAILY_COMPOUNDING,
                    configPanel.getBillingCycleStartDate(),
                    configPanel.getEndDate(),
                    mainFrame,
                    chartController::flushPendingDatasets);  // Bug 1 fix: deliver datasets to chart
        });

        new javax.swing.Timer(500,
                ev -> mainFrame.setStatus(stateContext.getStatusLabel())).start();

        mainFrame.setVisible(true);
    }

    /**
     * Builds an {@link AccountConfiguration} from panel inputs.
     *
     * <p>The billing cycle length is the number of days in the billing start
     * month (e.g., January = 31 days). This is the correct interpretation —
     * the billing cycle is a full calendar month, not the days from the 1st
     * to the due date. The due date controls WHEN payment is collected within
     * the cycle, not how long the cycle is.
     *
     * @param panel the configuration panel
     * @return a populated AccountConfiguration
     */
    private static AccountConfiguration buildConfigFromPanel(ConfigurationPanel panel) {
        LocalDate cycleStart = panel.getBillingCycleStartDate();

        // Billing cycle = full calendar month length (e.g. Jan = 31, Feb = 28/29)
        int billingCycleDays = cycleStart.lengthOfMonth();

        return new AccountConfiguration(
                panel.getApr(),
                billingCycleDays,
                panel.getMinimumPaymentPercent(),
                SYNCHRONY_MIN_PAYMENT_FLOOR,
                SYNCHRONY_CREDIT_LIMIT,
                panel.getGracePeriodDays(),    // Bug 4 fix: was silently discarded before
                panel.getDueDayOfMonth()       // Bug 4 fix: was silently discarded before
        );
    }

    /**
     * Builds the Step 6 confirmation message shown before the historical simulation runs.
     *
     * <p>Displays a summary of both the loaded CSV data and the current configuration
     * so the user can verify everything is correct before proceeding to Step 7.
     *
     * @param account the loaded account (may be null if no CSV was loaded yet)
     * @param panel   the configuration panel
     * @return a formatted confirmation string for display in a dialog
     */
    private static String buildStep6ConfirmationMessage(Account account,
                                                         ConfigurationPanel panel) {
        StringBuilder sb = new StringBuilder();
        sb.append("Please confirm your CSV data and configuration before computing historical results.\n\n");

        if (account != null) {
            java.math.BigDecimal totalPurchases = java.math.BigDecimal.ZERO;
            java.math.BigDecimal totalPayments  = java.math.BigDecimal.ZERO;
            java.time.LocalDate  earliest       = null;
            java.time.LocalDate  latest         = null;
            int records = 0;

            for (Transaction t : account.getTransactions()) {
                records++;
                if (t.getType() == Transaction.Type.PAYMENT)
                    totalPayments  = totalPayments.add(t.getAmount());
                else
                    totalPurchases = totalPurchases.add(t.getAmount());
                if (earliest == null || t.getDate().isBefore(earliest)) earliest = t.getDate();
                if (latest   == null || t.getDate().isAfter(latest))    latest   = t.getDate();
            }

            sb.append("CSV Data:\n");
            sb.append(String.format("  Records parsed:    %d%n", records));
            sb.append(String.format("  Total purchases:   $%,.2f%n", totalPurchases));
            sb.append(String.format("  Total payments:    $%,.2f%n", totalPayments));
            sb.append(String.format("  Date range:        %s  →  %s%n%n",
                    earliest != null ? earliest : "N/A",
                    latest   != null ? latest   : "N/A"));
        }

        sb.append("Configuration:\n");
        sb.append(String.format("  APR:                  %.2f%%%n",
                panel.getApr().multiply(new java.math.BigDecimal("100")).doubleValue()));
        sb.append(String.format("  Billing cycle start:  %s%n", panel.getBillingCycleStartDate()));
        sb.append(String.format("  Due day of month:     %d%n", panel.getDueDayOfMonth()));
        sb.append(String.format("  Grace period:         %d days%n", panel.getGracePeriodDays()));
        sb.append(String.format("  Min. payment:         %.1f%%%n",
                panel.getMinimumPaymentPercent().multiply(new java.math.BigDecimal("100")).doubleValue()));
        java.math.BigDecimal startBal = panel.getStartingBalance();
        if (startBal.compareTo(java.math.BigDecimal.ZERO) > 0)
            sb.append(String.format("  Starting balance:     $%,.2f%n", startBal));
        sb.append(String.format("  Simulation end date:  %s%n%n", panel.getEndDate()));

        sb.append("Click OK to compute historical results.");
        return sb.toString();
    }

    /**
     * Injects a synthetic opening-balance transaction if the user entered a
     * starting balance in the panel AND the CSV does not already have one.
     *
     * @param account the loaded account
     * @param panel   the configuration panel
     */
    private static void injectStartingBalance(Account account, ConfigurationPanel panel) {
        account.replaceInjectedBalance(
                panel.getBillingCycleStartDate(),
                panel.getStartingBalance());
    }
}