package edu.univ.erp.ui.dashboards.admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.AdminLogger;
import edu.univ.erp.util.Dialogs;
import edu.univ.erp.util.SessionManager;
import edu.univ.erp.util.ValidationUtils;
public class SettingsPanel extends JPanel {
    private static final Color PRIMARY_ACCENT = new Color(75, 140, 200);
    private static final Color BUTTON_SAVE_COLOR = new Color(0, 150, 50);
    private static final Color BUTTON_DELETE_COLOR = new Color(200, 50, 50);
    private static final Color BUTTON_REFRESH_COLOR = new Color(150, 150, 150);
    private static final Color BACKGROUND_LIGHT = Color.WHITE;
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Dimension TEXT_FIELD_SIZE = new Dimension(220, 30);

    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField txtKey = createStyledTextField();
    private final JTextField txtValue = createStyledTextField();
    private final JButton btnSave = createStyledButton("Save / Update", BUTTON_SAVE_COLOR);
    private final JButton btnDelete = createStyledButton("Delete Selected", BUTTON_DELETE_COLOR);
    private final JButton btnRefresh = createStyledButton("Refresh", BUTTON_REFRESH_COLOR);
    private final JButton btnToggleMaintenance = createStyledButton("Toggle Maintenance Mode", PRIMARY_ACCENT);

