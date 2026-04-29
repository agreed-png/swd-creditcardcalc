package edu.wm.cs.cs301.s2026.creditcardcalc.view;

import edu.wm.cs.cs301.s2026.creditcardcalc.strategy.payment.PaymentStrategyType;

import javax.swing.*;
import javax.swing.border.TitledBorder;
import java.awt.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.format.DateTimeParseException;

/**
 * Swing panel that collects all user-configurable simulation parameters.
 *
 * <p>Per the Use Case Description, the user inputs:
 * <ul>
 *   <li>APR</li>
 *   <li>Billing cycle start date</li>
 *   <li>Due date (day of month)</li>
 *   <li>Grace period in days (optional)</li>
 *   <li>Minimum payment rule (percentage of balance)</li>
 *   <li>Starting balance (optional)</li>
 *   <li>Payment strategy selection</li>
 *   <li>Fixed amount (when Fixed strategy is selected)</li>
 * </ul>
 *
 * <p>Design Pattern: MVC View
 */
public class ConfigurationPanel extends JPanel {

    // ─── Account Configuration fields ─────────────────────────────────────────
    private final JTextField aprField              = new JTextField("0.35", 8);
    private final JTextField billingStartDateField = new JTextField("2025-01-01", 10);
    private final JTextField dueDayField           = new JTextField("20", 5);
    private final JTextField gracePeriodField      = new JTextField("25", 5);
    private final JTextField minPaymentPctField    = new JTextField("0.035", 5);
    private final JTextField startingBalanceField  = new JTextField("", 8);

    // ─── Simulation Parameter fields ──────────────────────────────────────────
    private final JTextField fixedAmountField = new JTextField("", 8);
    private final JTextField endDateField     = new JTextField("2029-01-01", 10);

    private final JComboBox<PaymentStrategyType> paymentStrategyBox =
            new JComboBox<>(PaymentStrategyType.values());

    private final JButton runButton        = new JButton("Run Simulation");
    private final JButton compareButton    = new JButton("Compare All Strategies");
    private final JButton historicalButton = new JButton("View Historical");

    /**
     * Builds the configuration panel with labelled input rows and action buttons.
     */
    public ConfigurationPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        // Stack the two input sections tightly in NORTH so they don't stretch.
        // Putting them in CENTER causes GridLayout rows to expand to fill all space.
        JPanel inputStack = new JPanel();
        inputStack.setLayout(new BoxLayout(inputStack, BoxLayout.PAGE_AXIS));
        inputStack.add(buildAccountSection());
        inputStack.add(Box.createVerticalStrut(6));
        inputStack.add(buildSimulationSection());

        add(inputStack,         BorderLayout.NORTH);
        add(buildButtonPanel(), BorderLayout.SOUTH);

