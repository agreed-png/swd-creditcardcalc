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
 * <p>Per the Product Requirements Document, the user inputs:
 * <ul>
 *   <li>APR</li>
 *   <li>Payment strategy selection</li>
 *   <li>Fixed amount (when Fixed strategy is selected)</li>
 *   <li>Simulation date range</li>
 * </ul>
 *
 * <p>Minimum payment rules are defined by the Synchrony bank agreement and
 * are hardcoded internally — they are not exposed to the user.
 * Interest calculation always uses daily compounding per the agreement.
 *
 * <p>Design Pattern: MVC View
 */
public class ConfigurationPanel extends JPanel {

    // ─── Input fields ─────────────────────────────────────────────────────────
    private final JTextField aprField         = new JTextField("0.35", 8);
    private final JTextField fixedAmountField = new JTextField("", 8);
    private final JTextField startDateField   = new JTextField("2025-01-01", 10);
    private final JTextField endDateField     = new JTextField("2029-01-01", 10);

    private final JComboBox<PaymentStrategyType> paymentStrategyBox =
            new JComboBox<>(PaymentStrategyType.values());

    private final JButton runButton     = new JButton("Run Simulation");
    private final JButton compareButton = new JButton("Compare All Strategies");

    /**
     * Builds the configuration panel with labelled input rows and action buttons.
     */
    public ConfigurationPanel() {
        setLayout(new BorderLayout(8, 8));
        setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));

        add(buildAccountSection(),    BorderLayout.NORTH);
        add(buildSimulationSection(), BorderLayout.CENTER);
        add(buildButtonPanel(),       BorderLayout.SOUTH);

        // Show/hide fixed amount field based on selected payment strategy
        paymentStrategyBox.addActionListener(e -> updateFixedAmountVisibility());
        updateFixedAmountVisibility();
    }

    // ─── Typed getters for controller use ─────────────────────────────────────

    /**
     * @return the APR entered by the user as a decimal (e.g., 0.35 for 35%)
     * @throws NumberFormatException if the field is not a valid decimal
     */
    public BigDecimal getApr() {
        return new BigDecimal(aprField.getText().trim());
    }

    /**
     * @return fixed monthly payment amount (only relevant for FIXED_AMOUNT strategy)
     * @throws NumberFormatException if the field is not a valid decimal
     */
    public BigDecimal getFixedAmount() {
        String text = fixedAmountField.getText().trim();
        if (text.isEmpty()) return BigDecimal.ZERO;
        return new BigDecimal(text);
    }

    /**
     * @return simulation start date
     * @throws DateTimeParseException if the field is not in yyyy-MM-dd format
     */
    public LocalDate getStartDate() {
        return LocalDate.parse(startDateField.getText().trim());
    }

    /**
     * @return simulation end date
     * @throws DateTimeParseException if the field is not in yyyy-MM-dd format
     */
    public LocalDate getEndDate() {
        return LocalDate.parse(endDateField.getText().trim());
    }

    /** @return the payment strategy type currently selected in the dropdown */
    public PaymentStrategyType getSelectedPaymentStrategy() {
        return (PaymentStrategyType) paymentStrategyBox.getSelectedItem();
    }

    /** @return the Run Simulation button (for attaching action listeners) */
    public JButton getRunButton()     { return runButton; }

    /** @return the Compare All Strategies button */
    public JButton getCompareButton() { return compareButton; }

    // ─── Enable / disable based on application state ──────────────────────────

    /**
     * Enables or disables all interactive controls.
     *
     * @param enabled true to enable input; false to freeze the panel
     */
    public void setInputEnabled(boolean enabled) {
        aprField.setEnabled(enabled);
        fixedAmountField.setEnabled(enabled && getSelectedPaymentStrategy() == PaymentStrategyType.FIXED_AMOUNT);
        startDateField.setEnabled(enabled);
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

        return panel;
    }

    private JPanel buildSimulationSection() {
        JPanel panel = new JPanel(new GridLayout(0, 2, 4, 4));
        panel.setBorder(new TitledBorder("Simulation Parameters"));

        panel.add(new JLabel("Payment strategy:"));
        panel.add(paymentStrategyBox);

        panel.add(new JLabel("Fixed amount ($):"));
        panel.add(fixedAmountField);

        panel.add(new JLabel("Start date (yyyy-MM-dd):"));
        panel.add(startDateField);

        panel.add(new JLabel("End date (yyyy-MM-dd):"));
        panel.add(endDateField);

        return panel;
    }

    private JPanel buildButtonPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        panel.add(compareButton);
        panel.add(runButton);
        return panel;
    }

    private void updateFixedAmountVisibility() {
        boolean isFixed = getSelectedPaymentStrategy() == PaymentStrategyType.FIXED_AMOUNT;
        fixedAmountField.setEnabled(isFixed);
        if (!isFixed) fixedAmountField.setText("");
    }
}