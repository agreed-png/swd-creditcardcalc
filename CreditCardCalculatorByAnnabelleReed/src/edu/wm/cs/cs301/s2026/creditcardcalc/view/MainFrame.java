package edu.wm.cs.cs301.s2026.creditcardcalc.view;

import javax.swing.JFrame;

import edu.wm.cs.cs301.s2026.creditcardcalc.controller.MainController;

/**
 * Primary application window hosting all views.
 *
 * Design Patterns:
 * - MVC View
 */

public class MainFrame extends JFrame {

    public MainFrame(MainController controller) {

        setTitle("Credit Card Interest Calculator");
        setSize(900,600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        add(new ConfigurationPanel(controller));
    }
}