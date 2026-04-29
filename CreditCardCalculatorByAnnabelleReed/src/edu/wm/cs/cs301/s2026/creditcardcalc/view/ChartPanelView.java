package edu.wm.cs.cs301.s2026.creditcardcalc.view;

import edu.wm.cs.cs301.s2026.creditcardcalc.controller.ChartController.ChartDataset;
import edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationListener;
import edu.wm.cs.cs301.s2026.creditcardcalc.model.simulation.SimulationResult;

import javax.swing.*;
import java.awt.*;
import java.util.Arrays;
import java.util.List;
import java.util.function.Function;

/**
 * Displays simulation results as line charts and a summary table.
 *
 * <p>Step 8 display:
 * <ul>
 *   <li>Balance tab — monthly closing balance (one point per statement cycle)</li>
 *   <li>Interest &amp; Payments tab — monthly interest and monthly payments overlaid</li>
 *   <li>Summary tab — Total purchases, Total payments, Total interest, Ending balance</li>
 * </ul>
 *
 * <p>Design Patterns: MVC View, Observer (Subscriber)
 */
public class ChartPanelView extends JPanel implements SimulationListener {

    private final JTabbedPane tabs         = new JTabbedPane();
    private final JPanel      balanceTab   = new JPanel(new BorderLayout());
    private final JPanel      interestTab  = new JPanel(new BorderLayout());
    private final JPanel      summaryTab   = new JPanel(new BorderLayout());
    private final JLabel      statusLabel  = new JLabel("No simulation results yet.");

    public ChartPanelView() {
        setLayout(new BorderLayout(4, 4));
        setBorder(BorderFactory.createEmptyBorder(4, 4, 4, 4));

        tabs.addTab("Balance Over Time",    balanceTab);
        tabs.addTab("Interest & Payments",  interestTab);
        tabs.addTab("Summary",              summaryTab);

        add(tabs,        BorderLayout.CENTER);
        add(statusLabel, BorderLayout.SOUTH);

        showPlaceholder(balanceTab,  "Run a simulation to see the balance chart.");
        showPlaceholder(interestTab, "Run a simulation to see the interest chart.");
        showPlaceholder(summaryTab,  "Run a simulation to see the summary table.");
    }

    // ─── Called by ChartController via Consumer callback ─────────────────────

    public void renderDatasets(List<ChartDataset> datasets) {
        if (datasets == null || datasets.isEmpty()) return;

        // Build a concise mode label used in chart titles and the status bar.
        // Single result  → use the strategy name directly (e.g. "Historical", "Full Payment")
        // Multiple results → "Compare: Strategy A, Strategy B, …"
        String modeLabel = datasets.size() == 1
                ? datasets.get(0).seriesLabel
                : "Compare: " + datasets.stream().map(d -> d.seriesLabel)
                                         .reduce((a, b) -> a + ", " + b).orElse("");

        updateBalanceChart(datasets, modeLabel);
        updateInterestChart(datasets, modeLabel);
        updateSummaryTable(datasets);

        statusLabel.setText("Showing: " + modeLabel);
        revalidate();
        repaint();
    }

    // ─── SimulationListener ───────────────────────────────────────────────────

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

