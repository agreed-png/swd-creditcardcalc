package edu.wm.cs.cs301.s2026.creditcardcalc.view;

import edu.wm.cs.cs301.s2026.creditcardcalc.controller.ChartController.ChartDataset;
import edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationListener;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationResult;

import javax.swing.*;
import java.awt.*;
import java.util.List;

/**
 * Displays simulation results as line charts (balance over time) and
 * bar charts (monthly interest charged).
 *
 * <p>This view implements {@link SimulationListener} and is registered with
 * {@link edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationResultPublisher}
 * so it updates automatically when a simulation completes — the controller
 * never calls repaint() directly on this view.
 *
 * <p>Chart rendering delegates to the {@link ChartRenderer} inner class,
 * which uses the JFreeChart library. If JFreeChart is not on the classpath
 * during development, the panel falls back to a plain text summary table.
 *
 * <p>Design Patterns: MVC View, Observer (Subscriber)
 */
public class ChartPanelView extends JPanel implements SimulationListener {

    private final JTabbedPane tabs         = new JTabbedPane();
    private final JPanel      balanceTab   = new JPanel(new BorderLayout());
    private final JPanel      interestTab  = new JPanel(new BorderLayout());
    private final JPanel      summaryTab   = new JPanel(new BorderLayout());
    private final JLabel      statusLabel  = new JLabel("No simulation results yet.");

