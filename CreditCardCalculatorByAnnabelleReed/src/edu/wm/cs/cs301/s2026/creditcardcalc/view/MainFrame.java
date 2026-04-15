package edu.wm.cs.cs301.s2026.creditcardcalc.view;

import java.awt.BorderLayout;

import javax.swing.JFrame;

import edu.wm.cs.cs301.s2026.creditcardcalc.controller.ApplicationController;
import edu.wm.cs.cs301.s2026.creditcardcalc.controller.MainController;

/**
 * Primary application window hosting all views.
 *
 * Design Patterns:
 * - MVC View
 */

public class MainFrame extends JFrame {

	public MainFrame(MainController mainController, ApplicationController appController) {

	    setTitle("Credit Card Interest Calculator");
	    setSize(900,600);
	    setLocationRelativeTo(null);
	    setDefaultCloseOperation(EXIT_ON_CLOSE);

	    setLayout(new BorderLayout());

	    add(new ConfigurationPanel(mainController, appController),
	        BorderLayout.NORTH);
	}
}