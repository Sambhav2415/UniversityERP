package edu.univ.erp.ui;

import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Image;
import java.awt.Insets;
import java.awt.RenderingHints;
import java.io.IOException;
import java.net.URL;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Timestamp;
import java.time.Instant;
import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.imageio.ImageIO;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

import com.formdev.flatlaf.FlatIntelliJLaf;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.PasswordUtils;
import edu.univ.erp.util.SessionManager;

public class LoginFrame extends JFrame {

    private static final Logger logger = Logger.getLogger(LoginFrame.class.getName());
    private JTextField txtUser;
    private JPasswordField txtPass;
    private JButton btnLogin;
    private JLabel lblStatus;
    private JCheckBox chkShowPassword;
    private static final Color PRIMARY_COLOR = new Color(41, 128, 185);
    private static final Color STATUS_SUCCESS = new Color(39, 174, 96);
    private static final Color STATUS_ERROR = new Color(231, 76, 60);
    private static final int MAX_FAILED_ATTEMPTS = 5;
    private static final int LOCKOUT_MINUTES = 15;
    private static final String BACKGROUND_IMAGE_PATH = "D:\\UniversityERP\\Background.png";
    private Image backgroundImage;

    private JLabel maintenanceBanner;
    private boolean maintenanceMode = false;

    public LoginFrame() {
        try {
            FlatIntelliJLaf.setup();
        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to initialize FlatLaf", e);
        }

        setTitle("ERP – Secure Login");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setResizable(false);

        loadMaintenanceStatus();

        try {
            URL imageUrl = getClass().getResource("/Background.png");
            if (imageUrl == null) {
                imageUrl = new URL("file:///" + BACKGROUND_IMAGE_PATH.replace("\\", "/"));
            }
            if (imageUrl != null) {
                backgroundImage = ImageIO.read(imageUrl);
            }
        } catch (IOException e) {
            logger.log(Level.SEVERE, "Error loading background image.", e);
        }

        JPanel backgroundPanel = new JPanel() {
            @Override
            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                if (backgroundImage != null) {
                    g.drawImage(backgroundImage, 0, 0, getWidth(), getHeight(), this);
                } else {
                    g.setColor(new Color(60, 63, 65));
                    g.fillRect(0, 0, getWidth(), getHeight());
                }
            }
        };

        backgroundPanel.setLayout(new GridBagLayout());

        RoundedPanel loginCardPanel = new RoundedPanel(25);
        loginCardPanel.setLayout(new GridBagLayout());
        loginCardPanel.setBackground(Color.WHITE);
        loginCardPanel.setBorder(new EmptyBorder(40, 40, 40, 40));

        GridBagConstraints c = new GridBagConstraints();
        c.insets = new Insets(10, 10, 10, 10);
        c.fill = GridBagConstraints.HORIZONTAL;

        maintenanceBanner = new JLabel("SYSTEM IS UNDER MAINTENANCE.", SwingConstants.CENTER);
        maintenanceBanner.setOpaque(true);
        maintenanceBanner.setBackground(new Color(255, 204, 0));
        maintenanceBanner.setForeground(Color.BLACK);
        maintenanceBanner.setFont(new Font("Segoe UI", Font.BOLD, 14));
        maintenanceBanner.setVisible(maintenanceMode);

        getContentPane().setLayout(new GridBagLayout());
        GridBagConstraints topC = new GridBagConstraints();
        topC.gridx = 0;
        topC.gridy = 0;
        topC.fill = GridBagConstraints.HORIZONTAL;
        topC.weightx = 1;
        getContentPane().add(maintenanceBanner, topC);

        GridBagConstraints bgC = new GridBagConstraints();
        bgC.gridx = 0;
        bgC.gridy = 1;
        bgC.weightx = 1;
        bgC.weighty = 1;
        bgC.fill = GridBagConstraints.BOTH;
        getContentPane().add(backgroundPanel, bgC);