    private void updateBalanceChart(List<ChartDataset> datasets, String modeLabel) {
        balanceTab.removeAll();
        String chartTitle = modeLabel + " – Monthly Closing Balance";
        JPanel canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);
                drawLineChart(g2, datasets, getWidth(), getHeight(),
                              chartTitle, "Month", "Balance ($)",
                              d -> d.monthlyBalances,
                              true, 0, -1);
            }
        };
        balanceTab.add(canvas, BorderLayout.CENTER);
    }

    private void updateInterestChart(List<ChartDataset> datasets, String modeLabel) {
        interestTab.removeAll();
        String chartTitle = modeLabel + " – Monthly Interest & Payments";
        JPanel canvas = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                Graphics2D g2 = (Graphics2D) g;
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,
                                    RenderingHints.VALUE_ANTIALIAS_ON);

                int w = getWidth();
                int h = getHeight();

                // Compute shared Y max so both series use the same scale
                double combinedMax = datasets.stream().mapToDouble(d -> {
                    double maxI = d.monthlyInterest.length > 0
                            ? Arrays.stream(d.monthlyInterest).max().orElse(0) : 0;
                    double maxP = d.monthlyPayments.length > 0
                            ? Arrays.stream(d.monthlyPayments).max().orElse(0) : 0;
                    return Math.max(maxI, maxP);
                }).max().orElse(1.0);

                // Draw interest lines (with background, axes, title)
                drawLineChart(g2, datasets, w, h,
                              chartTitle, "Month", "Amount ($)",
                              d -> d.monthlyInterest,
                              true, 0, combinedMax);

                // Overlay payment lines on the same axes (no background redraw)
                drawLineChart(g2, datasets, w, h,
                              chartTitle, "Month", "Amount ($)",
                              d -> d.monthlyPayments,
                              false, datasets.size(), combinedMax);

                // Annotation legend distinguishing the two series groups
                int margin = 60;
                g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                g2.setColor(Color.DARK_GRAY);
                g2.drawString("— Interest    - - Payments", margin + 4, margin - 6);
            }
        };
        interestTab.add(canvas, BorderLayout.CENTER);
    }

    private void updateSummaryTable(List<ChartDataset> datasets) {
        summaryTab.removeAll();

        String[] columns = {
            "Strategy", "Total Purchases", "Total Payments",
            "Total Interest", "Ending Balance", "Months to Payoff"
        };
        Object[][] rows = new Object[datasets.size()][6];

        for (int i = 0; i < datasets.size(); i++) {
            ChartDataset d = datasets.get(i);
            rows[i][0] = d.seriesLabel;
            rows[i][1] = String.format("$%.2f", d.totalPurchases);
            rows[i][2] = String.format("$%.2f", d.totalPayments);
            rows[i][3] = String.format("$%.2f", d.totalInterest);
            rows[i][4] = String.format("$%.2f", d.endingBalance);
            rows[i][5] = d.monthsToPayoff;
        }

        JTable table = new JTable(rows, columns);
        table.setFillsViewportHeight(true);
        table.setRowHeight(24);
        summaryTab.add(new JScrollPane(table), BorderLayout.CENTER);
    }

    /**
     * Convenience overload — draws background, axes, title, and all series lines.
     */
    private void drawLineChart(Graphics2D g2,
                                List<ChartDataset> datasets,
                                int w, int h,
                                String title, String xLabel, String yLabel,
                                Function<ChartDataset, double[]> seriesSelector) {
        drawLineChart(g2, datasets, w, h, title, xLabel, yLabel,
                      seriesSelector, true, 0, -1);
    }

    /**
     * Full-featured line-chart renderer.
     *
     * @param drawBackground when true: clears canvas, draws axes, title, and labels
     *                       when false: draws series lines only (for overlaying a second set)
     * @param colorOffset    shifts the palette index so a second call uses different colours
     * @param sharedMaxY     if &gt; 0, use this as the Y-axis ceiling; otherwise auto-compute
     */
    private void drawLineChart(Graphics2D g2,
                                List<ChartDataset> datasets,
                                int w, int h,
                                String title, String xLabel, String yLabel,
                                Function<ChartDataset, double[]> seriesSelector,
                                boolean drawBackground,
                                int colorOffset,
                                double sharedMaxY) {
        int margin = 60;
        int chartW = w - margin * 2;
        int chartH = h - margin * 2;
        if (chartW <= 0 || chartH <= 0) return;

        if (drawBackground) {
            // Clear canvas
            g2.setColor(Color.WHITE);
            g2.fillRect(0, 0, w, h);

            // Title
            g2.setColor(Color.BLACK);
            g2.setFont(new Font("SansSerif", Font.BOLD, 14));
            FontMetrics fm = g2.getFontMetrics();
            g2.drawString(title, (w - fm.stringWidth(title)) / 2, 20);

            // Axes
            g2.setColor(Color.DARK_GRAY);
            g2.setStroke(new BasicStroke(1f));
            g2.drawLine(margin, margin, margin, margin + chartH);
            g2.drawLine(margin, margin + chartH, margin + chartW, margin + chartH);

            // Axis labels
            g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
            g2.drawString(xLabel, margin + chartW / 2, h - 8);
            g2.rotate(-Math.PI / 2);
            g2.drawString(yLabel, -(margin + chartH / 2), 14);
            g2.rotate(Math.PI / 2);
        }

        // Determine axis bounds
        double maxY = sharedMaxY > 0 ? sharedMaxY : 1.0;
        int    maxX = 1;
        for (ChartDataset d : datasets) {
            double[] series = seriesSelector.apply(d);
            maxX = Math.max(maxX, series.length);
            if (sharedMaxY <= 0) {
                for (double v : series) maxY = Math.max(maxY, v);
            }
        }

        // Series lines
        Color[] palette = {
            Color.BLUE, Color.RED, Color.GREEN.darker(),
            Color.ORANGE, Color.MAGENTA,
            new Color(0, 180, 180), new Color(180, 0, 180), new Color(100, 100, 0)
        };

        // Payment lines use a dashed stroke to visually distinguish them from interest lines
        BasicStroke solid  = new BasicStroke(2f);
        BasicStroke dashed = new BasicStroke(2f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                                             10f, new float[]{6f, 4f}, 0f);
        boolean useDash = colorOffset > 0;

        for (int s = 0; s < datasets.size(); s++) {
            double[] series = seriesSelector.apply(datasets.get(s));
            if (series.length == 0) continue;

            g2.setColor(palette[(s + colorOffset) % palette.length]);
            g2.setStroke(useDash ? dashed : solid);

            if (series.length == 1) {
                // Single data point — draw a visible dot at the centre of the x-axis
                int x = margin + chartW / 2;
                int y = margin + chartH - (int)(series[0] / maxY * chartH);
                g2.fillOval(x - 4, y - 4, 8, 8);
            } else {
                for (int i = 1; i < series.length; i++) {
                    int x1 = margin + (int)((i - 1) / (double) maxX * chartW);
                    int y1 = margin + chartH - (int)(series[i - 1] / maxY * chartH);
                    int x2 = margin + (int)(i       / (double) maxX * chartW);
                    int y2 = margin + chartH - (int)(series[i]      / maxY * chartH);
                    g2.drawLine(x1, y1, x2, y2);
                    // Draw a dot at each data point for clarity
                    g2.fillOval(x2 - 3, y2 - 3, 6, 6);
                }
                // Dot at the first point too
                int x0 = margin;
                int y0 = margin + chartH - (int)(series[0] / maxY * chartH);
                g2.fillOval(x0 - 3, y0 - 3, 6, 6);
            }

            // Legend entry (only drawn on the first pass to avoid duplicates)
            if (drawBackground) {
                int legendY = margin + 10 + s * 18;
                g2.fillRect(w - margin - 90, legendY - 8, 12, 10);
                g2.setColor(Color.BLACK);
                g2.setFont(new Font("SansSerif", Font.PLAIN, 10));
                g2.drawString(datasets.get(s).seriesLabel, w - margin - 75, legendY);
            }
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