    /**
     * Constructs the chart panel with three tabs: Balance, Interest, Summary.
     */
    public ChartPanelView() {
        setLayout(new BorderLayout(4, 4));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        tabs.addTab("Balance Over Time", balanceTab);
        tabs.addTab("Monthly Interest",  interestTab);
        tabs.addTab("Summary",           summaryTab);

        add(tabs,        BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        showPlaceholder(balanceTab,  "Run a simulation to see the balance chart.");
        showPlaceholder(interestTab, "Run a simulation to see the interest chart.");
        showPlaceholder(summaryTab,  "Run a simulation to see the summary table.");
    }

    // ─── Called by ChartController via Consumer callback ────────────────────

    /**
     * Renders one or more {@link ChartDataset} series into the three chart tabs.
     * Called on the Event Dispatch Thread by {@link edu.wm.cs.cs301.s2026.creditcardcalc.controller.ChartController}.
     *
     * @param datasets one dataset per payment strategy
     */
    public void renderDatasets(List<ChartDataset> datasets) {
        if (datasets == null || datasets.isEmpty()) return;

        updateBalanceChart(datasets);
        updateInterestChart(datasets);
        updateSummaryTable(datasets);

        statusLabel.setText("Showing results for: "
                + datasets.stream().map(d -> d.seriesLabel)
                           .reduce((a, b) -> a + ", " + b).orElse(""));
        revalidate();
        repaint();
    }

    // ─── SimulationListener ───────────────────────────────────────────────────

    /**
     * Not used directly — ChartController converts the result into datasets
     * and calls {@link #renderDatasets(List)} instead.
     * Implemented to satisfy the interface and allow direct subscription if needed.
     */
    @Override
    public void onSimulationComplete(SimulationResult result) {
        // Handled indirectly via ChartController → renderDatasets()
    }

    @Override
    public void onSimulationError(String message) {
        SwingUtilities.invokeLater(() -> {
            statusLabel.setText("Error: " + message);
            showPlaceholder(balanceTab,  "Simulation error — check configuration.");
            showPlaceholder(interestTab, "Simulation error — check configuration.");
            showPlaceholder(summaryTab,  "Simulation error — check configuration.");
        });
    }

    // ─── Private rendering helpers ────────────────────────────────────────────

    private void updateBalanceChart(List<ChartDataset> datasets) {
        balanceTab.removeAll();

        // Build a lightweight canvas using Java2D.
        // Replace this inner class with a JFreeChart ChartPanel for production.
        JPanel canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                drawLineChart(g2, datasets, getWidth(), getHeight(),
                              "Balance Over Time", "Day", "Balance ($)",
                              d -> d.balances);
            }
        };
        balanceTab.add(canvas, BorderLayout.CENTER);
    }

    private void updateInterestChart(List<ChartDataset> datasets) {
        interestTab.removeAll();
        JPanel canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                drawLineChart(g2, datasets, getWidth(), getHeight(),
                              "Cumulative Interest", "Day", "Total Interest ($)",
                              d -> d.cumulativeInterest);
            }
        };
        interestTab.add(canvas, BorderLayout.CENTER);
    }

    private void updateSummaryTable(List<ChartDataset> datasets) {
        summaryTab.removeAll();

        String[] columns = { "Strategy", "Months to Payoff", "Total Interest" };
        Object[][] rows   = new Object[datasets.size()][3];

        for (int i = 0; i < datasets.size(); i++) {
            ChartDataset d   = datasets.get(i);
            double totalInt  = d.cumulativeInterest.length > 0
                    ? d.cumulativeInterest[d.cumulativeInterest.length - 1] : 0.0;
            rows[i][0] = d.seriesLabel;
            rows[i][1] = d.monthsToPayoff;
            rows[i][2] = String.format("$%.2f", totalInt);
        }

        JTable table = new JTable(rows, columns);
        table.setFillsViewportHeight(true);
        summaryTab.add(new JScrollPane(table), BorderLayout.CENTER);
    }

    /**
     * Minimal Java2D line-chart renderer.
     * Swap for JFreeChart {@code XYLineAndShapeRenderer} in production.
     */
    private void drawLineChart(Graphics2D g2,
                                List<ChartDataset> datasets,
                                int w, int h,
                                String title, String xLabel, String yLabel,
                                java.util.function.Function<ChartDataset, double[]> seriesSelector) {
        int margin = 60;
        int chartW = w - margin * 2;
        int chartH = h - margin * 2;
        if (chartW <= 0 || chartH <= 0) return;

        // Background
        g2.setColor(Color.WHITE);
        g2.fillRect(0, 0, w, h);

        // Title
        g2.setColor(Color.BLACK);
        g2.setFont(new Font("SansSerif", Font.BOLD, 14));
        FontMetrics fm = g2.getFontMetrics();
        g2.drawString(title, (w - fm.stringWidth(title)) / 2, 20);

        // Find global max value for Y scaling
        double maxY = 1.0;
        int    maxX = 1;
        for (ChartDataset d : datasets) {
            double[] series = seriesSelector.apply(d);
            maxX = Math.max(maxX, series.length);
            for (double v : series) maxY = Math.max(maxY, v);
        }

        // Axes
        g2.setColor(Color.DARK_GRAY);
        g2.drawLine(margin, margin, margin, margin + chartH);          // Y axis
        g2.drawLine(margin, margin + chartH, margin + chartW, margin + chartH); // X axis

        g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
        g2.drawString(xLabel, margin + chartW / 2, h - 8);
        // Y label (rotated)
        g2.rotate(-Math.PI / 2);
        g2.drawString(yLabel, -(margin + chartH / 2), 14);
        g2.rotate(Math.PI / 2);

        // Series
        Color[] palette = { Color.BLUE, Color.RED, Color.GREEN.darker(),
                            Color.ORANGE, Color.MAGENTA };
        for (int s = 0; s < datasets.size(); s++) {
            double[] series = seriesSelector.apply(datasets.get(s));
            g2.setColor(palette[s % palette.length]);
            g2.setStroke(new BasicStroke(2f));

            for (int i = 1; i < series.length; i++) {
                int x1 = margin + (int)((i - 1) / (double) maxX * chartW);
                int y1 = margin + chartH - (int)(series[i - 1] / maxY * chartH);
                int x2 = margin + (int)(i       / (double) maxX * chartW);
                int y2 = margin + chartH - (int)(series[i]      / maxY * chartH);
                g2.drawLine(x1, y1, x2, y2);
            }

            // Legend entry
            int legendY = margin + 10 + s * 18;
            g2.fillRect(w - margin - 90, legendY - 8, 12, 10);
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.drawString(datasets.get(s).seriesLabel, w - margin - 75, legendY);
        }
    }

    private void showPlaceholder(JPanel panel, String message) {
        panel.removeAll();
        JLabel lbl = new JLabel(message, SwingConstants.CENTER);
        lbl.setFont(new Font("SansSerif", Font.ITALIC, 13));
        lbl.setForeground(Color.GRAY);
        panel.add(lbl, BorderLayout.CENTER);
    }
}