        JLabel lblTitle = new JLabel("ERP Login", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 28));
        c.gridx = 0;
        c.gridy = 0;
        c.gridwidth = 2;
        loginCardPanel.add(lblTitle, c);

        JLabel lblSubtitle = new JLabel("Please enter your credentials to access the system.", SwingConstants.CENTER);
        lblSubtitle.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        lblSubtitle.setForeground(Color.GRAY);
        c.gridy = 1;
        c.insets = new Insets(5, 10, 25, 10);
        loginCardPanel.add(lblSubtitle, c);

        c.insets = new Insets(6, 10, 6, 10);

        JLabel lblUser = new JLabel("Username:");
        lblUser.setFont(new Font("Segoe UI", Font.BOLD, 14));
        c.gridx = 0;
        c.gridy = 2;
        c.gridwidth = 2;
        c.anchor = GridBagConstraints.WEST;
        loginCardPanel.add(lblUser, c);

        txtUser = new JTextField(25);
        txtUser.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        c.gridy = 3;
        loginCardPanel.add(txtUser, c);

        JLabel lblPass = new JLabel("Password:");
        lblPass.setFont(new Font("Segoe UI", Font.BOLD, 14));
        c.gridy = 4;
        loginCardPanel.add(lblPass, c);

        txtPass = new JPasswordField(25);
        txtPass.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        c.gridy = 5;
        loginCardPanel.add(txtPass, c);

        JPanel controlPanel = new JPanel(new GridBagLayout());
        controlPanel.setOpaque(false);
        GridBagConstraints ctrlC = new GridBagConstraints();
        ctrlC.insets = new Insets(0, 0, 0, 0);

        chkShowPassword = new JCheckBox("Show Password");
        chkShowPassword.setOpaque(false);
        ctrlC.gridx = 0;
        ctrlC.weightx = 0.5;
        ctrlC.anchor = GridBagConstraints.WEST;
        controlPanel.add(chkShowPassword, ctrlC);

        JButton btnForgot = new JButton("Forgot Password?");
        btnForgot.setForeground(PRIMARY_COLOR);
        btnForgot.setContentAreaFilled(false);
        btnForgot.setBorderPainted(false);
        btnForgot.setFocusPainted(false);
        btnForgot.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        ctrlC.gridx = 1;
        ctrlC.weightx = 0.5;
        ctrlC.anchor = GridBagConstraints.EAST;
        controlPanel.add(btnForgot, ctrlC);

        c.gridy = 6;
        c.gridwidth = 2;
        loginCardPanel.add(controlPanel, c);

        btnLogin = new JButton("Login");
        btnLogin.setFont(new Font("Segoe UI", Font.BOLD, 18));
        btnLogin.setBackground(PRIMARY_COLOR);
        btnLogin.setForeground(Color.WHITE);
        btnLogin.setOpaque(true);
        c.gridy = 7;
        c.insets = new Insets(25, 10, 15, 10);
        loginCardPanel.add(btnLogin, c);

        lblStatus = new JLabel(" ", SwingConstants.CENTER);
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        c.gridy = 8;
        c.insets = new Insets(5, 10, 5, 10);
        loginCardPanel.add(lblStatus, c);

        backgroundPanel.add(loginCardPanel, new GridBagConstraints());

        pack();
        setSize(800, 600);
        setLocationRelativeTo(null);

        chkShowPassword.addActionListener(e -> txtPass.setEchoChar(chkShowPassword.isSelected() ? (char) 0 : '\u2022'));

        btnForgot.addActionListener(e -> {
            dispose();
            new ForgotPasswordFrame().setVisible(true);
        });

        // ✔ Login allowed even in maintenance mode
        btnLogin.addActionListener(e -> {
            if (maintenanceMode) {
                JOptionPane.showMessageDialog(this,
                        "The system is currently under maintenance.\nStudents and Instructors cannot edit anything.");
            }
            attemptLogin();
        });

        getRootPane().setDefaultButton(btnLogin);
    }

    private void loadMaintenanceStatus() {
        try (Connection conn = DatabaseManager.getErpConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT setting_value FROM settings WHERE setting_key='maintenance_mode' LIMIT 1");
             ResultSet rs = ps.executeQuery()) {

            if (rs.next())
                maintenanceMode = "ON".equalsIgnoreCase(rs.getString(1));
            else
                maintenanceMode = false;

        } catch (Exception e) {
            maintenanceMode = false;
        }
    }

    private void attemptLogin() {
        String userInput = txtUser.getText().trim();
        String password = new String(txtPass.getPassword());

        if (userInput.isEmpty() || password.isEmpty()) {
            showStatus("Please enter both username/email and password.", STATUS_ERROR);
            return;
        }

        btnLogin.setEnabled(false);
        lblStatus.setText("Checking credentials...");

        new SwingWorker<Boolean, Void>() {

            String role = null;
            String username = null;
            int userId = -1;
            Exception error = null;

            @Override
            protected Boolean doInBackground() {
                final String sql = "SELECT user_id, username, role, password_hash, status, failed_attempts, locked_until FROM users_auth WHERE (username = ? OR email = ?) LIMIT 1";

                try (Connection conn = DatabaseManager.getAuthConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setString(1, userInput);
                    ps.setString(2, userInput);

                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {

                            String status = rs.getString("status");
                            String storedHash = rs.getString("password_hash");
                            userId = rs.getInt("user_id");
                            username = rs.getString("username");
                            role = rs.getString("role");
                            int failedAttempts = rs.getInt("failed_attempts");
                            Timestamp lockedUntil = rs.getTimestamp("locked_until");

                            if (lockedUntil != null && lockedUntil.toInstant().isAfter(Instant.now())) {
                                long minutesRemaining = ChronoUnit.MINUTES.between(Instant.now(), lockedUntil.toInstant());
                                throw new IllegalStateException("Account is locked. Try again in approx " + (minutesRemaining + 1) + " minutes.");
                            }

                            if (!"ACTIVE".equalsIgnoreCase(status)) {
                                throw new IllegalStateException("Account is not active. Contact administrator.");
                            }

                            boolean valid = PasswordUtils.verifyPassword(password, storedHash);

                            if (valid) {
                                try (PreparedStatement upd = conn.prepareStatement("UPDATE users_auth SET last_login = ?, failed_attempts = 0, locked_until = NULL WHERE user_id = ?")) {
                                    upd.setTimestamp(1, Timestamp.valueOf(LocalDateTime.now()));
                                    upd.setInt(2, userId);
                                    upd.executeUpdate();
                                }
                                return true;
                            } else {
                                int newAttempts = failedAttempts + 1;
                                Timestamp lockTime = null;

                                if (newAttempts >= MAX_FAILED_ATTEMPTS) {
                                    lockTime = Timestamp.valueOf(LocalDateTime.now().plusMinutes(LOCKOUT_MINUTES));
                                }

                                try (PreparedStatement upd = conn.prepareStatement("UPDATE users_auth SET failed_attempts = ?, locked_until = ? WHERE user_id = ?")) {
                                    upd.setInt(1, newAttempts);
                                    upd.setTimestamp(2, lockTime);
                                    upd.setInt(3, userId);
                                    upd.executeUpdate();
                                }

                                String msg = "Invalid username/email or password.";
                                if (newAttempts >= MAX_FAILED_ATTEMPTS) {
                                    msg = "Account locked for " + LOCKOUT_MINUTES + " minutes.";
                                } else {
                                    msg += " " + (MAX_FAILED_ATTEMPTS - newAttempts) + " attempts remaining.";
                                }
                                throw new IllegalStateException(msg);
                            }
                        } else {
                            throw new IllegalStateException("Invalid username/email or password.");
                        }
                    }
                } catch (Exception e) {
                    error = e;
                    return false;
                }
            }

            @Override
            protected void done() {
                btnLogin.setEnabled(true);

                if (error != null) {
                    showStatus(error.getMessage(), STATUS_ERROR);
                } else {
                    try {
                        if (get()) {
                            SessionManager.startSession(userId, username, role);
                            showStatus("Login successful! Redirecting...", STATUS_SUCCESS);
                            SwingUtilities.invokeLater(() -> openDashboard(role));
                        } else {
                            showStatus("Invalid credentials.", STATUS_ERROR);
                        }
                    } catch (Exception e) {
                        showStatus("Error: " + e.getMessage(), STATUS_ERROR);
                    }
                }
            }
        }.execute();
    }

    private void openDashboard(String role) {
        dispose();
        switch (role) {
            case "Admin" -> new edu.univ.erp.ui.dashboards.AdminDashboard().setVisible(true);
            case "Instructor" -> new edu.univ.erp.ui.dashboards.InstructorDashboard().setVisible(true);
            case "Student" -> new edu.univ.erp.ui.dashboards.StudentDashboard().setVisible(true);
            default -> JOptionPane.showMessageDialog(this, "Unknown role: " + role);
        }
    }

    private void showStatus(String msg, Color color) {
        lblStatus.setText("<html><div style='text-align:center;'>" + msg + "</div></html>");
        lblStatus.setForeground(color);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new LoginFrame().setVisible(true));
    }

    class RoundedPanel extends JPanel {
        private int cornerRadius = 20;

        public RoundedPanel(int radius) {
            super();
            this.cornerRadius = radius;
            setOpaque(false);
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g2.setColor(getBackground());
            g2.fillRoundRect(0, 0, getWidth() - 1, getHeight() - 1, cornerRadius, cornerRadius);
            g2.dispose();
        }
    }
}
