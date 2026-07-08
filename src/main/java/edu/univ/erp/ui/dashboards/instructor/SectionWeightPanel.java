package edu.univ.erp.ui.dashboards.instructor;

import java.awt.BorderLayout;
import java.awt.Color;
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
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JSeparator;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.SessionManager;

public class SectionWeightPanel extends JPanel {

    private static final Logger logger = Logger.getLogger(SectionWeightPanel.class.getName());
    private static final Color PRIMARY_ACCENT = new Color(50, 120, 180);
    private static final Color BACKGROUND_LIGHT = new Color(245, 247, 250);
    private static final Color HEADER_BG = Color.WHITE;
    private static final Color BUTTON_SAVE_COLOR = new Color(40, 167, 69);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);

    private JComboBox<String> cbSection;
    private JTextField tfQuizWeight, tfMidWeight, tfEndWeight;
    private JButton btnSave;
    private Map<String, Integer> sectionMap = new HashMap<>();
    private boolean maintenanceMode = false;

    public SectionWeightPanel() {

        setLayout(new BorderLayout(0, 25));
        setBackground(BACKGROUND_LIGHT);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(HEADER_BG);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        titlePanel.putClientProperty("FlatLaf.style", "arc: 15");

        JLabel title = new JLabel("Grade Weight Settings", SwingConstants.LEFT);
        title.setFont(HEADER_FONT);
        title.setForeground(PRIMARY_ACCENT.darker());
        titlePanel.add(title, BorderLayout.WEST);
        add(titlePanel, BorderLayout.NORTH);

        JPanel formPanel = createFormPanel();
        add(formPanel, BorderLayout.CENTER);

        btnSave = createStyledButton("Save Weights", BUTTON_SAVE_COLOR);
        btnSave.setPreferredSize(new Dimension(200, 45));

        JPanel buttonWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER));
        buttonWrapper.setBackground(BACKGROUND_LIGHT);
        buttonWrapper.add(btnSave);
        add(buttonWrapper, BorderLayout.SOUTH);

        cbSection.addActionListener(e -> loadWeights());
        btnSave.addActionListener(e -> handleSaveClick());

        loadMaintenanceStatus();
        loadSections();
        applyMaintenanceMode();
    }

    private JPanel createFormPanel() {
        JPanel form = new JPanel(new GridBagLayout());
        form.setBackground(HEADER_BG);
        form.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(Color.LIGHT_GRAY.brighter(), 1),
                new EmptyBorder(25, 25, 25, 25)
        ));
        form.putClientProperty("FlatLaf.style", "arc: 15");

        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(10, 10, 10, 10);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        int row = 0;

        gbc.gridx = 0;
        gbc.gridy = row;
        gbc.weightx = 0.3;
        form.add(createLabel("Select Section:"), gbc);

        gbc.gridx = 1;
        gbc.weightx = 0.7;
        cbSection = new JComboBox<>();
        cbSection.setFont(LABEL_FONT);
        cbSection.setPreferredSize(new Dimension(300, 35));
        form.add(cbSection, gbc);
        row++;

        gbc.gridwidth = 2;
        gbc.gridx = 0;
        gbc.gridy = row++;
        form.add(new JSeparator(SwingConstants.HORIZONTAL), gbc);
        gbc.gridwidth = 1;

        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(createLabel("Quiz Weight (0.0 – 1.0):"), gbc);

        gbc.gridx = 1;
        tfQuizWeight = createTextField();
        form.add(tfQuizWeight, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(createLabel("Midterm Weight (0.0 – 1.0):"), gbc);

        gbc.gridx = 1;
        tfMidWeight = createTextField();
        form.add(tfMidWeight, gbc);
        row++;

        gbc.gridx = 0;
        gbc.gridy = row;
        form.add(createLabel("End Sem Weight (0.0 – 1.0):"), gbc);

        gbc.gridx = 1;
        tfEndWeight = createTextField();
        form.add(tfEndWeight, gbc);
        row++;

        gbc.gridy = row;
        gbc.weighty = 1.0;
        form.add(new JLabel(), gbc);

        return form;
    }

    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text);
        label.setFont(LABEL_FONT);
        label.setForeground(PRIMARY_ACCENT.darker().darker());
        return label;
    }

    private JTextField createTextField() {
        JTextField field = new JTextField();
        field.setFont(LABEL_FONT);
        field.setPreferredSize(new Dimension(300, 35));
        field.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY, 1));
        field.addActionListener(e -> showMaintenanceBannerIfNeeded());
        field.addCaretListener(e -> showMaintenanceBannerIfNeeded());
        return field;
    }

    private JButton createStyledButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 25, 10, 25));
        button.putClientProperty("JButton.buttonType", "roundRect");
        button.putClientProperty("FlatLaf.style", "arc: 10");
        return button;
    }

    private void loadMaintenanceStatus() {
        try (Connection conn = DatabaseManager.getErpConnection();
             PreparedStatement ps = conn.prepareStatement(
                     "SELECT setting_value FROM settings WHERE setting_key='maintenance_mode' LIMIT 1");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) maintenanceMode = "ON".equalsIgnoreCase(rs.getString(1));
        } catch (Exception e) {
            maintenanceMode = false;
        }
    }

    private void applyMaintenanceMode() {
        boolean editable = !maintenanceMode;

        tfQuizWeight.setEditable(editable);
        tfMidWeight.setEditable(editable);
        tfEndWeight.setEditable(editable);
        btnSave.setEnabled(editable);
    }

    private void showMaintenanceBannerIfNeeded() {
        if (maintenanceMode) {
            JOptionPane.showMessageDialog(this,
                    "System is in Maintenance Mode.\nEditing is disabled.",
                    "Maintenance Mode Active",
                    JOptionPane.WARNING_MESSAGE);
        }
    }

    private void loadSections() {
        sectionMap.clear();
        cbSection.removeAllItems();

        new SwingWorker<Void, Void>() {
            Exception error;

            @Override
            protected Void doInBackground() {
                String sql = """
                        SELECT s.section_id, c.code, c.title
                        FROM sections s
                        JOIN courses c ON s.course_id = c.course_id
                        WHERE s.instructor_id = ?
                        ORDER BY c.code
                        """;
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, SessionManager.getUserId());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            String label = rs.getString("code") + " - " + rs.getString("title");
                            sectionMap.put(label, rs.getInt("section_id"));
                        }
                    }
                } catch (SQLException ex) {
                    error = ex;
                    logger.log(Level.WARNING, "loadSections failed", ex);
                }
                return null;
            }

            @Override
            protected void done() {
                if (error != null) {
                    JOptionPane.showMessageDialog(SectionWeightPanel.this,
                            "Failed to load sections: " + error.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    sectionMap.keySet().forEach(cbSection::addItem);
                    if (cbSection.getItemCount() > 0) {
                        cbSection.setSelectedIndex(0);
                        loadWeights();
                    } else {
                        tfQuizWeight.setText("");
                        tfMidWeight.setText("");
                        tfEndWeight.setText("");
                    }
                }
            }
        }.execute();
    }

    private void loadWeights() {
        String sel = (String) cbSection.getSelectedItem();
        if (sel == null) return;

        int sectionId = sectionMap.get(sel);

        new SwingWorker<Void, Void>() {
            Exception error;

            @Override
            protected Void doInBackground() {
                String sql = "SELECT quiz_weight, mid_weight, endsem_weight FROM grade_weights WHERE section_id = ?";
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, sectionId);
                    try (ResultSet rs = ps.executeQuery()) {
                        if (rs.next()) {
                            tfQuizWeight.setText(String.valueOf(rs.getDouble("quiz_weight")));
                            tfMidWeight.setText(String.valueOf(rs.getDouble("mid_weight")));
                            tfEndWeight.setText(String.valueOf(rs.getDouble("endsem_weight")));
                        } else {
                            tfQuizWeight.setText("0.20");
                            tfMidWeight.setText("0.30");
                            tfEndWeight.setText("0.50");
                        }
                    }
                } catch (SQLException ex) {
                    error = ex;
                    logger.log(Level.WARNING, "loadWeights failed", ex);
                }
                return null;
            }

            @Override
            protected void done() {
                if (error != null)
                    JOptionPane.showMessageDialog(SectionWeightPanel.this,
                            "Failed to load weights: " + error.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
            }
        }.execute();
    }

    private void handleSaveClick() {
        if (maintenanceMode) {
            showMaintenanceBannerIfNeeded();
            return;
        }
        saveWeights();
    }

    private void saveWeights() {
        String sel = (String) cbSection.getSelectedItem();
        if (sel == null) {
            JOptionPane.showMessageDialog(this, "Select a section first.");
            return;
        }

        int sectionId = sectionMap.get(sel);

        double wQ, wM, wE;
        try {
            wQ = Double.parseDouble(tfQuizWeight.getText().trim());
            wM = Double.parseDouble(tfMidWeight.getText().trim());
            wE = Double.parseDouble(tfEndWeight.getText().trim());
        } catch (NumberFormatException ex) {
            JOptionPane.showMessageDialog(this, "Weights must be numeric between 0.0 and 1.0.",
                    "Input Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (wQ < 0 || wM < 0 || wE < 0 || wQ > 1 || wM > 1 || wE > 1) {
            JOptionPane.showMessageDialog(this,
                    "Each weight must be between 0.0 and 1.0.",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        if (Math.abs((wQ + wM + wE) - 1.0) > 0.001) {
            JOptionPane.showMessageDialog(this,
                    "Total weight must equal 1.0 (currently " + String.format("%.2f", wQ + wM + wE) + ")",
                    "Validation Error", JOptionPane.ERROR_MESSAGE);
            return;
        }

        btnSave.setEnabled(false);

        new SwingWorker<Void, Void>() {
            Exception error;

            @Override
            protected Void doInBackground() {
                String sql = """
                        INSERT INTO grade_weights (section_id, quiz_weight, mid_weight, endsem_weight, updated_by)
                        VALUES (?,?,?,?,?)
                        ON DUPLICATE KEY UPDATE
                        quiz_weight = VALUES(quiz_weight),
                        mid_weight = VALUES(mid_weight),
                        endsem_weight = VALUES(endsem_weight),
                        updated_by = VALUES(updated_by)
                        """;
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, sectionId);
                    ps.setDouble(2, wQ);
                    ps.setDouble(3, wM);
                    ps.setDouble(4, wE);
                    ps.setInt(5, SessionManager.getUserId());
                    ps.executeUpdate();
                } catch (SQLException ex) {
                    error = ex;
                    logger.log(Level.WARNING, "saveWeights failed", ex);
                }
                return null;
            }

            @Override
            protected void done() {
                btnSave.setEnabled(true);
                if (error != null)
                    JOptionPane.showMessageDialog(SectionWeightPanel.this,
                            "Failed to save weights: " + error.getMessage(),
                            "Error", JOptionPane.ERROR_MESSAGE);
                else
                    JOptionPane.showMessageDialog(SectionWeightPanel.this,
                            "Weights Saved Successfully!");
            }
        }.execute();
    }
}
