package edu.univ.erp.ui.dashboards.instructor;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JFrame;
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

public class GradeEntryPanel extends JFrame {
    private static final Logger logger = Logger.getLogger(GradeEntryPanel.class.getName());
    private JComboBox<String> cbCourse;
    private JTable table;
    private CustomGradeTableModel model;
    private JButton btnSave, btnLoad;
    private Map<String, Integer> courseSectionMap = new HashMap<>();
    private boolean maintenanceMode = false;

    public GradeEntryPanel() { this(-1, null); }

    public GradeEntryPanel(int sectionIdToOpen, String label) {
        setTitle("📘 Grade Entry – Instructor");
        setSize(900, 560);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout(8,8));

        JLabel lblTitle = new JLabel("📊 Grade Entry (By Course)", SwingConstants.CENTER);
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 18));
        add(lblTitle, BorderLayout.NORTH);

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(new JLabel("Select Course:"));
        cbCourse = new JComboBox<>();
        btnLoad = new JButton("🔍 Load Students");
        topPanel.add(cbCourse);
        topPanel.add(btnLoad);
        add(topPanel, BorderLayout.PAGE_START);

        model = new CustomGradeTableModel(new String[]{
                "Enrollment ID", "Roll No", "Student Name", "Quiz", "Midterm", "End Sem", "Final Score", "Final Grade"
        }, 0);

        table = new JTable(model);
        table.setRowHeight(24);
        table.getColumnModel().getColumn(0).setPreferredWidth(0);
        table.getColumnModel().getColumn(0).setMinWidth(0);
        table.getColumnModel().getColumn(0).setMaxWidth(0);
        add(new JScrollPane(table), BorderLayout.CENTER);

        btnSave = new JButton("💾 Save Grades");
        JPanel south = new JPanel();
        south.add(btnSave);
        add(south, BorderLayout.SOUTH);

        btnLoad.addActionListener(e -> {
            if (maintenanceMode) {
                loadStudents();
                return;
            }
            loadStudents();
        });

        model.addTableModelListener(e -> {
            if (maintenanceMode) {
                JOptionPane.showMessageDialog(this, "Maintenance Mode is ON. You cannot edit grades.");
                return;
            }
            if (e.getColumn() >= 3 && e.getColumn() <= 5) {
                computeFinalScoresInTable();
            }
        });

        btnSave.addActionListener(e -> {
            if (maintenanceMode) {
                JOptionPane.showMessageDialog(this, "Maintenance Mode is ON. You cannot save grades.");
                return;
            }
            saveGrades();
        });

        loadCourses();
        checkMaintenanceMode();

        if (sectionIdToOpen > 0 && label != null) {
            for (String k : courseSectionMap.keySet()) {
                if (courseSectionMap.get(k) == sectionIdToOpen) {
                    cbCourse.setSelectedItem(k);
                    break;
                }
            }
            loadStudents();
        }
    }

    private class CustomGradeTableModel extends DefaultTableModel {
        public CustomGradeTableModel(Object[] columnNames, int rowCount) {
            super(columnNames, rowCount);
        }

        @Override 
        public boolean isCellEditable(int r, int c) {
            if (maintenanceMode) return false;
            return c >= 3 && c <= 5;
        }

        @Override
        public Class<?> getColumnClass(int columnIndex) {
            if (columnIndex == 0) return Integer.class;
            if (columnIndex == 1) return String.class;
            if (columnIndex >= 3 && columnIndex <= 6) return Double.class;
            return super.getColumnClass(columnIndex);
        }
    }

    private void checkMaintenanceMode() {
        maintenanceMode = false;
        try (Connection conn = DatabaseManager.getErpConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT setting_value FROM settings WHERE setting_key='maintenance_mode' LIMIT 1");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                if ("ON".equalsIgnoreCase(rs.getString(1))) {
                    maintenanceMode = true;
                }
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "Failed to check maintenance mode", e);
        }

        if (maintenanceMode) {
            btnSave.setEnabled(false);
            JOptionPane.showMessageDialog(this, "Maintenance Mode is ON. Editing is disabled.");
        } else {
            btnSave.setEnabled(true);
        }
    }

    public void loadCourses() {
        cbCourse.removeAllItems();
        courseSectionMap.clear();
        new SwingWorker<Void, Void>() {
            Exception error;
            @Override protected Void doInBackground() {
                String sql = """
                    SELECT s.section_id, c.code, c.title, s.semester, s.year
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
                            String label = rs.getString("code") + " - " + rs.getString("title") + " (" + rs.getString("semester") + " " + rs.getInt("year") + ")";
                            courseSectionMap.put(label, rs.getInt("section_id"));
                        }
                    }
                } catch (SQLException ex) { error = ex; }
                return null;
            }
            @Override protected void done() {
                if (error != null) {
                    JOptionPane.showMessageDialog(GradeEntryPanel.this, "Failed to load courses.");
                } else {
                    for (String label : courseSectionMap.keySet()) cbCourse.addItem(label);
                }
            }
        }.execute();
    }

    private void loadStudents() {
        model.setRowCount(0);
        String selected = (String) cbCourse.getSelectedItem();
        if (selected == null) {
            JOptionPane.showMessageDialog(this, "Select a course.");
            return;
        }
        int sectionId = courseSectionMap.get(selected);
        new SwingWorker<Void, Void>() {
            Exception error;
            @Override protected Void doInBackground() {
                String sql = """
                    SELECT e.enrollment_id, s.roll_no, s.name,
                           COALESCE(g.quiz_score, 0.0),
                           COALESCE(g.midterm_score, 0.0),
                           COALESCE(g.endsem_score, 0.0),
                           COALESCE(g.final_score, 0.0),
                           g.final_grade
                    FROM enrollments e
                    JOIN students s ON e.user_id = s.user_id
                    LEFT JOIN grades g ON e.enrollment_id = g.enrollment_id
                    WHERE e.section_id = ? AND e.status = 'ENROLLED'
                    ORDER BY s.roll_no
                """;
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(sql)) {
                    ps.setInt(1, sectionId);
                    try (ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            model.addRow(new Object[]{
                                    rs.getInt(1),
                                    rs.getString(2),
                                    rs.getString(3),
                                    rs.getDouble(4),
                                    rs.getDouble(5),
                                    rs.getDouble(6),
                                    rs.getDouble(7),
                                    rs.getString(8)
                            });
                        }
                    }
                } catch (SQLException ex) { error = ex; }
                return null;
            }
            @Override protected void done() {
                if (error != null) {
                    JOptionPane.showMessageDialog(GradeEntryPanel.this, "Failed to load students.");
                } else {
                    computeFinalScoresInTable();
                }
            }
        }.execute();
    }

    private void computeFinalScoresInTable() {
        String selected = (String) cbCourse.getSelectedItem();
        if (selected == null) return;
        int sectionId = courseSectionMap.get(selected);

        double wQuiz = 0.20, wMid = 0.30, wEnd = 0.50;
        try (Connection conn = DatabaseManager.getErpConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT quiz_weight, mid_weight, endsem_weight FROM grade_weights WHERE section_id = ?")) {
            ps.setInt(1, sectionId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    wQuiz = rs.getDouble(1);
                    wMid = rs.getDouble(2);
                    wEnd = rs.getDouble(3);
                }
            }
        } catch (SQLException ignored) {}

        for (int r = 0; r < model.getRowCount(); r++) {
            double quiz = ((Number) model.getValueAt(r, 3)).doubleValue();
            double mid = ((Number) model.getValueAt(r, 4)).doubleValue();
            double end = ((Number) model.getValueAt(r, 5)).doubleValue();

            double finalScore = quiz * wQuiz + mid * wMid + end * wEnd;
            finalScore = Math.round(finalScore * 100.0) / 100.0;

            model.setValueAt(finalScore, r, 6);
            model.setValueAt(calcGrade(finalScore), r, 7);
        }
    }

    private void saveGrades() {
        String selected = (String) cbCourse.getSelectedItem();
        if (selected == null) return;
        int sectionId = courseSectionMap.get(selected);
        btnSave.setEnabled(false);

        double wQuiz = 0.20, wMid = 0.30, wEnd = 0.50;
        try (Connection conn = DatabaseManager.getErpConnection();
             PreparedStatement wps = conn.prepareStatement("SELECT quiz_weight, mid_weight, endsem_weight FROM grade_weights WHERE section_id = ?")) {
            wps.setInt(1, sectionId);
            try (ResultSet wrs = wps.executeQuery()) {
                if (wrs.next()) {
                    wQuiz = wrs.getDouble(1);
                    wMid = wrs.getDouble(2);
                    wEnd = wrs.getDouble(3);
                }
            }
        } catch (SQLException ignored) {}

        final double fwq = wQuiz, fwm = wMid, fwe = wEnd;

        new SwingWorker<Void, Void>() {
            Exception error;
            @Override protected Void doInBackground() {
                try (Connection conn = DatabaseManager.getErpConnection()) {
                    conn.setAutoCommit(false);
                    String upsert = """
                        INSERT INTO grades (enrollment_id, quiz_score, midterm_score, endsem_score, final_score, final_grade)
                        VALUES (?, ?, ?, ?, ?, ?)
                        ON DUPLICATE KEY UPDATE
                            quiz_score=VALUES(quiz_score),
                            midterm_score=VALUES(midterm_score),
                            endsem_score=VALUES(endsem_score),
                            final_score=VALUES(final_score),
                            final_grade=VALUES(final_grade)
                    """;

                    try (PreparedStatement ps = conn.prepareStatement(upsert)) {
                        for (int r = 0; r < model.getRowCount(); r++) {
                            int id = (Integer) model.getValueAt(r, 0);
                            double quiz = (Double) model.getValueAt(r, 3);
                            double mid = (Double) model.getValueAt(r, 4);
                            double end = (Double) model.getValueAt(r, 5);

                            double finalScore = quiz * fwq + mid * fwm + end * fwe;
                            finalScore = Math.round(finalScore * 100.0) / 100.0;
                            String grade = calcGrade(finalScore);

                            ps.setInt(1, id);
                            ps.setDouble(2, quiz);
                            ps.setDouble(3, mid);
                            ps.setDouble(4, end);
                            ps.setDouble(5, finalScore);
                            ps.setString(6, grade);
                            ps.addBatch();
                        }
                        ps.executeBatch();
                    }

                    conn.commit();
                } catch (SQLException ex) {
                    error = ex;
                }
                return null;
            }
            @Override protected void done() {
                btnSave.setEnabled(true);
                if (error != null) {
                    JOptionPane.showMessageDialog(GradeEntryPanel.this, "Failed to save grades.");
                } else {
                    JOptionPane.showMessageDialog(GradeEntryPanel.this, "Grades saved.");
                    loadStudents();
                }
            }
        }.execute();
    }

    private String calcGrade(double score) {
        if (score >= 90) return "A+";
        if (score >= 80) return "A";
        if (score >= 70) return "B+";
        if (score >= 60) return "B";
        if (score >= 50) return "C";
        if (score >= 40) return "D";
        return "F";
    }
}
