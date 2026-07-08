package edu.univ.erp.ui.dashboards.student;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.border.EmptyBorder;
import javax.swing.border.MatteBorder;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.PasswordUtils;
import edu.univ.erp.util.SessionManager;

public class ProfilePanel extends JPanel {

    private static final Logger LOGGER = Logger.getLogger(ProfilePanel.class.getName());

    private static final Color PRIMARY_BLUE = new Color(51, 122, 183);
    private static final Color BACKGROUND_BLUE = new Color(240, 248, 255);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color SUCCESS_GREEN = new Color(76, 175, 80);
    private static final Color TEXT_GRAY = new Color(51, 51, 51);

    private static final Font HEADER_FONT = new Font("Arial", Font.BOLD, 18);
    private static final Font SUBHEADER_FONT = new Font("Arial", Font.BOLD, 16);
    private static final Font LABEL_FONT = new Font("Arial", Font.PLAIN, 14);
    private static final Font FIELD_FONT = new Font("Arial", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Arial", Font.BOLD, 14);

    private JTextField txtName;
    private JTextField txtEmail;

    private JPasswordField txtCurrentPwd;
    private JPasswordField txtNewPwd;
    private JPasswordField txtConfirmPwd;

    private JButton btnSaveProfile;
    private JButton btnChangePassword;

    private JLabel lblStatus;

    private boolean maintenanceMode = false;

    public ProfilePanel() {

        setLayout(new BorderLayout());
        setBackground(BACKGROUND_BLUE);

        JPanel topHeader = createHeaderBar();
        add(topHeader, BorderLayout.NORTH);

        JPanel mainContentWrapper = new JPanel(new GridBagLayout());
        mainContentWrapper.setBackground(BACKGROUND_BLUE);
        mainContentWrapper.setBorder(new EmptyBorder(30, 0, 30, 0));

        JPanel formsContainer = new JPanel();
        formsContainer.setLayout(new BoxLayout(formsContainer, BoxLayout.Y_AXIS));
        formsContainer.setBackground(BACKGROUND_BLUE);

        JPanel profileForm = createProfileForm();
        JPanel passwordForm = createPasswordForm();

        formsContainer.add(profileForm);
        formsContainer.add(Box.createVerticalStrut(20));
        formsContainer.add(passwordForm);
        formsContainer.add(Box.createVerticalGlue());

        GridBagConstraints gbcWrapper = new GridBagConstraints();
        gbcWrapper.anchor = GridBagConstraints.NORTH;
        gbcWrapper.fill = GridBagConstraints.NONE;
        gbcWrapper.weightx = 1.0;
        gbcWrapper.weighty = 1.0;
        mainContentWrapper.add(formsContainer, gbcWrapper);

        add(mainContentWrapper, BorderLayout.CENTER);

        lblStatus = new JLabel("", SwingConstants.CENTER);
        lblStatus.setFont(LABEL_FONT);
        lblStatus.setForeground(TEXT_GRAY);
        lblStatus.setBorder(new EmptyBorder(10, 0, 10, 0));
        add(lblStatus, BorderLayout.SOUTH);

        loadMaintenanceStatus();
        applyMaintenanceMode();
        hookMaintenanceListeners();

        reloadData();
    }

    private JPanel createHeaderBar() {
        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.setBackground(CARD_BACKGROUND);
        headerPanel.setBorder(new MatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));

        JLabel titleLabel = new JLabel("Student Profile");
        titleLabel.setFont(HEADER_FONT);
        titleLabel.setForeground(PRIMARY_BLUE);
        titleLabel.setBorder(new EmptyBorder(20, 40, 20, 40));

        headerPanel.add(titleLabel, BorderLayout.WEST);
        return headerPanel;
    }

    private JPanel createProfileForm() {
        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(CARD_BACKGROUND);
        formPanel.setBorder(new EmptyBorder(0, 0, 30, 0));
        formPanel.setMaximumSize(new Dimension(800, 250));

        JLabel subHeader = new JLabel("Personal Information");
        subHeader.setFont(SUBHEADER_FONT);
        subHeader.setForeground(PRIMARY_BLUE);
        subHeader.setBorder(new MatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));
        subHeader.setBorder(BorderFactory.createCompoundBorder(subHeader.getBorder(), new EmptyBorder(10, 40, 10, 40)));
        subHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(subHeader);

