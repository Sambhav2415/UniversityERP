package edu.univ.erp.ui.dashboards;

import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;

import javax.swing.JButton;

public class SidebarButton extends JButton {

    private final Color activeBg = new Color(33, 150, 243);
    private final Color inactiveBg = Color.WHITE;

    private final Color activeFg = Color.WHITE;
    private final Color inactiveFg = Color.BLACK;

    public SidebarButton(String text) {
        super(text);
        setMaximumSize(new Dimension(200, 42));
        setFocusable(false);
        setBackground(inactiveBg);
        setForeground(inactiveFg);
        setFont(new Font("Segoe UI", Font.BOLD, 14));
    }

    public void setActive() {
        setBackground(activeBg);
        setForeground(activeFg);
    }

    public void setInactive() {
        setBackground(inactiveBg);
        setForeground(inactiveFg);
    }
}
