package edu.wm.cs.cs301.s2026.creditcardcalc.view;

import javax.swing.JFrame;
import java.awt.BorderLayout;

/**
 * Primary application window hosting all views.
 *
 * Design Patterns:
 * - MVC View
 */
public class MainFrame extends JFrame {

    public MainFrame(
            ConfigurationPanel configurationPanel,
            ChartPanelView chartPanel) {

        setTitle("Credit Card Interest Calculator");
        setSize(900, 600);
        setLocationRelativeTo(null);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        setLayout(new BorderLayout());

        add(configurationPanel, BorderLayout.NORTH);
        add(chartPanel, BorderLayout.CENTER);
    }
}