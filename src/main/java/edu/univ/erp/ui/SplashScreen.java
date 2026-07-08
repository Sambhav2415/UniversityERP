package edu.univ.erp.ui;

import javax.swing.*;
import java.awt.*;

public class SplashScreen extends JFrame {

    private JProgressBar progressBar;
    private JLabel lblStatus;

    public SplashScreen() {
        setTitle("University ERP");
        setSize(500, 300);
        setLocationRelativeTo(null);
        setUndecorated(true);

        JPanel panel = new JPanel();
        panel.setBackground(new Color(245, 247, 250));
        panel.setLayout(new BorderLayout());

        JLabel lblTitle = new JLabel("🎓 University ERP System", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22));

        progressBar = new JProgressBar();
        progressBar.setIndeterminate(true);
        progressBar.setPreferredSize(new Dimension(400, 25));

        lblStatus = new JLabel("Initializing modules...", SwingConstants.CENTER);

        panel.add(lblTitle, BorderLayout.NORTH);
        panel.add(progressBar, BorderLayout.CENTER);
        panel.add(lblStatus, BorderLayout.SOUTH);

        add(panel);
    }

    public void startLoading() {
        setVisible(true);
        try {
            for (int i = 0; i <= 100; i += 10) {
                lblStatus.setText("Loading " + i + "% ...");
                Thread.sleep(200);
            }
        } catch (InterruptedException ignored) {}
        dispose();
        new LoginFrame().setVisible(true);
    }

    public static void main(String[] args) {
        SplashScreen splash = new SplashScreen();
        splash.startLoading();
    }
}
