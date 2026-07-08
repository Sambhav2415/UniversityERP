package edu.univ.erp.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.LocalDateTime;
import java.util.UUID;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

import edu.univ.erp.data.DatabaseManager;

public class ForgotPasswordFrame extends JFrame {

    private static final Logger logger = Logger.getLogger(ForgotPasswordFrame.class.getName());

    private JTextField txtEmail;
    private JLabel lblStatus;

    public ForgotPasswordFrame() {
        setTitle("Forgot Password");
        setSize(420, 260);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(Color.WHITE);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Reset Your Password", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        add(lblTitle, c);

        JLabel lblEmail = new JLabel("Email / Username:");
        c.gridy = 1;
        c.gridwidth = 1;
        add(lblEmail, c);

        txtEmail = new JTextField(20);
        c.gridx = 1;
        add(txtEmail, c);

        JButton btnSend = new JButton("Generate Reset Code");
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        add(btnSend, c);

        lblStatus = new JLabel(" ", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        c.gridy = 3;
        add(lblStatus, c);

        btnSend.addActionListener(e -> sendResetCode());

        setLocationRelativeTo(null);
    }

    private void sendResetCode() {
        String emailOrUser = txtEmail.getText().trim();
        if (emailOrUser.isEmpty()) {
            showStatus("Please enter your email or username.", Color.RED);
            return;
        }

        new SwingWorker<Void, Void>() {
            Exception error = null;
            String token = null;

            @Override
            protected Void doInBackground() {
                final String select = "SELECT user_id FROM users_auth WHERE email=? OR username=? LIMIT 1";
                final String update = "UPDATE users_auth SET password_reset_token=?, password_reset_expires=? WHERE user_id=?";
                try (Connection conn = DatabaseManager.getAuthConnection(); PreparedStatement ps = conn.prepareStatement(select)) {
                    ps.setString(1, emailOrUser);
                    ps.setString(2, emailOrUser);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            int userId = rs.getInt("user_id");
                            token = UUID.randomUUID().toString().substring(0, 8).toUpperCase();
                            LocalDateTime expiry = LocalDateTime.now().plusMinutes(15);

                            try (PreparedStatement upd = conn.prepareStatement(update)) {
                                upd.setString(1, token);
                                upd.setTimestamp(2, Timestamp.valueOf(expiry));
                                upd.setInt(3, userId);
                                upd.executeUpdate();
                            }
                        } else {
                            throw new IllegalStateException("No account found.");
                        }
                    }
                } catch (Exception e) {
                    error = e;
                }
                return null;
            }

            @Override
            protected void done() {
                if (error != null) {
                    logger.log(Level.INFO, "Forgot password failed for " + emailOrUser, error);
                    showStatus("Error: " + error.getMessage(), Color.RED);
                } else {
                    JOptionPane.showMessageDialog(ForgotPasswordFrame.this,
                            "Your reset code is:\n" + token + "\n(Valid for 15 minutes)\n\nNote: In a production system the token would be emailed; this display is for demo/testing only.",
                            "Password Reset Token",
                            JOptionPane.INFORMATION_MESSAGE);

                    dispose();
                    new ResetPasswordFrame(token).setVisible(true);
                }
            }
        }.execute();
    }

    private void showStatus(String msg, Color color) {
        lblStatus.setText(msg);
        lblStatus.setForeground(color);
    }
}