    public SettingsPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND_LIGHT);
        setBorder(new EmptyBorder(15, 15, 15, 15));
        JLabel title = new JLabel("System Settings", SwingConstants.LEFT);
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_ACCENT);
        add(title, BorderLayout.NORTH);
        model = new DefaultTableModel(new String[]{"Key", "Value"}, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = createStyledTable(model);
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));
        add(scrollPane, BorderLayout.CENTER);

        JPanel input = new JPanel(new GridLayout(2, 2, 10, 10));
        input.setBackground(BACKGROUND_LIGHT);
        input.add(createLabel("Setting Key:"));
        input.add(txtKey);
        input.add(createLabel("Setting Value:"));
        input.add(txtValue);
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 15));
        actions.setBackground(BACKGROUND_LIGHT);
        actions.add(btnSave);
        actions.add(btnDelete);
        actions.add(btnRefresh);
        actions.add(btnToggleMaintenance);

        JPanel south = new JPanel(new BorderLayout(0, 10));
        south.setBackground(BACKGROUND_LIGHT);
        south.add(input, BorderLayout.NORTH);
        south.add(actions, BorderLayout.CENTER);

        add(south, BorderLayout.SOUTH);
        btnSave.addActionListener(e -> saveSetting());
        btnDelete.addActionListener(e -> deleteSelected());
        btnRefresh.addActionListener(e -> loadSettings());
        btnToggleMaintenance.addActionListener(e -> toggleMaintenanceMode());

        table.getSelectionModel().addListSelectionListener(e -> {
            if (!e.getValueIsAdjusting() && table.getSelectedRow() != -1) {
                int r = table.getSelectedRow();
                Object k = model.getValueAt(r, 0);
                Object v = model.getValueAt(r, 1);
                txtKey.setText(k != null ? k.toString() : "");
                txtValue.setText(v != null ? v.toString() : "");
            }
        });

        loadSettings();
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        return label;
    }

    private JButton createStyledButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 15, 8, 15));
        button.putClientProperty("JButton.buttonType", "roundRect");
        return button;
    }

    private JTextField createStyledTextField() {
        JTextField tf = new JTextField();
        tf.setFont(TABLE_FONT);
        tf.setPreferredSize(TEXT_FIELD_SIZE);
        tf.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(200, 200, 200)),
            BorderFactory.createEmptyBorder(5, 5, 5, 5)
        ));
        return tf;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(TABLE_FONT);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(230, 235, 240));
        table.setSelectionBackground(new Color(200, 220, 240)); // Light blue selection
        table.setFillsViewportHeight(true);
        return table;
    }
    private void loadSettings() {
        model.setRowCount(0);
        btnRefresh.setEnabled(false);

        new SwingWorker<Void, Void>() {
            Exception err = null;

            @Override
            protected Void doInBackground() {
                String sql = "SELECT setting_key, setting_value FROM settings ORDER BY setting_key";
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    while (rs.next()) {
                        String k = rs.getString("setting_key");
                        String v = rs.getString("setting_value");
                        model.addRow(new Object[]{k, v});
                    }
                } catch (Exception ex) {
                    err = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                btnRefresh.setEnabled(true);
                if (err != null) {
                    Dialogs.error(SettingsPanel.this, "Failed to load settings: " + err.getMessage(), "Load Error");
                }
            }
        }.execute();
    }
    private void saveSetting() {
        final String key = txtKey.getText().trim();
        final String value = txtValue.getText().trim();

        if (key.isEmpty()) {
            Dialogs.error(this, "Setting key cannot be empty.", "Validation");
            return;
        }
        if (!ValidationUtils.lengthBetween(key, 1, 100)) {
            Dialogs.error(this, "Key length must be 1-100 characters.", "Validation");
            return;
        }
        if (!ValidationUtils.lengthBetween(value, 0, 255)) {
            Dialogs.error(this, "Value too long (max 255 characters).", "Validation");
            return;
        }
        boolean exists = false;
        for (int i = 0; i < model.getRowCount(); i++) {
            Object k = model.getValueAt(i, 0);
            if (k != null && key.equals(k.toString())) { exists = true; break; }
        }
        if (exists && !Dialogs.confirm(this, "Key already exists. Overwrite?", "Confirm")) return;

        btnSave.setEnabled(false);
        new SwingWorker<Void, Void>() {
            Exception err = null;

            @Override
            protected Void doInBackground() {
                String sql = "REPLACE INTO settings (setting_key, setting_value, updated_at) VALUES (?, ?, NOW())";
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, key);
                    ps.setString(2, value);
                    ps.executeUpdate();
                } catch (Exception ex) {
                    err = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                btnSave.setEnabled(true);
                if (err != null) {
                    Dialogs.error(SettingsPanel.this, "Failed to save setting: " + err.getMessage(), "Save Error");
                } else {
                    AdminLogger.log(SessionManager.getUsername(), "SETTING_CHANGE", key + "=" + value);
                    Dialogs.info(SettingsPanel.this, "Setting saved.", "Success");
                    txtKey.setText("");
                    txtValue.setText("");
                    loadSettings();
                }
            }
        }.execute();
    }
    private void deleteSelected() {
        int r = table.getSelectedRow();
        if (r == -1) {
            Dialogs.error(this, "Select a setting to delete.", "Validation");
            return;
        }
        final String key = (String) model.getValueAt(r, 0);
        if (!Dialogs.confirm(this, "Permanently delete setting '" + key + "'?", "Confirm Delete")) return;

        btnDelete.setEnabled(false);
        new SwingWorker<Void, Void>() {
            Exception err = null;

            @Override
            protected Void doInBackground() {
                String sql = "DELETE FROM settings WHERE setting_key = ?";
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setString(1, key);
                    ps.executeUpdate();
                } catch (Exception ex) {
                    err = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                btnDelete.setEnabled(true);
                if (err != null) {
                    Dialogs.error(SettingsPanel.this, "Failed to delete setting: " + err.getMessage(), "Delete Error");
                } else {
                    AdminLogger.log(SessionManager.getUsername(), "DELETE_SETTING", key);
                    Dialogs.info(SettingsPanel.this, "Setting deleted.", "Success");
                    loadSettings();
                }
            }
        }.execute();
    }
    private void toggleMaintenanceMode() {
        btnToggleMaintenance.setEnabled(false);
        new SwingWorker<Void, Void>() {
            Exception err = null;
            String newMode = "OFF";

            @Override
            protected Void doInBackground() {
                try (Connection conn = DatabaseManager.getErpConnection()) {

                    String current = null;
                    try (PreparedStatement sel = conn.prepareStatement(
                            "SELECT setting_value FROM settings WHERE setting_key = 'maintenance_mode' LIMIT 1");
                         ResultSet rs = sel.executeQuery()) {
                        if (rs.next()) current = rs.getString(1);
                    }

                    newMode = "ON".equalsIgnoreCase(current) ? "OFF" : "ON";

                    try (PreparedStatement up = conn.prepareStatement(
                            "REPLACE INTO settings (setting_key, setting_value, updated_at) VALUES ('maintenance_mode', ?, NOW())")) {
                        up.setString(1, newMode);
                        up.executeUpdate();
                    }

                } catch (Exception ex) {
                    err = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                btnToggleMaintenance.setEnabled(true);
                if (err != null) {
                    Dialogs.error(SettingsPanel.this, "Error updating maintenance mode: " + err.getMessage(), "Error");
                } else {
                    AdminLogger.log(SessionManager.getUsername(), "SETTING_CHANGE", "maintenance_mode=" + newMode);
                    Dialogs.info(SettingsPanel.this, "Maintenance mode is now: " + newMode, "Success");
                    loadSettings();
                }
            }
        }.execute();
    }
}