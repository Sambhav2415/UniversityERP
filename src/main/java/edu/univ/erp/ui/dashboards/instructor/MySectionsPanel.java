package edu.univ.erp.ui.dashboards.instructor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.table.DefaultTableModel;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.SessionManager;

public class MySectionsPanel extends JPanel {
    private static final Logger logger = Logger.getLogger(MySectionsPanel.class.getName());

    private JTable table;
    private DefaultTableModel model;
    private JButton btnViewStudents, btnGradeEntry, btnRefresh;

    public MySectionsPanel() {
        setLayout(new BorderLayout(8,8));
        setBackground(Color.WHITE);

        JLabel lbl = new JLabel("📘 My Sections", SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lbl, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{
                "Section ID", "Course Code", "Course Title", "Room", "Day/Time", "Enrolled Count"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(24);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnViewStudents = new JButton("👥 View Enrolled Students");
        btnGradeEntry = new JButton("🧮 Open Grade Entry");
        btnRefresh = new JButton("🔄 Refresh");

        JPanel bottom = new JPanel();
        bottom.add(btnViewStudents); bottom.add(btnGradeEntry); bottom.add(btnRefresh);
        add(bottom, BorderLayout.SOUTH);

        btnViewStudents.addActionListener(e -> showEnrolledStudents());
        btnGradeEntry.addActionListener(e -> openGradePanel());
        btnRefresh.addActionListener(e -> loadSections());

        loadSections();
    }

    public void loadSections() {
        model.setRowCount(0);
        new SwingWorker<Void, Void>() {
            Exception error;
            @Override protected Void doInBackground() {
                String sql = """
                    SELECT s.section_id, c.code, c.title, s.room, s.day_time, s.enrolled_count
                    FROM sections s
                    JOIN courses c ON s.course_id = c.course_id
                    WHERE s.instructor_id = ?
                """;
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, SessionManager.getUserId());
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            model.addRow(new Object[]{
                                    rs.getInt("section_id"),
                                    rs.getString("code"),
                                    rs.getString("title"),
                                    rs.getString("room"),
                                    rs.getString("day_time"),
                                    rs.getInt("enrolled_count")
                            });
                        }
                    }
                } catch (SQLException ex) { error = ex; logger.log(Level.WARNING, "loadSections failed", ex); }
                return null;
            }
            @Override protected void done() {
                if (error != null) JOptionPane.showMessageDialog(MySectionsPanel.this, "Failed to load sections: " + error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
            }
        }.execute();
    }

    private void showEnrolledStudents() {
        int row = table.getSelectedRow();
        if (row == -1) { JOptionPane.showMessageDialog(this, "Please select a section first."); return; }
        int sectionId = (Integer) model.getValueAt(row, 0);

        new SwingWorker<Void, Void>() {
            StringBuilder sb = new StringBuilder("👥 Enrolled Students:\n\n");
            Exception error;
            @Override protected Void doInBackground() {
                String sql = """
                    SELECT s.name, s.roll_no, s.program, s.year
                    FROM enrollments e
                    JOIN students s ON e.user_id = s.user_id
                    WHERE e.section_id = ?
                """;
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, sectionId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            sb.append(String.format("%s (%s) – %s Year %d%n",
                                    rs.getString("name"),
                                    rs.getString("roll_no"),
                                    rs.getString("program"),
                                    rs.getInt("year")));
                        }
                    }
                } catch (SQLException ex) { error = ex; logger.log(Level.WARNING, "showEnrolledStudents failed", ex); }
                return null;
            }
            @Override protected void done() {
                if (error != null) JOptionPane.showMessageDialog(MySectionsPanel.this, "Failed to load students: " + error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                else JOptionPane.showMessageDialog(MySectionsPanel.this, sb.toString(), "Enrolled Students", JOptionPane.INFORMATION_MESSAGE);
            }
        }.execute();
    }

    private void openGradePanel() {
        int row = table.getSelectedRow();
        GradeEntryPanel gep;
        if (row == -1) {
            GepFrame: try {
                gep = new GradeEntryPanel();
                gep.setVisible(true);
            } catch (Exception ex) { JOptionPane.showMessageDialog(this, "Please select a section or open Grade Entry from sidebar."); }
        } else {
            int sectionId = (Integer) model.getValueAt(row, 0);
            String label = String.valueOf(model.getValueAt(row, 1)) + " - " + String.valueOf(model.getValueAt(row,2));
            gep = new GradeEntryPanel(sectionId, label);
            gep.setVisible(true);
        }
    }
}