        JPanel fieldGrid = new JPanel(new GridBagLayout());
        fieldGrid.setBackground(CARD_BACKGROUND);
        fieldGrid.setBorder(new EmptyBorder(20, 40, 20, 40));
        fieldGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 20);
        gbc.anchor = GridBagConstraints.WEST;

        int labelWidth = 120;
        int fieldWidth = 300;

        gbc.gridx = 0; gbc.gridy = 0;
        fieldGrid.add(createLabel("Name:", labelWidth), gbc);

        gbc.gridx = 1;
        txtName = createStyledTextField(fieldWidth);
        fieldGrid.add(txtName, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        fieldGrid.add(createLabel("Email:", labelWidth), gbc);

        gbc.gridx = 1;
        txtEmail = createStyledTextField(fieldWidth);
        fieldGrid.add(txtEmail, gbc);

        formPanel.add(fieldGrid);

        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 40 + labelWidth, 10));
        buttonWrapper.setBackground(CARD_BACKGROUND);
        buttonWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnSaveProfile = new JButton("Save Profile");
        styleButton(btnSaveProfile, SUCCESS_GREEN, 170, 40);
        btnSaveProfile.addActionListener(e -> handleSaveProfileClick());
        buttonWrapper.add(btnSaveProfile);

        formPanel.add(buttonWrapper);
        return formPanel;
    }

    private JPanel createPasswordForm() {

        JPanel formPanel = new JPanel();
        formPanel.setLayout(new BoxLayout(formPanel, BoxLayout.Y_AXIS));
        formPanel.setBackground(CARD_BACKGROUND);
        formPanel.setBorder(new EmptyBorder(0, 0, 30, 0));
        formPanel.setMaximumSize(new Dimension(800, 300));

        JLabel subHeader = new JLabel("Change Password");
        subHeader.setFont(SUBHEADER_FONT);
        subHeader.setForeground(PRIMARY_BLUE);
        subHeader.setBorder(new MatteBorder(0, 0, 1, 0, new Color(220, 220, 220)));
        subHeader.setBorder(BorderFactory.createCompoundBorder(subHeader.getBorder(), new EmptyBorder(10, 40, 10, 40)));
        subHeader.setAlignmentX(Component.LEFT_ALIGNMENT);
        formPanel.add(subHeader);

        JPanel fieldGrid = new JPanel(new GridBagLayout());
        fieldGrid.setBackground(CARD_BACKGROUND);
        fieldGrid.setBorder(new EmptyBorder(20, 40, 20, 40));
        fieldGrid.setAlignmentX(Component.LEFT_ALIGNMENT);

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 0, 10, 20);
        gbc.anchor = GridBagConstraints.WEST;

        int labelWidth = 160;
        int fieldWidth = 300;

        gbc.gridx = 0; gbc.gridy = 0;
        fieldGrid.add(createLabel("Current Password:", labelWidth), gbc);

        gbc.gridx = 1;
        txtCurrentPwd = createPasswordField(fieldWidth);
        fieldGrid.add(txtCurrentPwd, gbc);

        gbc.gridx = 0; gbc.gridy = 1;
        fieldGrid.add(createLabel("New Password:", labelWidth), gbc);

        gbc.gridx = 1;
        txtNewPwd = createPasswordField(fieldWidth);
        fieldGrid.add(txtNewPwd, gbc);

        gbc.gridx = 0; gbc.gridy = 2;
        fieldGrid.add(createLabel("Confirm Password:", labelWidth), gbc);

        gbc.gridx = 1;
        txtConfirmPwd = createPasswordField(fieldWidth);
        fieldGrid.add(txtConfirmPwd, gbc);

        formPanel.add(fieldGrid);

        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.LEFT, 40 + labelWidth, 10));
        buttonWrapper.setBackground(CARD_BACKGROUND);
        buttonWrapper.setAlignmentX(Component.LEFT_ALIGNMENT);

        btnChangePassword = new JButton("Change Password");
        styleButton(btnChangePassword, PRIMARY_BLUE, 200, 40);
        btnChangePassword.addActionListener(e -> handleChangePasswordClick());
        buttonWrapper.add(btnChangePassword);

        formPanel.add(buttonWrapper);

        return formPanel;
    }

    private JLabel createLabel(String text, int preferredWidth) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_GRAY);
        label.setPreferredSize(new Dimension(preferredWidth, 30));
        label.setHorizontalAlignment(SwingConstants.RIGHT);
        return label;
    }

    private JTextField createStyledTextField(int preferredWidth) {
        JTextField field = new JTextField();
        field.setFont(FIELD_FONT);
        field.setForeground(TEXT_GRAY);
        field.setPreferredSize(new Dimension(preferredWidth + 120, 30));
        field.setMinimumSize(new Dimension(preferredWidth + 120, 30));
        field.setMaximumSize(new Dimension(500, 30));
        field.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        return field;
    }

    private JPasswordField createPasswordField(int preferredWidth) {
        JPasswordField field = new JPasswordField();
        field.setFont(FIELD_FONT);
        field.setForeground(TEXT_GRAY);
        field.setPreferredSize(new Dimension(preferredWidth + 120, 30));
        field.setMinimumSize(new Dimension(preferredWidth + 120, 30));
        field.setMaximumSize(new Dimension(500, 30));
        field.setBorder(BorderFactory.createLineBorder(new Color(200, 200, 200)));
        return field;
    }

    private void styleButton(JButton button, Color background, int width, int height) {
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFont(BUTTON_FONT);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(width, height));
        button.setBorder(BorderFactory.createEmptyBorder(5, 15, 5, 15));
        button.setCursor(new java.awt.Cursor(java.awt.Cursor.HAND_CURSOR));
    }

    // -------------------------- MAINTENANCE MODE ------------------------------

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

    private void applyMaintenanceMode() {
        boolean editable = !maintenanceMode;

        txtName.setEditable(editable);
        txtEmail.setEditable(editable);

        txtCurrentPwd.setEditable(editable);
        txtNewPwd.setEditable(editable);
        txtConfirmPwd.setEditable(editable);

        btnSaveProfile.setEnabled(editable);
        btnChangePassword.setEnabled(editable);
    }

    private void showMaintenanceBannerIfNeeded() {
        if (maintenanceMode) {
            showError("System is in Maintenance Mode. Editing disabled.");
        }
    }

    private void hookMaintenanceListeners() {
        txtName.addCaretListener(e -> showMaintenanceBannerIfNeeded());
        txtEmail.addCaretListener(e -> showMaintenanceBannerIfNeeded());
        txtCurrentPwd.addCaretListener(e -> showMaintenanceBannerIfNeeded());
        txtNewPwd.addCaretListener(e -> showMaintenanceBannerIfNeeded());
        txtConfirmPwd.addCaretListener(e -> showMaintenanceBannerIfNeeded());
    }

    private void handleSaveProfileClick() {
        if (maintenanceMode) {
            showMaintenanceBannerIfNeeded();
            return;
        }
        updateProfile();
    }

    private void handleChangePasswordClick() {
        if (maintenanceMode) {
            showMaintenanceBannerIfNeeded();
            return;
        }
        changePassword();
    }

    // ----------------------- EXISTING DB LOGIC --------------------------

    public void reloadData() {
        lblStatus.setText("Loading profile...");
        SwingUtilities.invokeLater(() -> {
            String sql = "SELECT name, email FROM students WHERE user_id = ?";

            try (Connection conn = DatabaseManager.getErpConnection();
                 PreparedStatement ps = conn.prepareStatement(sql)) {

                ps.setInt(1, SessionManager.getUserId());

                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        txtName.setText(rs.getString("name"));
                        txtEmail.setText(rs.getString("email"));
                        lblStatus.setText("Profile loaded.");
                    } else {
                        lblStatus.setText("Error: Student profile record not found.");
                    }
                }
            } catch (SQLException ex) {
                LOGGER.log(Level.SEVERE, "Database error during profile load: " + ex.getMessage(), ex);
                lblStatus.setText("Database error: Could not load profile.");
            }
        });
    }

    private void updateProfile() {
        String name = txtName.getText().trim();
        String email = txtEmail.getText().trim();
        int userId = SessionManager.getUserId();

        if (name.isEmpty() || email.isEmpty()) {
            showError("Name and Email fields cannot be empty.");
            return;
        }

        try (Connection conn = DatabaseManager.getErpConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "UPDATE students SET name = ?, email = ?, updated_at = CURRENT_TIMESTAMP() WHERE user_id = ?")) {

            ps.setString(1, name);
            ps.setString(2, email);
            ps.setInt(3, userId);

            int rows = ps.executeUpdate();
            if (rows > 0) {
                showSuccess("Profile updated successfully!");
            } else {
                showError("Update failed: User not found.");
            }

        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Database error during profile update: " + ex.getMessage(), ex);
            showError("Database error during profile update.");
        }
    }

    private void changePassword() {
        String cur = new String(txtCurrentPwd.getPassword());
        String n1 = new String(txtNewPwd.getPassword());
        String n2 = new String(txtConfirmPwd.getPassword());

        if (cur.isBlank() || n1.isBlank() || n2.isBlank()) {
            showError("All password fields are required.");
            return;
        }

        if (!n1.equals(n2)) {
            showError("New passwords do not match.");
            return;
        }

        if (n1.length() < 6) {
            showError("New password must be at least 6 characters.");
            return;
        }

        int uid = SessionManager.getUserId();

        try (Connection conn = DatabaseManager.getAuthConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT password_hash FROM users_auth WHERE user_id = ?")) {

            ps.setInt(1, uid);

            try (ResultSet rs = ps.executeQuery()) {
                if (!rs.next()) {
                    showError("User authentication record not found.");
                    return;
                }

                String storedHash = rs.getString("password_hash");

                if (!PasswordUtils.verifyPassword(cur, storedHash)) {
                    showError("Current password incorrect.");
                    return;
                }
            }

            String newHash = PasswordUtils.hashPassword(n1);

            try (PreparedStatement ps2 = conn.prepareStatement(
                    "UPDATE users_auth SET password_hash = ? WHERE user_id = ?")) {

                ps2.setString(1, newHash);
                ps2.setInt(2, uid);
                ps2.executeUpdate();

                showSuccess("Password changed successfully.");

                txtCurrentPwd.setText("");
                txtNewPwd.setText("");
                txtConfirmPwd.setText("");
            }

        } catch (SQLException ex) {
            LOGGER.log(Level.SEVERE, "Database error during password change: " + ex.getMessage(), ex);
            showError("Database error during password change.");
        }
    }

    private void showSuccess(String message) {
        lblStatus.setForeground(SUCCESS_GREEN);
        lblStatus.setText(message);
    }

    private void showError(String message) {
        lblStatus.setForeground(Color.RED);
        lblStatus.setText(message);
    }
}
