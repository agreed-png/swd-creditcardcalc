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

        // View Historical button — replays the CSV exactly as-is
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
                if (account != null) account.setConfiguration(cfg);
            } catch (NumberFormatException | java.time.format.DateTimeParseException ex) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Invalid input: " + ex.getMessage(),
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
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
     * Injects a synthetic opening-balance transaction if the user entered a
     * starting balance in the panel AND the CSV does not already have one.
     *
     * @param account the loaded account
     * @param panel   the configuration panel
     */
    private static void injectStartingBalance(Account account, ConfigurationPanel panel) {
        BigDecimal startingBalance = panel.getStartingBalance();
        if (startingBalance.compareTo(BigDecimal.ZERO) <= 0) return;

        boolean alreadyHasBalance = account.getTransactions().stream()
                .anyMatch(t -> t.getCategory().equalsIgnoreCase("Balance"));

        if (!alreadyHasBalance) {
            LocalDate startDate = panel.getBillingCycleStartDate();
            account.addTransaction(new Transaction(
                    startDate,
                    "Balance",
                    startingBalance,
                    Transaction.Type.PURCHASE,
                    "Opening balance"
            ));
        }
    }
}