        paymentStrategyBox.addActionListener(e -> updateFixedAmountVisibility());
        updateFixedAmountVisibility();
    }

    // ─── Typed getters for controller use ─────────────────────────────────────

    /**
     * @return the APR as a decimal (e.g., 0.35 for 35%)
     * @throws NumberFormatException if the field is not a valid decimal
     */
    public BigDecimal getApr() {
        return new BigDecimal(aprField.getText().trim());
    }

    /**
     * @return the billing cycle start date
     * @throws DateTimeParseException if not in yyyy-MM-dd format
     */
    public LocalDate getBillingCycleStartDate() {
        return LocalDate.parse(billingStartDateField.getText().trim());
    }

    /**
     * @return the due date day-of-month (e.g., 20 means the 20th of each month)
     * @throws NumberFormatException if the field is not a valid integer
     */
    public int getDueDayOfMonth() {
        return Integer.parseInt(dueDayField.getText().trim());
    }

    /**
     * @return the grace period in days; 0 if the field is left blank
     */
    public int getGracePeriodDays() {
        String text = gracePeriodField.getText().trim();
        if (text.isEmpty()) return 0;
        return Integer.parseInt(text);
    }

    /**
     * @return minimum payment as a decimal fraction (e.g., 0.02 for 2%)
     * @throws NumberFormatException if the field is not a valid decimal
     */
    public BigDecimal getMinimumPaymentPercent() {
        return new BigDecimal(minPaymentPctField.getText().trim());
    }

    /**
     * @return the optional starting balance; BigDecimal.ZERO if left blank
     */
    public BigDecimal getStartingBalance() {
        String text = startingBalanceField.getText().trim();
        if (text.isEmpty()) return BigDecimal.ZERO;
        return new BigDecimal(text);
    }

    /**
     * @return simulation end date
     * @throws DateTimeParseException if not in yyyy-MM-dd format
     */
    public LocalDate getEndDate() {
        return LocalDate.parse(endDateField.getText().trim());
    }

    /**
     * @return fixed monthly payment amount (only relevant for FIXED_AMOUNT strategy)
     */
    public BigDecimal getFixedAmount() {
        String text = fixedAmountField.getText().trim();
        if (text.isEmpty()) return BigDecimal.ZERO;
        return new BigDecimal(text);
    }

    /** @return the payment strategy type currently selected in the dropdown */
    public PaymentStrategyType getSelectedPaymentStrategy() {
        return (PaymentStrategyType) paymentStrategyBox.getSelectedItem();
    }

    /** @return the Run Simulation button */
    public JButton getRunButton()        { return runButton; }

    /** @return the Compare All Strategies button */
    public JButton getCompareButton()    { return compareButton; }

    /** @return the View Historical button */
    public JButton getHistoricalButton() { return historicalButton; }

    // ─── Enable / disable ─────────────────────────────────────────────────────

    public void setInputEnabled(boolean enabled) {
        aprField.setEnabled(enabled);
        billingStartDateField.setEnabled(enabled);
        dueDayField.setEnabled(enabled);
        gracePeriodField.setEnabled(enabled);
        minPaymentPctField.setEnabled(enabled);
        startingBalanceField.setEnabled(enabled);
        fixedAmountField.setEnabled(enabled && getSelectedPaymentStrategy() == PaymentStrategyType.FIXED_AMOUNT);
        endDateField.setEnabled(enabled);
        paymentStrategyBox.setEnabled(enabled);
        runButton.setEnabled(enabled);
        compareButton.setEnabled(enabled);
    }

    // ─── Layout helpers ───────────────────────────────────────────────────────

    private JPanel buildAccountSection() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 4, 4));
        panel.setBorder(new TitledBorder("Account Configuration"));

        panel.add(new JLabel("APR (e.g. 0.35 = 35%):"));
        panel.add(aprField);

        panel.add(new JLabel("Billing cycle start date (yyyy-MM-dd):"));
        panel.add(billingStartDateField);

        panel.add(new JLabel("Due date (day of month, e.g. 20):"));
        panel.add(dueDayField);

        panel.add(new JLabel("Grace period (days, optional):"));
        panel.add(gracePeriodField);

        panel.add(new JLabel("Min. payment % (e.g. 0.035 = 3.5%):"));
        panel.add(minPaymentPctField);

        panel.add(new JLabel("Starting balance (optional, $):"));
        panel.add(startingBalanceField);

        return panel;
    }

    private JPanel buildSimulationSection() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 4, 4));
        panel.setBorder(new TitledBorder("Simulation Parameters"));

        panel.add(new JLabel("Payment strategy:"));
        panel.add(paymentStrategyBox);

        panel.add(new JLabel("Fixed amount ($):"));
        panel.add(fixedAmountField);

        panel.add(new JLabel("End date (yyyy-MM-dd):"));
        panel.add(endDateField);

        return panel;
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 8, 0));

        // Historical group — replays CSV transactions exactly as they occurred
        JPanel historicalGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        historicalGroup.setBorder(new TitledBorder("Historical"));
        historicalGroup.add(historicalButton);

        // What-If group — applies a payment strategy to project future outcomes
        JPanel whatIfGroup = new JPanel(new FlowLayout(FlowLayout.LEFT, 4, 2));
        whatIfGroup.setBorder(new TitledBorder("What-If"));
        whatIfGroup.add(compareButton);
        whatIfGroup.add(runButton);

        panel.add(historicalGroup);
        panel.add(whatIfGroup);
        return panel;
    }

    private void updateFixedAmountVisibility() {
        boolean isFixed = getSelectedPaymentStrategy() == PaymentStrategyType.FIXED_AMOUNT;
        fixedAmountField.setEnabled(isFixed);
        if (!isFixed) fixedAmountField.setText("");
    }
}