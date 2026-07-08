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
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.PasswordUtils;
public class ResetPasswordFrame extends JFrame {
    private static final Logger logger = Logger.getLogger(ResetPasswordFrame.class.getName());

    private JTextField txtToken;
    private JPasswordField txtNewPass;
    private JLabel lblStatus;

    public ResetPasswordFrame(String prefilledToken) {
        setTitle("Reset Password");
        setSize(420, 270);
        setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);
        setLayout(new GridBagLayout());
        getContentPane().setBackground(Color.WHITE);

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;

        JLabel lblTitle = new JLabel("Enter Reset Code", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        c.gridx = 0; c.gridy = 0; c.gridwidth = 2;
        add(lblTitle, c);

        JLabel lblToken = new JLabel("Reset Code:");
        c.gridy = 1; c.gridwidth = 1;
        add(lblToken, c);

        txtToken = new JTextField(20);
        if (prefilledToken != null) txtToken.setText(prefilledToken);
        c.gridx = 1;
        add(txtToken, c);

        JLabel lblPass = new JLabel("New Password:");
        c.gridx = 0; c.gridy = 2;
        add(lblPass, c);

        txtNewPass = new JPasswordField(20);
        c.gridx = 1;
        add(txtNewPass, c);

        JButton btnReset = new JButton("Reset Password");
        c.gridx = 0; c.gridy = 3; c.gridwidth = 2;
        add(btnReset, c);

        lblStatus = new JLabel(" ", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        c.gridy = 4;
        add(lblStatus, c);

        JButton btnBack = new JButton("Back to Login");
        c.gridy = 5;
        add(btnBack, c);

        btnReset.addActionListener(e -> resetPassword());
        btnBack.addActionListener(e -> {
            dispose();
            new LoginFrame().setVisible(true);
        });

        setLocationRelativeTo(null);
    }

    private void resetPassword() {
        String token = txtToken.getText().trim();
        String newPass = new String(txtNewPass.getPassword());

        if (token.isEmpty() || newPass.isEmpty()) {
            showStatus("Please enter all fields.", Color.RED);
            return;
        }
        if (newPass.length() < 6) {
            showStatus("Password must be at least 6 characters.", Color.RED);
            return;
        }

        new SwingWorker<Void, Void>() {
            Exception error = null;
            boolean success = false;

            @Override
            protected Void doInBackground() {
                final String select = "SELECT user_id, password_reset_expires FROM users_auth WHERE password_reset_token=?";
                final String update = "UPDATE users_auth SET password_hash=?, password_reset_token=NULL, password_reset_expires=NULL WHERE user_id=?";

                try (Connection conn = DatabaseManager.getAuthConnection();
                     PreparedStatement ps = conn.prepareStatement(select)) {
                    ps.setString(1, token);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            Timestamp expiresTs = rs.getTimestamp("password_reset_expires");
                            if (expiresTs == null) throw new IllegalStateException("Reset token invalid or missing expiry.");
                            LocalDateTime expires = expiresTs.toLocalDateTime();
                            if (LocalDateTime.now().isAfter(expires)) throw new IllegalStateException("Reset token expired.");
                            int userId = rs.getInt("user_id");
                            String newHash = PasswordUtils.hashPassword(newPass);
                            try (PreparedStatement upd = conn.prepareStatement(update)) {
                                upd.setString(1, newHash);
                                upd.setInt(2, userId);
                                upd.executeUpdate();
                                success = true;
                            }
                        } else {
                            throw new IllegalStateException("Invalid reset code.");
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
                    logger.log(Level.INFO, "Password reset failed", error);
                    showStatus("Error: " + error.getMessage(), Color.RED);
                } else if (success) {
                    JOptionPane.showMessageDialog(ResetPasswordFrame.this, "Password successfully reset!", "Success", JOptionPane.INFORMATION_MESSAGE);
                    dispose();
                    new LoginFrame().setVisible(true);
                } else {
                    showStatus("Unknown error occurred.", Color.RED);
                }
            }
        }.execute();
    }

    private void showStatus(String msg, Color color) {
        lblStatus.setText(msg);
        lblStatus.setForeground(color);
    }
}
