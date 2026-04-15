package edu.wm.cs.cs301.s2026.creditcardcalc.view;

import javax.swing.JPanel;

/**
 * Displays simulation visualizations.
 *
 * Design Patterns:
 * - Observer Subscriber
 */

public class ChartPanelView extends JPanel {

    public void updateChart() {
        repaint();
    }
}