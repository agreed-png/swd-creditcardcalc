package edu.wm.cs.cs301.s2026.creditcardcalc.app;

import edu.wm.cs.cs301.s2026.creditcardcalc.controller.ChartController;
import edu.wm.cs.cs301.s2026.creditcardcalc.controller.MainController;
import edu.wm.cs.cs301.s2026.creditcardcalc.controller.SimulationController;
import edu.wm.cs.cs301.s2026.creditcardcalc.factory.StrategyFactory;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.account.AccountConfiguration;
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

/**
 * Composition root of the Credit Card Interest Calculator application.
 *
 * <p>This is the ONLY class allowed to call {@code new} on services,
 * controllers, and views. All other classes receive their dependencies
 * via constructor injection, keeping them testable and decoupled.
 *
 * <p>Account configuration constants are sourced from the Synchrony Bank
 * agreement and are not exposed to the user in the UI.
 *
 * <p>Design Patterns: Composition Root, Dependency Injection
 */
public class ApplicationBootstrap {

    // ── Synchrony Bank agreement constants ────────────────────────────────────
    // These are fixed per the agreement and are not user-configurable.
    private static final BigDecimal SYNCHRONY_MIN_PAYMENT_PERCENT = new BigDecimal("0.02");  // 2%
    private static final BigDecimal SYNCHRONY_MIN_PAYMENT_FLOOR   = new BigDecimal("25.00"); // $25
    private static final BigDecimal SYNCHRONY_CREDIT_LIMIT        = new BigDecimal("5000.00");
    private static final int        SYNCHRONY_BILLING_CYCLE_DAYS  = 30;

    /**
     * Application entry point.
     *
     * @param args command-line arguments (not used)
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(ApplicationBootstrap::bootstrap);
    }

    /**
     * Wires all components and starts the Swing UI.
     * Must be called on the Event Dispatch Thread.
     */
    private static void bootstrap() {

        // ── 1. Infrastructure ──────────────────────────────────────────────

        // Default config uses Synchrony agreement constants.
        // APR will be updated from the panel before each simulation run.
        AccountConfiguration defaultConfig = new AccountConfiguration(
                new BigDecimal("0.35"),              // 35% APR (Synchrony default)
                SYNCHRONY_BILLING_CYCLE_DAYS,
                SYNCHRONY_MIN_PAYMENT_PERCENT,
                SYNCHRONY_MIN_PAYMENT_FLOOR,
                SYNCHRONY_CREDIT_LIMIT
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

        // Menu: Open CSV
        mainFrame.addOpenCsvListener(e -> mainController.onLoadCSV(mainFrame));

        // Menu: Exit
        mainFrame.addExitListener(e -> System.exit(0));

        // Run Simulation button
        configPanel.getRunButton().addActionListener(e -> {
            if (!stateContext.canRunSimulation()) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Please load a CSV file first.",
                        "No Data", JOptionPane.WARNING_MESSAGE);
                return;
            }

            // Rebuild AccountConfiguration from current APR in the panel.
            // All other values come from the Synchrony agreement constants.
            try {
                AccountConfiguration cfg = buildConfigFromPanel(configPanel);
                if (mainController.getCurrentAccount() != null) {
                    mainController.getCurrentAccount().setConfiguration(cfg);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Invalid APR value: " + ex.getMessage(),
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            chartController.setCompareMode(false);

            // Interest is always daily compounding per the Synchrony agreement
            simulationController.onRunSimulation(
                    configPanel.getSelectedPaymentStrategy(),
                    InterestStrategyType.DAILY_COMPOUNDING,
                    configPanel.getFixedAmount(),
                    configPanel.getStartDate(),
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
                if (mainController.getCurrentAccount() != null) {
                    mainController.getCurrentAccount().setConfiguration(cfg);
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(mainFrame,
                        "Invalid APR value: " + ex.getMessage(),
                        "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            chartController.setCompareMode(true);
            simulationController.onCompareStrategies(
                    java.util.Arrays.asList(
                            edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategyType.values()),
                    InterestStrategyType.DAILY_COMPOUNDING,
                    configPanel.getStartDate(),
                    configPanel.getEndDate(),
                    mainFrame);
        });

        // Status bar polling
        new javax.swing.Timer(500,
                ev -> mainFrame.setStatus(stateContext.getStatusLabel())).start();

        // ── 7. Show window ─────────────────────────────────────────────────

        mainFrame.setVisible(true);
    }

    /**
     * Builds an {@link AccountConfiguration} from the panel's APR field,
     * using Synchrony agreement constants for all other values.
     *
     * @param panel the configuration panel
     * @return a populated AccountConfiguration
     * @throws NumberFormatException if the APR field is malformed
     */
    private static AccountConfiguration buildConfigFromPanel(ConfigurationPanel panel) {
        return new AccountConfiguration(
                panel.getApr(),
                SYNCHRONY_BILLING_CYCLE_DAYS,
                SYNCHRONY_MIN_PAYMENT_PERCENT,
                SYNCHRONY_MIN_PAYMENT_FLOOR,
                SYNCHRONY_CREDIT_LIMIT
        );
    }
}