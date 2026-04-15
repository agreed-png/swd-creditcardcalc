package edu.wm.cs.cs301.s2026.creditcardcalc.view;

import edu.wm.cs.cs301.s2026.creditcardcalc.controller.MainController;

import javax.swing.*;

public class MainFrame extends JFrame {

    public MainFrame(MainController controller) {

        setTitle("Credit Card Interest Calculator");
        setSize(900,600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);

        JButton loadButton = new JButton("Load CSV");

        loadButton.addActionListener(
                e -> controller.loadCSV());

        add(loadButton);
    }
}