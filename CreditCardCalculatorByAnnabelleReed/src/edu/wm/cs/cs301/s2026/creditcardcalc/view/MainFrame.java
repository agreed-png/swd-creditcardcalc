package edu.wm.cs.cs301.s2026.creditcardcalc.view;

import javax.swing.*;
import java.awt.*;

/**
 * The primary application window that hosts all sub-panels.
 *
 * <p>Layout:
 * <pre>
 *  ┌─────────────────────────────────────────┐
 *  │  Menu Bar (File → Open CSV, Exit)       │
 *  ├──────────────────┬──────────────────────┤
 *  │  ConfigPanel     │  ChartPanelView       │
 *  │  (left ~30%)     │  (right ~70%)         │
 *  ├──────────────────┴──────────────────────┤
 *  │  Status bar                             │
 *  └─────────────────────────────────────────┘
 * </pre>
 *
 * <p>Design Pattern: MVC View
 */
public class MainFrame extends JFrame {

    private final ConfigurationPanel configPanel;
    private final ChartPanelView     chartPanel;
    private final JLabel             statusBar;

    /**
     * Constructs the main application window.
     *
     * @param configPanel the configuration input panel
     * @param chartPanel  the chart display panel
     */
    public MainFrame(ConfigurationPanel configPanel, ChartPanelView chartPanel) {
        super("Credit Card Interest Calculator");
        this.configPanel = configPanel;
        this.chartPanel  = chartPanel;
        this.statusBar   = new JLabel(" Ready");

        initComponents();
    }

    // ─── Component accessors for controller wiring ───────────────────────────

    /** @return the configuration panel for attaching action listeners */
    public ConfigurationPanel getConfigurationPanel() { return configPanel; }

    /** @return the chart panel for attaching simulation listeners */
    public ChartPanelView getChartPanel()             { return chartPanel;  }

    /** @return the status bar label so controllers can update it */
    public JLabel getStatusBar()                      { return statusBar;   }

    /**
     * Updates the status bar text safely from any thread.
     *
     * @param message the text to display
     */
    public void setStatus(String message) {
        SwingUtilities.invokeLater(() -> statusBar.setText(" " + message));
    }

    // ─── Private setup ────────────────────────────────────────────────────────

    private void initComponents() {
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setMinimumSize(new Dimension(1024, 680));
        setPreferredSize(new Dimension(1280, 800));

        setJMenuBar(buildMenuBar());

        // Split pane: config on the left, charts on the right
        JSplitPane splitPane = new JSplitPane(
                JSplitPane.HORIZONTAL_SPLIT, configPanel, chartPanel);
        splitPane.setDividerLocation(340);
        splitPane.setResizeWeight(0.0);   // charts absorb extra space

        // Status bar at the bottom
        JPanel statusPanel = new JPanel(new BorderLayout());
        statusPanel.setBorder(BorderFactory.createLoweredBevelBorder());
        statusPanel.add(statusBar, BorderLayout.WEST);

        getContentPane().add(splitPane,    BorderLayout.CENTER);
        getContentPane().add(statusPanel,  BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);   // centre on screen
    }

    /**
     * Builds the application menu bar.
     * Action listeners are attached by {@link edu.wm.cs.cs301.s2026.creditcardcalc.app.ApplicationBootstrap}
     * after construction so this method stays free of controller references.
     *
     * @return the configured menu bar
     */
    private JMenuBar buildMenuBar() {
        JMenuBar menuBar = new JMenuBar();

        // File menu
        JMenu fileMenu = new JMenu("File");
        fileMenu.setMnemonic('F');

        JMenuItem openItem = new JMenuItem("Open CSV…");
        openItem.setActionCommand("OPEN_CSV");
        openItem.setAccelerator(
                javax.swing.KeyStroke.getKeyStroke(
                        java.awt.event.KeyEvent.VK_O,
                        java.awt.event.InputEvent.CTRL_DOWN_MASK));

        JMenuItem exitItem = new JMenuItem("Exit");
        exitItem.setActionCommand("EXIT");

        fileMenu.add(openItem);
        fileMenu.addSeparator();
        fileMenu.add(exitItem);

        // Help menu
        JMenu helpMenu = new JMenu("Help");
        JMenuItem aboutItem = new JMenuItem("About");
        aboutItem.setActionCommand("ABOUT");
        helpMenu.add(aboutItem);

        menuBar.add(fileMenu);
        menuBar.add(helpMenu);
        return menuBar;
    }

    /**
     * Adds an {@link java.awt.event.ActionListener} to the "Open CSV" menu item.
     *
     * @param listener the action listener provided by the controller
     */
    public void addOpenCsvListener(java.awt.event.ActionListener listener) {
        for (int m = 0; m < getJMenuBar().getMenuCount(); m++) {
            JMenu menu = getJMenuBar().getMenu(m);
            for (int i = 0; i < menu.getItemCount(); i++) {
                JMenuItem item = menu.getItem(i);
                if (item != null && "OPEN_CSV".equals(item.getActionCommand())) {
                    item.addActionListener(listener);
                }
            }
        }
    }

    /**
     * Adds an {@link java.awt.event.ActionListener} to the "Exit" menu item.
     *
     * @param listener the action listener provided by the controller
     */
    public void addExitListener(java.awt.event.ActionListener listener) {
        for (int m = 0; m < getJMenuBar().getMenuCount(); m++) {
            JMenu menu = getJMenuBar().getMenu(m);
            for (int i = 0; i < menu.getItemCount(); i++) {
                JMenuItem item = menu.getItem(i);
                if (item != null && "EXIT".equals(item.getActionCommand())) {
                    item.addActionListener(listener);
                }
            }
        }
    }
}