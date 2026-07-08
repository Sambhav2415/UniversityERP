package edu.univ.erp.ui.dashboards.instructor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Types;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.text.JTextComponent;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.PasswordUtils;
import edu.univ.erp.util.SessionManager;

public class InstructorSettingsPanel extends JPanel {

    private static final Logger logger = Logger.getLogger(InstructorSettingsPanel.class.getName());

    private static final Color PRIMARY_ACCENT = new Color(50, 120, 180);
    private static final Color BACKGROUND_LIGHT = new Color(245, 247, 250);
    private static final Color HEADER_BG = Color.WHITE;
    private static final Color BUTTON_SAVE_PROFILE = new Color(40, 167, 69);
    private static final Color BUTTON_CHANGE_PW = new Color(255, 193, 7);

    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font FIELD_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);

    private JTextField txtName, txtEmail, txtDept;
    private JPasswordField txtCurrent, txtNew, txtNewConfirm;
    private JButton btnSaveProfile, btnChangePassword;

    private boolean maintenanceMode = false;

    public InstructorSettingsPanel() {
        setLayout(new BorderLayout(0, 30));
        setBackground(BACKGROUND_LIGHT);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(HEADER_BG);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        titlePanel.putClientProperty("FlatLaf.style", "arc: 15");

        JLabel title = new JLabel("Profile & Settings", SwingConstants.LEFT);
        title.setFont(HEADER_FONT);
        title.setForeground(PRIMARY_ACCENT.darker());
        titlePanel.add(title, BorderLayout.WEST);
        add(titlePanel, BorderLayout.NORTH);

        JPanel contentPanel = new JPanel();
        contentPanel.setLayout(new BoxLayout(contentPanel, BoxLayout.Y_AXIS));
        contentPanel.setBackground(BACKGROUND_LIGHT);

        contentPanel.add(createSectionTitle("Personal Profile"));
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(createProfilePanel());

        contentPanel.add(Box.createVerticalStrut(30));

        contentPanel.add(createSectionTitle("Change Password"));
        contentPanel.add(Box.createVerticalStrut(15));
        contentPanel.add(createPasswordPanel());

        JPanel centerWrapper = new JPanel(new GridBagLayout());
        centerWrapper.setBackground(BACKGROUND_LIGHT);
        centerWrapper.add(contentPanel);

        add(centerWrapper, BorderLayout.CENTER);

        btnSaveProfile.addActionListener(e -> handleSaveProfile());
        btnChangePassword.addActionListener(e -> handleChangePassword());

        loadProfile();
        loadMaintenanceStatus();
        applyMaintenanceMode();
    }

    // ---------------- MAINTENANCE MODE LOADER ----------------

    private void loadMaintenanceStatus() {
        try (Connection conn = DatabaseManager.getErpConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT setting_value FROM settings WHERE setting_key='maintenance_mode' LIMIT 1");
             ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                maintenanceMode = "ON".equalsIgnoreCase(rs.getString(1));
            } else {
                maintenanceMode = false;
            }
        } catch (Exception e) {
            maintenanceMode = false;
        }
    }

    private void applyMaintenanceMode() {
        boolean editable = !maintenanceMode;

        txtName.setEditable(editable);
        txtEmail.setEditable(editable);
        txtDept.setEditable(editable);

        txtCurrent.setEditable(editable);
        txtNew.setEditable(editable);
        txtNewConfirm.setEditable(editable);

        btnSaveProfile.setEnabled(editable);
        btnChangePassword.setEnabled(editable);
    }

    private void showMaintenanceBanner() {
        JOptionPane.showMessageDialog(this,
                "System is under maintenance. Editing is disabled.",
                "Maintenance Mode Active",
                JOptionPane.WARNING_MESSAGE);
    }

    private void handleSaveProfile() {
        if (maintenanceMode) {
            showMaintenanceBanner();
            return;
        }
        saveProfile();
    }

    private void handleChangePassword() {
        if (maintenanceMode) {
            showMaintenanceBanner();
            return;
        }
        changePassword();
    }

    // -----------------------------------------------------------

    private JLabel createSectionTitle(String text) {
        JLabel label = new JLabel(text);
        label.setFont(new Font("Segoe UI", Font.BOLD, 18));
        label.setForeground(PRIMARY_ACCENT.darker());
        label.setAlignmentX(Component.LEFT_ALIGNMENT);
        return label;
    }

    private JPanel createProfilePanel() {
        JPanel panel = createFormContainer();

        txtName = createTextField(true);
        txtEmail = createTextField(true);
        txtDept = createTextField(false);

        GridBagConstraints gbc = createGBC();
        int row = 0;

        row = addFormField(panel, gbc, row, "Name:", txtName);
        row = addFormField(panel, gbc, row, "Email:", txtEmail);
        row = addFormField(panel, gbc, row, "Department ID:", txtDept);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.insets = new Insets(20, 10, 5, 10);
        btnSaveProfile = createStyledButton("Save Profile", BUTTON_SAVE_PROFILE);
        panel.add(btnSaveProfile, gbc);

        return panel;
    }

    private JPanel createPasswordPanel() {
        JPanel panel = createFormContainer();

        txtCurrent = createPasswordField();
        txtNew = createPasswordField();
        txtNewConfirm = createPasswordField();

        GridBagConstraints gbc = createGBC();
        int row = 0;

        row = addFormField(panel, gbc, row, "Current Password:", txtCurrent);
        row = addFormField(panel, gbc, row, "New Password (min 6 chars):", txtNew);
        row = addFormField(panel, gbc, row, "Confirm New Password:", txtNewConfirm);

        gbc.gridx = 1;
        gbc.gridy = row;
        gbc.insets = new Insets(20, 10, 5, 10);
        btnChangePassword = createStyledButton("Change Password", BUTTON_CHANGE_PW.darker());
        panel.add(btnChangePassword, gbc);

        return panel;
    }

    private JPanel createFormContainer() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBackground(HEADER_BG);
        panel.setBorder(new CompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY.brighter(), 1),
                BorderFactory.createEmptyBorder(20, 20, 20, 20)
        ));
        panel.putClientProperty("FlatLaf.style", "arc: 10");
        panel.setMaximumSize(new Dimension(800, 300));
        panel.setAlignmentX(Component.LEFT_ALIGNMENT);
        return panel;
    }

    private GridBagConstraints createGBC() {
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(8, 10, 8, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        gbc.anchor = GridBagConstraints.WEST;
        return gbc;
    }

    private int addFormField(JPanel panel, GridBagConstraints gbc, int row, String labelText, JTextComponent field) {
        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        JLabel label = new JLabel(labelText);
        label.setFont(LABEL_FONT);
        label.setForeground(Color.DARK_GRAY);
        panel.add(label, gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        field.setFont(FIELD_FONT);
        field.setPreferredSize(new Dimension(250, 32));
        field.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1),
                BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        panel.add(field, gbc);

        return row + 1;
    }

    private JTextField createTextField(boolean editable) {
        JTextField field = new JTextField();
        field.setEditable(editable);
        if (!editable) {
            field.setBackground(BACKGROUND_LIGHT.darker());
        }
        return field;
    }

    private JPasswordField createPasswordField() {
        return new JPasswordField();
    }

    private JButton createStyledButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.putClientProperty("FlatLaf.style", "arc: 10");
        button.setPreferredSize(new Dimension(180, 40));
        return button;
    }

    // ---------------- LOAD PROFILE ----------------

    private void loadProfile() {
        int userId = SessionManager.getUserId();

        new SwingWorker<Map<String, Object>, Void>() {
            Exception error;

            @Override
            protected Map<String, Object> doInBackground() {
                String sql = "SELECT i.name, i.email, i.department_id FROM instructors i WHERE i.user_id = ?";
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setInt(1, userId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            Map<String, Object> data = new HashMap<>();
                            data.put("name", rs.getString("name"));
                            data.put("email", rs.getString("email"));
                            data.put("department_id", rs.getObject("department_id"));
                            return data;
                        }
                    }
                } catch (SQLException ex) {
                    error = ex;
                    logger.log(Level.WARNING, "loadProfile failed", ex);
                }
                return null;
            }

            @Override
            protected void done() {
                try {
                    Map<String, Object> data = get();
                    if (data != null) {
                        txtName.setText((String) data.get("name"));
                        txtEmail.setText((String) data.get("email"));
                        Object dept = data.get("department_id");
                        txtDept.setText(dept == null ? "" : String.valueOf(dept));
                    }
                } catch (Exception ex) {
                    logger.log(Level.WARNING, "Error processing profile data", ex);
                }

                applyMaintenanceMode();
            }
        }.execute();
    }

    // ---------------- SAVE PROFILE ----------------

    private void saveProfile() {
        int userId = SessionManager.getUserId();
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        String deptTxt = txtDept.getText().trim();

        if (name.isBlank() || email.isBlank()) {
            JOptionPane.showMessageDialog(this, "Name and Email cannot be empty.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new SwingWorker<Void, Void>() {
            Exception error;

            @Override
            protected Void doInBackground() {
                String sql = "UPDATE instructors SET name=?, email=?, department_id=? WHERE user_id=?";
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {

                    ps.setString(1, name);
                    ps.setString(2, email);

                    if (deptTxt.isBlank()) ps.setNull(3, Types.INTEGER);
                    else ps.setInt(3, Integer.parseInt(deptTxt));

                    ps.setInt(4, userId);
                    ps.executeUpdate();

                } catch (Exception ex) {
                    error = ex;
                    logger.log(Level.WARNING, "saveProfile failed", ex);
                }
                return null;
            }

            @Override
            protected void done() {
                if (error != null) {
                    JOptionPane.showMessageDialog(InstructorSettingsPanel.this,
                            "Error updating profile: " + error.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(InstructorSettingsPanel.this,
                            "✔ Profile updated successfully!");
                }
            }
        }.execute();
    }

    // ---------------- CHANGE PASSWORD ----------------

    private void changePassword() {
        int userId = SessionManager.getUserId();
        String cur = new String(txtCurrent.getPassword()).trim();
        String n1 = new String(txtNew.getPassword()).trim();
        String n2 = new String(txtNewConfirm.getPassword()).trim();

        if (cur.isBlank() || n1.isBlank() || n2.isBlank()) {
            JOptionPane.showMessageDialog(this,
                    "Fill all password fields.", "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (!n1.equals(n2)) {
            JOptionPane.showMessageDialog(this,
                    "New passwords do not match.", "Validation Error",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }
        if (n1.length() < 6) {
            JOptionPane.showMessageDialog(this,
                    "New password must be at least 6 characters.",
                    "Validation Error", JOptionPane.WARNING_MESSAGE);
            return;
        }

        new SwingWorker<Void, Void>() {
            Exception error;

            @Override
            protected Void doInBackground() {
                try (Connection conn = DatabaseManager.getAuthConnection()) {

                    String sql = "SELECT password_hash FROM users_auth WHERE user_id=?";
                    String stored = null;

                    try (PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setInt(1, userId);
                        try (ResultSet rs = ps.executeQuery()) {
                            if (rs.next()) stored = rs.getString("password_hash");
                            else throw new IllegalStateException("User not found.");
                        }
                    }

                    if (!PasswordUtils.verifyPassword(cur, stored)) {
                        throw new IllegalArgumentException("Current password incorrect.");
                    }

                    String update = "UPDATE users_auth SET password_hash=? WHERE user_id=?";
                    try (PreparedStatement ps2 = conn.prepareStatement(update)) {
                        ps2.setString(1, PasswordUtils.hashPassword(n1));
                        ps2.setInt(2, userId);
                        ps2.executeUpdate();
                    }

                } catch (Exception ex) {
                    error = ex;
                }

                return null;
            }

            @Override
            protected void done() {
                if (error !=  null) {
                    JOptionPane.showMessageDialog(InstructorSettingsPanel.this,
                            "❌ Password change failed: " + error.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    JOptionPane.showMessageDialog(InstructorSettingsPanel.this,
                            "✔ Password changed successfully.");
                    txtCurrent.setText("");
                    txtNew.setText("");
                    txtNewConfirm.setText("");
                }
            }
        }.execute();
    }
}
