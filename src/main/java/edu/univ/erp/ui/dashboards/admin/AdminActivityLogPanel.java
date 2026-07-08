package edu.univ.erp.ui.dashboards.admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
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
import edu.univ.erp.utils.ExportUtils;

public class AdminActivityLogPanel extends JPanel {
    private static final Color PRIMARY_ACCENT = new Color(75, 140, 200);
    private static final Color BUTTON_SECONDARY = new Color(100, 180, 100);
    private static final Color BUTTON_TERTIARY = new Color(220, 160, 80);
    private static final Color BACKGROUND_LIGHT = Color.WHITE;
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font STATUS_FONT = new Font("Segoe UI", Font.ITALIC, 12);
    private static final Font TABLE_FONT = new Font("Segoe UI", Font.PLAIN, 14);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Dimension TEXT_FIELD_SIZE = new Dimension(220, 30);

    private final DefaultTableModel model;
    private final JTable table;
    private final JTextField txtKeyword = createStyledTextField();
    private final JButton btnSearch = createStyledButton("Search", PRIMARY_ACCENT);
    private final JButton btnRefresh = createStyledButton("Refresh", BUTTON_SECONDARY);
    private final JButton btnExport = createStyledButton("Export CSV", BUTTON_TERTIARY);
    private final JLabel lblStatus = new JLabel(" ", SwingConstants.CENTER);

    public AdminActivityLogPanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(BACKGROUND_LIGHT);
        setBorder(new EmptyBorder(15, 15, 15, 15)); 

        JLabel heading = new JLabel("Administrative Activity Logs", SwingConstants.LEFT);
        heading.setFont(TITLE_FONT);
        heading.setForeground(PRIMARY_ACCENT);
        
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(BACKGROUND_LIGHT);
        titlePanel.add(heading, BorderLayout.WEST);
        add(titlePanel, BorderLayout.NORTH);

        model = new DefaultTableModel(
                new String[]{"Log ID", "Admin", "Action Type", "Description", "Timestamp"},
                0
        ) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }
        };
        table = createStyledTable(model);

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220)));

        add(scrollPane, BorderLayout.CENTER);

        JPanel bottomBar = new JPanel(new BorderLayout(0, 5));
        bottomBar.setBackground(BACKGROUND_LIGHT);

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));
        controls.setBackground(BACKGROUND_LIGHT);
        
        controls.add(new JLabel("Filter Keyword:"));
        controls.add(txtKeyword);
        controls.add(btnSearch);
        controls.add(btnRefresh);
        controls.add(btnExport);

        bottomBar.add(controls, BorderLayout.NORTH);

        lblStatus.setFont(STATUS_FONT);
        bottomBar.add(lblStatus, BorderLayout.SOUTH);

        add(bottomBar, BorderLayout.SOUTH);

        btnSearch.addActionListener(e -> {
            String keyword = txtKeyword.getText().trim();
            AdminLogger.log(SessionManager.getUsername(), "SEARCH", "Searched admin logs for keyword: " + (keyword.isEmpty() ? "<none>" : keyword));
            loadLogs(keyword);
        });
        btnRefresh.addActionListener(e -> loadLogs(null));
        btnExport.addActionListener(e -> exportCSV());

        loadLogs(null);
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
        return tf;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(26);
        table.setFont(TABLE_FONT);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(230, 235, 240));
        table.setSelectionBackground(new Color(200, 220, 240));
        table.setFillsViewportHeight(true);
        table.setBorder(BorderFactory.createEmptyBorder());
        return table;
    }

    private void loadLogs(String keyword) {
        model.setRowCount(0);
        lblStatus.setText("Loading logs...");
        lblStatus.setForeground(Color.GRAY);

        final String searchKeyword = (keyword == null || keyword.isEmpty()) ? null : keyword.trim();

        new SwingWorker<Void, Object[]>() {
            Exception error = null;

            @Override
            protected Void doInBackground() {
                String base = "SELECT log_id, admin_username, action_type, action_description, action_time FROM admin_logs";
                String where = (searchKeyword == null) ?
                        "" : " WHERE admin_username LIKE ? OR action_type LIKE ? OR action_description LIKE ?";
                String order = " ORDER BY log_id DESC LIMIT 1000"; 
                String query = base + where + order;

                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(query)) {

                    if (searchKeyword != null) {
                        String like = "%" + searchKeyword + "%";
                        ps.setString(1, like);
                        ps.setString(2, like);
                        ps.setString(3, like);
                    }

                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            publish(new Object[]{
                                    rs.getInt("log_id"),
                                    rs.getString("admin_username"),
                                    rs.getString("action_type"),
                                    rs.getString("action_description"),
                                    rs.getTimestamp("action_time")
                            });
                        }
                    }

                } catch (Exception e) {
                    error = e;
                }
                return null;
            }

            @Override
            protected void process(java.util.List<Object[]> rows) {
                for (Object[] row : rows) model.addRow(row);
            }

            @Override
            protected void done() {
                if (error != null) {
                    lblStatus.setText("Error loading logs: " + error.getMessage());
                    lblStatus.setForeground(Color.RED);
                } else {
                    int rowCount = model.getRowCount();
                    if (rowCount == 1000) {
                        lblStatus.setText("Displaying top 1000 logs. Refine search.");
                        lblStatus.setForeground(new Color(255, 140, 0)); 
                    } else if (rowCount > 0) {
                        lblStatus.setText("Logs loaded successfully. Total: " + rowCount);
                        lblStatus.setForeground(new Color(0, 128, 0)); 
                    } else {
                        lblStatus.setText("No logs found.");
                        lblStatus.setForeground(PRIMARY_ACCENT); 
                    }
                }
            }
        }.execute();
    }

    private void exportCSV() {
        JFileChooser chooser = new JFileChooser();
        chooser.setSelectedFile(new File("admin_activity_logs_" + System.currentTimeMillis() + ".csv"));
        int result = chooser.showSaveDialog(this);

        if (result != JFileChooser.APPROVE_OPTION) return;
        final File outFile = chooser.getSelectedFile();

        new SwingWorker<Void, Void>() {
            Exception error = null;

            @Override
            protected Void doInBackground() {
                String sql = "SELECT log_id, admin_username, action_type, action_description, action_time " +
                             "FROM admin_logs ORDER BY log_id DESC";

                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    ExportUtils.exportToCSV(rs, outFile.getAbsolutePath());

                } catch (Exception ex) {
                    error = ex;
                }

                return null;
            }

            @Override
            protected void done() {
                if (error != null) {
                    Dialogs.error(AdminActivityLogPanel.this,
                            "Failed to export: " + error.getMessage(),
                            "Export Error");
                } else {
                    AdminLogger.log(SessionManager.getUsername(),
                            "EXPORT_SUCCESS",
                            "Exported full admin logs to CSV file: " + outFile.getName());

                    Dialogs.info(AdminActivityLogPanel.this,
                            "Export saved successfully to: " + outFile.getAbsolutePath(),
                            "Export Complete");
                }
            }
        }.execute();
    }
}