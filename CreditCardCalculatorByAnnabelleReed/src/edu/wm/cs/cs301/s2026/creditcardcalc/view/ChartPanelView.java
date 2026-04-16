package edu.wm.cs.cs301.s2026.creditcardcalc.view;

import javax.swing.*;
import java.awt.*;
import java.util.List;

import edu.wm.cs.cs301.s2026.creditcardcalc.model.balance.DailyBalance;
import edu.wm.cs.cs301.s2026.creditcardcalc.observer.SimulationListener;

public class ChartPanelView extends JPanel
        implements SimulationListener {

    private JLabel label;

    public ChartPanelView() {

        setLayout(new BorderLayout());

        label = new JLabel("No simulation yet");
        label.setHorizontalAlignment(SwingConstants.CENTER);

        add(label, BorderLayout.CENTER);
    }

    @Override
    public void onSimulationUpdated(
            List<DailyBalance> balances) {
    	
    	System.out.print("simulation update");

        label.setText(
            "Days simulated: " + balances.size());

        revalidate();
        repaint();
    }
}