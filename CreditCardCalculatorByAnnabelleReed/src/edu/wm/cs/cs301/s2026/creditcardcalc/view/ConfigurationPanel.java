package edu.wm.cs.cs301.s2026.creditcardcalc.view;

import javax.swing.*;
import edu.wm.cs.cs301.s2026.creditcardcalc.controller.MainController;
import edu.wm.cs.cs301.s2026.creditcardcalc.command.Command;

public class ConfigurationPanel extends JPanel {

    private JTextField balanceField = new JTextField("1000");
    private JTextField aprField = new JTextField("0.2");
    private JTextField paymentField = new JTextField("50");

    public ConfigurationPanel(MainController controller,
                              Command runCommand) {

        setLayout(new BoxLayout(this, BoxLayout.Y_AXIS));

        add(new JLabel("Balance"));
        add(balanceField);

        add(new JLabel("APR"));
        add(aprField);

        add(new JLabel("Payment"));
        add(paymentField);

        JButton runButton = new JButton("Run Simulation");

        runButton.addActionListener(e ->
                controller.execute(runCommand));

        add(runButton);
    }

    public double getBalance() {
        return Double.parseDouble(balanceField.getText());
    }

    public double getApr() {
        return Double.parseDouble(aprField.getText());
    }

    public double getPayment() {
        return Double.parseDouble(paymentField.getText());
    }
}