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
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Vector;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.SessionManager;

public class AssignedCoursesPanel extends JPanel {
    private static final Logger logger = Logger.getLogger(AssignedCoursesPanel.class.getName());
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font TABLE_HEADER_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font TABLE_CELL_FONT = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 13);
    private static final Color PRIMARY_ACCENT = new Color(50, 120, 180);
    private static final Color BACKGROUND_LIGHT = new Color(245, 247, 250);
    private static final Color HEADER_BG = java.awt.Color.WHITE;
    private static final Color BUTTON_GRADES = new Color(255, 193, 7);
    private static final Color BUTTON_EDIT = new Color(25, 135, 84);
    private static final Color BUTTON_REFRESH = PRIMARY_ACCENT.brighter();
    private JTable table;
    private DefaultTableModel model;
    private JButton btnOpenGrades, btnEditDetails, btnRefresh;
    private volatile boolean maintenanceMode = false;

    public AssignedCoursesPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BACKGROUND_LIGHT);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(HEADER_BG);
        titlePanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));
        titlePanel.putClientProperty("FlatLaf.style", "arc: 15");

        JLabel lbl = new JLabel("Assigned Courses", SwingConstants.LEFT);
        lbl.setFont(HEADER_FONT);
        lbl.setForeground(PRIMARY_ACCENT.darker());
        titlePanel.add(lbl, BorderLayout.WEST);

        JPanel rightWrap = new JPanel(new FlowLayout(FlowLayout.RIGHT, 10, 0));
        rightWrap.setBackground(HEADER_BG);

        btnRefresh = createStyledButton("Refresh Data", BUTTON_REFRESH);
        btnRefresh.addActionListener(e -> {
            loadMaintenanceStatus();
            applyMaintenanceMode();
            loadAssignedCourses();
        });
        rightWrap.add(btnRefresh);

        titlePanel.add(rightWrap, BorderLayout.EAST);

        add(titlePanel, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{
                "Course Code", "Course Title", "Section ID", "Room", "Day/Time", "Semester", "Year", "Add Deadline", "Drop Deadline"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 2 || columnIndex == 6) return Integer.class;
                return super.getColumnClass(columnIndex);
            }
        };

        table = new JTable(model);
        setupTableStyle();

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(java.awt.Color.LIGHT_GRAY, 1));
        scrollPane.getViewport().setBackground(java.awt.Color.WHITE);

        btnOpenGrades = createStyledButton("Grade Entry", BUTTON_GRADES);
        btnEditDetails = createStyledButton("Edit Details", BUTTON_EDIT);

        btnOpenGrades.addActionListener(e -> {
            if (maintenanceMode) {
                // showMaintenanceBanner();
                return;
            }
            openGradeEntry();
        });

        btnEditDetails.addActionListener(e -> {
            if (maintenanceMode) {
                // showMaintenanceBanner();
                return;
            }
            editCourseDetails();
        });

        JPanel bottomActions = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 0));
        bottomActions.setBackground(BACKGROUND_LIGHT);
        bottomActions.add(btnOpenGrades);
        bottomActions.add(btnEditDetails);

        add(scrollPane, BorderLayout.CENTER);
        add(bottomActions, BorderLayout.SOUTH);

        loadMaintenanceStatus();
        applyMaintenanceMode();
        loadAssignedCourses();
    }

    private JButton createStyledButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(background);
        button.setForeground(java.awt.Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.putClientProperty("JButton.buttonType", "roundRect");
        return button;
    }

    private void setupTableStyle() {
        table.setRowHeight(30);
        table.setFont(TABLE_CELL_FONT);
        table.setSelectionBackground(PRIMARY_ACCENT.brighter());
        table.setSelectionForeground(java.awt.Color.WHITE);
        table.setGridColor(new Color(230, 230, 230));
        JTableHeader header = table.getTableHeader();
        header.setFont(TABLE_HEADER_FONT);
        header.setBackground(PRIMARY_ACCENT);
        header.setForeground(java.awt.Color.WHITE);
        header.setPreferredSize(new Dimension(1, 35));
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(SwingConstants.CENTER);
        table.getColumnModel().getColumn(2).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(6).setCellRenderer(centerRenderer);
        table.getColumnModel().getColumn(2).setPreferredWidth(50);
    }

    public void loadAssignedCourses() {
        btnRefresh.setEnabled(false);
        model.setRowCount(0);

        new SwingWorker<Vector<Object[]>, Void>() {
            Exception error = null;

            @Override
            protected Vector<Object[]> doInBackground() {
                Vector<Object[]> rows = new Vector<>();
                String sql = """
                    SELECT c.code, c.title, s.section_id, s.room, s.day_time, s.semester, s.year, s.add_deadline, s.drop_deadline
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
                            Date addDeadlineObj = rs.getDate("add_deadline");
                            Date dropDeadlineObj = rs.getDate("drop_deadline");
                            Object[] row = new Object[]{
                                rs.getString("code"),
                                rs.getString("title"),
                                rs.getInt("section_id"),
                                rs.getString("room"),
                                rs.getString("day_time"),
                                rs.getString("semester"),
                                rs.getInt("year"),
                                addDeadlineObj != null ? addDeadlineObj.toString() : "",
                                dropDeadlineObj != null ? dropDeadlineObj.toString() : ""
                            };
                            rows.add(row);
                        }
                    }
                } catch (SQLException ex) {
                    error = ex;
                    logger.log(Level.WARNING, "Failed to load assigned courses", ex);
                }
                return rows;
            }

            @Override
            protected void done() {
                try {
                    Vector<Object[]> rows = get();
                    for (Object[] r : rows) model.addRow(r);
                } catch (Exception ex) {
                    if (error == null) error = ex;
                } finally {
                    btnRefresh.setEnabled(true);
                    if (error != null) {
                        JOptionPane.showMessageDialog(AssignedCoursesPanel.this,
                            "Error loading courses: " + error.getMessage(),
                            "Data Loading Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }
        }.execute();
    }

    private void openGradeEntry() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a course row first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String courseCode = String.valueOf(model.getValueAt(row, 0));
        String courseTitle = String.valueOf(model.getValueAt(row, 1));
        int sectionId = (Integer) model.getValueAt(row, 2);
        GradeEntryDialog gradeDialog = new GradeEntryDialog(
            (java.awt.Frame) SwingUtilities.getWindowAncestor(this),
            sectionId,
            courseCode,
            courseTitle
        );
        gradeDialog.setVisible(true);
    }

    private void editCourseDetails() {
        int row = table.getSelectedRow();
        if (row == -1) {
            JOptionPane.showMessageDialog(this, "Please select a course row first.", "Selection Required", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String courseCode = String.valueOf(model.getValueAt(row, 0));
        String courseTitle = String.valueOf(model.getValueAt(row, 1));
        int sectionId = (Integer) model.getValueAt(row, 2);
        String currentRoom = String.valueOf(model.getValueAt(row, 3));
        String currentDayTime = String.valueOf(model.getValueAt(row, 4));
        String currentAddDeadline = String.valueOf(model.getValueAt(row, 7));
        String currentDropDeadline = String.valueOf(model.getValueAt(row, 8));
        EditCourseDialog editDialog = new EditCourseDialog(
            (java.awt.Frame) SwingUtilities.getWindowAncestor(this),
            sectionId,
            courseCode,
            courseTitle,
            currentRoom,
            currentDayTime,
            currentAddDeadline,
            currentDropDeadline
        );
        editDialog.addWindowListener(new java.awt.event.WindowAdapter() {
            @Override public void windowClosed(java.awt.event.WindowEvent e) { loadAssignedCourses(); }
        });
        editDialog.setVisible(true);
    }

    private void loadMaintenanceStatus() {
        try (Connection conn = DatabaseManager.getErpConnection();
             PreparedStatement ps = conn.prepareStatement("SELECT setting_value FROM settings WHERE setting_key='maintenance_mode' LIMIT 1");
             ResultSet rs = ps.executeQuery()) {
            if (rs.next()) maintenanceMode = "ON".equalsIgnoreCase(rs.getString(1));
            else maintenanceMode = false;
        } catch (Exception e) {
            maintenanceMode = false;
            logger.log(Level.WARNING, "Failed to read maintenance flag", e);
        }
    }

    private void applyMaintenanceMode() {
        btnOpenGrades.setEnabled(!maintenanceMode);
        btnEditDetails.setEnabled(!maintenanceMode);
    }

    private void showMaintenanceBanner() {
        JOptionPane.showMessageDialog(this,
            "System is currently under Maintenance. Editing and grade entry are disabled for instructors.",
            "Maintenance Mode Active",
            JOptionPane.WARNING_MESSAGE);
    }

    class GradeEntryDialog extends javax.swing.JDialog {
        private final int sectionId;
        private final String courseCode;
        private CustomGradeTableModel gradeModel;
        private JTable gradeTable;
        private javax.swing.JButton btnSaveGrades;
        private final String[] GRADE_COLUMNS = {
            "Enrollment ID", "Roll No", "Student Name", "Quiz Score", "Midterm Score", "Endsem Score", "Final Score", "Final Grade"
        };

        public GradeEntryDialog(java.awt.Frame parent, int sectionId, String courseCode, String courseTitle) {
            super(parent, "Grade Entry: " + courseCode + " - " + courseTitle + " (Section ID: " + sectionId + ")", true);
            this.sectionId = sectionId;
            this.courseCode = courseCode;
            setSize(1000, 600);
            setMinimumSize(new Dimension(800, 400));
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout(10, 10));
            ((JPanel)getContentPane()).setBorder(new EmptyBorder(10, 10, 10, 10));
            setBackground(BACKGROUND_LIGHT);
            gradeModel = new CustomGradeTableModel(GRADE_COLUMNS, 0);
            gradeTable = new JTable(gradeModel);
            gradeTable.getColumnModel().getColumn(0).setPreferredWidth(0);
            gradeTable.getColumnModel().getColumn(0).setMinWidth(0);
            gradeTable.getColumnModel().getColumn(0).setMaxWidth(0);
            setupGradeTableStyle(gradeTable);
            JScrollPane scrollPane = new JScrollPane(gradeTable);
            scrollPane.setBorder(BorderFactory.createLineBorder(java.awt.Color.LIGHT_GRAY, 1));
            gradeTable.getModel().addTableModelListener(e -> {
                if (e.getType() == javax.swing.event.TableModelEvent.UPDATE && e.getColumn() >= 3 && e.getColumn() <= 5) computeFinalScoresInTable();
            });
            btnSaveGrades = createStyledButton("Save All Grades", new Color(40, 167, 69));
            btnSaveGrades.addActionListener(e -> {
                loadMaintenanceStatus();
                if (maintenanceMode) { showMaintenanceBanner(); return; }
                saveGrades();
            });
            JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
            bottomPanel.setBackground(BACKGROUND_LIGHT);
            bottomPanel.add(btnSaveGrades);
            add(scrollPane, BorderLayout.CENTER);
            add(bottomPanel, BorderLayout.SOUTH);
            loadGrades();
        }

        private void setupGradeTableStyle(JTable table) {
            table.setRowHeight(28);
            table.setFont(TABLE_CELL_FONT);
            table.setSelectionBackground(PRIMARY_ACCENT.brighter());
            table.setSelectionForeground(java.awt.Color.WHITE);
            DefaultTableCellRenderer rightRenderer = new DefaultTableCellRenderer();
            rightRenderer.setHorizontalAlignment(SwingConstants.RIGHT);
            for (int i = 3; i < GRADE_COLUMNS.length; i++) table.getColumnModel().getColumn(i).setCellRenderer(rightRenderer);
            JTableHeader header = table.getTableHeader();
            header.setFont(TABLE_HEADER_FONT);
            header.setBackground(PRIMARY_ACCENT.darker());
            header.setForeground(java.awt.Color.WHITE);
        }

        private class CustomGradeTableModel extends DefaultTableModel {
            public CustomGradeTableModel(Object[] columnNames, int rowCount) { super(columnNames, rowCount); }
            @Override public boolean isCellEditable(int r, int c) { return c >= 3 && c <= 5; }
            @Override public Class<?> getColumnClass(int columnIndex) {
                if (columnIndex == 0) return Integer.class;
                if (columnIndex >= 3 && columnIndex <= 6) return Double.class;
                return super.getColumnClass(columnIndex);
            }
        }

        private void loadGrades() {
            gradeModel.setRowCount(0);
            new SwingWorker<Vector<Object[]>, Void>() {
                Exception error = null;
                @Override protected Vector<Object[]> doInBackground() {
                    Vector<Object[]> rows = new Vector<>();
                    String sql = """
                        SELECT e.enrollment_id, s.roll_no, s.name, 
                               COALESCE(g.quiz_score, 0.0) AS quiz_score,
                               COALESCE(g.midterm_score, 0.0) AS midterm_score,
                               COALESCE(g.endsem_score, 0.0) AS endsem_score,
                               COALESCE(g.final_score, 0.0) AS final_score, 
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
                                Object[] row = new Object[]{
                                    rs.getInt("enrollment_id"),
                                    rs.getString("roll_no"),
                                    rs.getString("name"),
                                    rs.getDouble("quiz_score"),
                                    rs.getDouble("midterm_score"),
                                    rs.getDouble("endsem_score"),
                                    rs.getDouble("final_score"),
                                    rs.getString("final_grade")
                                };
                                rows.add(row);
                            }
                        }
                    } catch (SQLException ex) {
                        error = ex;
                        logger.log(Level.SEVERE, "Failed to load grades for section " + sectionId, ex);
                    }
                    return rows;
                }
                @Override protected void done() {
                    try {
                        Vector<Object[]> rows = get();
                        for (Object[] r : rows) gradeModel.addRow(r);
                        computeFinalScoresInTable();
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(GradeEntryDialog.this, "Error loading student grades: " + (ex.getMessage() == null ? ex : ex.getMessage()), "Data Loading Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }

        private void computeFinalScoresInTable() {
            double wQuiz = 0.20, wMid = 0.30, wEnd = 0.50;
            try (Connection conn = DatabaseManager.getErpConnection();
                 PreparedStatement ps = conn.prepareStatement("SELECT quiz_weight, mid_weight, endsem_weight FROM grade_weights WHERE section_id = ?")) {
                ps.setInt(1, sectionId);
                try (ResultSet rs = ps.executeQuery()) {
                    if (rs.next()) {
                        wQuiz = rs.getDouble("quiz_weight");
                        wMid = rs.getDouble("mid_weight");
                        wEnd = rs.getDouble("endsem_weight");
                    }
                }
            } catch (SQLException ignored) { logger.log(Level.INFO, "Using default grade weights (0.2/0.3/0.5)."); }
            for (int r = 0; r < gradeModel.getRowCount(); r++) {
                try {
                    double quiz = ((Number) gradeModel.getValueAt(r, 3)).doubleValue();
                    double mid = ((Number) gradeModel.getValueAt(r, 4)).doubleValue();
                    double end = ((Number) gradeModel.getValueAt(r, 5)).doubleValue();
                    double finalScore = quiz * wQuiz + mid * wMid + end * wEnd;
                    finalScore = Math.round(finalScore * 100.0) / 100.0;
                    gradeModel.setValueAt(finalScore, r, 6);
                    gradeModel.setValueAt(calcGrade(finalScore), r, 7);
                } catch (Exception e) {
                    gradeModel.setValueAt(0.0, r, 6);
                    gradeModel.setValueAt("F", r, 7);
                }
            }
        }

        private void saveGrades() {
            int rowCount = gradeModel.getRowCount();
            if (rowCount == 0) {
                 JOptionPane.showMessageDialog(this, "No students to save grades for.", "Warning", JOptionPane.WARNING_MESSAGE);
                 return;
            }
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to save grades for all " + rowCount + " students? Existing scores will be overwritten.", "Confirm Save", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (confirm != JOptionPane.YES_OPTION) return;
            double wQ = 0.20, wM = 0.30, wE = 0.50;
            try (Connection conn = DatabaseManager.getErpConnection();
                 PreparedStatement wps = conn.prepareStatement("SELECT quiz_weight, mid_weight, endsem_weight FROM grade_weights WHERE section_id = ?")) {
                wps.setInt(1, sectionId);
                try (ResultSet wrs = wps.executeQuery()) {
                    if (wrs.next()) {
                        wQ = wrs.getDouble("quiz_weight");
                        wM = wrs.getDouble("mid_weight");
                        wE = wrs.getDouble("endsem_weight");
                    }
                }
            } catch (SQLException ignored) {}
            final double finalWQuiz = wQ, finalWMid = wM, finalWEnd = wE;
            new SwingWorker<Integer, Void>() {
                Exception error = null;
                @Override protected Integer doInBackground() {
                    int successfulUpdates = 0;
                    String upsertSql = """
                        INSERT INTO grades (enrollment_id, quiz_score, midterm_score, endsem_score, final_score, final_grade, updated_at)
                        VALUES (?, ?, ?, ?, ?, ?, CURRENT_TIMESTAMP)
                        ON DUPLICATE KEY UPDATE 
                            quiz_score = VALUES(quiz_score), 
                            midterm_score = VALUES(midterm_score), 
                            endsem_score = VALUES(endsem_score),
                            final_score = VALUES(final_score),
                            final_grade = VALUES(final_grade),
                            updated_at = VALUES(updated_at)
                    """;
                    Connection conn = null;
                    try {
                        conn = DatabaseManager.getErpConnection();
                        conn.setAutoCommit(false);
                        PreparedStatement ps = conn.prepareStatement(upsertSql);
                        for (int i = 0; i < rowCount; i++) {
                            try {
                                int enrollmentId = (Integer) gradeModel.getValueAt(i, 0);
                                double quiz = ((Number) gradeModel.getValueAt(i, 3)).doubleValue();
                                double mid = ((Number) gradeModel.getValueAt(i, 4)).doubleValue();
                                double end = ((Number) gradeModel.getValueAt(i, 5)).doubleValue();
                                double finalScore = quiz * finalWQuiz + mid * finalWMid + end * finalWEnd;
                                finalScore = Math.round(finalScore * 100.0) / 100.0;
                                String finalGrade = calcGrade(finalScore);
                                ps.setInt(1, enrollmentId);
                                ps.setDouble(2, quiz);
                                ps.setDouble(3, mid);
                                ps.setDouble(4, end);
                                ps.setDouble(5, finalScore);
                                ps.setString(6, finalGrade);
                                ps.addBatch();
                            } catch (Exception e) {
                                logger.log(Level.WARNING, "Skipping row " + i + " due to invalid data type/conversion.", e);
                            }
                        }
                        int[] results = ps.executeBatch();
                        conn.commit();
                        for (int result : results) if (result >= 1) successfulUpdates++;
                        ps.close();
                    } catch (SQLException ex) {
                        error = ex;
                        try { if (conn != null) conn.rollback(); } catch (SQLException rollbackEx) { logger.log(Level.SEVERE, "Rollback failed", rollbackEx); }
                    } finally {
                        try { if (conn != null) { conn.setAutoCommit(true); conn.close(); } } catch (SQLException closeEx) { logger.log(Level.SEVERE, "Connection close failed", closeEx); }
                    }
                    return successfulUpdates;
                }
                @Override protected void done() {
                    try {
                        if (error != null) {
                            JOptionPane.showMessageDialog(GradeEntryDialog.this, "Database Error during save: " + error.getMessage(), "Save Failed", JOptionPane.ERROR_MESSAGE);
                        } else if (get() > 0) {
                            JOptionPane.showMessageDialog(GradeEntryDialog.this, "Successfully saved/updated grades for " + get() + " student(s).", "Save Success", JOptionPane.INFORMATION_MESSAGE);
                            loadGrades();
                        } else {
                            JOptionPane.showMessageDialog(GradeEntryDialog.this, "No grades were saved.", "Save Warning", JOptionPane.WARNING_MESSAGE);
                        }
                    } catch (Exception e) {
                        JOptionPane.showMessageDialog(GradeEntryDialog.this, "An unexpected error occurred: " + e.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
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

    private class EditCourseDialog extends javax.swing.JDialog {
        private final int sectionId;
        private final String courseCode;
        private javax.swing.JTextField roomField;
        private javax.swing.JTextField dayTimeField;
        private javax.swing.JTextField addDeadlineField;
        private javax.swing.JTextField dropDeadlineField;

        public EditCourseDialog(java.awt.Frame parent, int sectionId, String code, String title, String currentRoom, String currentDayTime, String currentAddDeadline, String currentDropDeadline) {
            super(parent, "Edit Section Details: " + code + " - " + title, true);
            this.sectionId = sectionId;
            this.courseCode = code;
            setSize(500, 400);
            setLocationRelativeTo(parent);
            setLayout(new BorderLayout());
            setBackground(java.awt.Color.WHITE);
            JPanel formPanel = new JPanel(new GridBagLayout());
            formPanel.setBorder(new EmptyBorder(20, 20, 20, 20));
            formPanel.setBackground(java.awt.Color.WHITE);
            GridBagConstraints gbc = new GridBagConstraints();
            gbc.insets = new Insets(8, 8, 8, 8);
            gbc.fill = GridBagConstraints.HORIZONTAL;
            gbc.anchor = java.awt.GridBagConstraints.WEST;
            int y = 0;
            javax.swing.JLabel titleLabel = new javax.swing.JLabel("Modify Section: " + code + " - " + title, SwingConstants.CENTER);
            titleLabel.setFont(new Font("Segoe UI", Font.BOLD, 18));
            gbc.gridwidth = 2;
            gbc.gridx = 0;
            gbc.gridy = y++;
            formPanel.add(titleLabel, gbc);
            gbc.gridy = y++;
            formPanel.add(new JLabel(""), gbc);
            gbc.gridwidth = 1;
            gbc.gridx = 0;
            gbc.gridy = y;
            gbc.weightx = 0.3;
            javax.swing.JLabel lblRoom = new javax.swing.JLabel("Room:");
            lblRoom.setFont(new Font("Segoe UI", Font.BOLD, 12));
            formPanel.add(lblRoom, gbc);
            gbc.gridx = 1;
            gbc.weightx = 0.7;
            roomField = new javax.swing.JTextField(currentRoom);
            roomField.setPreferredSize(new Dimension(200, 30));
            formPanel.add(roomField, gbc);
            y++;
            gbc.gridx = 0;
            gbc.gridy = y;
            javax.swing.JLabel lblDay = new javax.swing.JLabel("Day/Time:");
            lblDay.setFont(new Font("Segoe UI", Font.BOLD, 12));
            formPanel.add(lblDay, gbc);
            gbc.gridx = 1;
            dayTimeField = new javax.swing.JTextField(currentDayTime);
            dayTimeField.setPreferredSize(new Dimension(200, 30));
            formPanel.add(dayTimeField, gbc);
            y++;
            gbc.gridx = 0;
            gbc.gridy = y;
            javax.swing.JLabel lblAdd = new javax.swing.JLabel("Add Deadline (YYYY-MM-DD):");
            lblAdd.setFont(new Font("Segoe UI", Font.BOLD, 12));
            formPanel.add(lblAdd, gbc);
            gbc.gridx = 1;
            addDeadlineField = new javax.swing.JTextField(currentAddDeadline);
            addDeadlineField.setPreferredSize(new Dimension(200, 30));
            formPanel.add(addDeadlineField, gbc);
            y++;
            gbc.gridx = 0;
            gbc.gridy = y;
            javax.swing.JLabel lblDrop = new javax.swing.JLabel("Drop Deadline (YYYY-MM-DD):");
            lblDrop.setFont(new Font("Segoe UI", Font.BOLD, 12));
            formPanel.add(lblDrop, gbc);
            gbc.gridx = 1;
            dropDeadlineField = new javax.swing.JTextField(currentDropDeadline);
            dropDeadlineField.setPreferredSize(new Dimension(200, 30));
            formPanel.add(dropDeadlineField, gbc);
            add(formPanel, BorderLayout.CENTER);
            JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 15));
            buttonPanel.setBackground(BACKGROUND_LIGHT);
            JButton saveButton = createStyledButton("Save Changes", new Color(40, 167, 69));
            saveButton.addActionListener(e -> {
                loadMaintenanceStatus();
                if (maintenanceMode) { showMaintenanceBanner(); return; }
                saveChanges();
            });
            JButton cancelButton = createStyledButton("Cancel", new Color(108, 117, 125));
            cancelButton.addActionListener(e -> dispose());
            buttonPanel.add(saveButton);
            buttonPanel.add(cancelButton);
            add(buttonPanel, BorderLayout.SOUTH);
        }

        private void saveChanges() {
            String room = roomField.getText().trim();
            String dayTime = dayTimeField.getText().trim();
            String addDeadlineStr = addDeadlineField.getText().trim();
            String dropDeadlineStr = dropDeadlineField.getText().trim();
            final java.sql.Date addDeadline;
            final java.sql.Date dropDeadline;
            try {
                if (!addDeadlineStr.isEmpty()) addDeadline = java.sql.Date.valueOf(addDeadlineStr);
                else addDeadline = null;
                if (!dropDeadlineStr.isEmpty()) dropDeadline = java.sql.Date.valueOf(dropDeadlineStr);
                else dropDeadline = null;
            } catch (IllegalArgumentException e) {
                JOptionPane.showMessageDialog(this, "Invalid date format. Use YYYY-MM-DD.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            new SwingWorker<Void, Void>() {
                Exception error;
                @Override protected Void doInBackground() {
                    String sql = "UPDATE sections SET room = ?, day_time = ?, add_deadline = ?, drop_deadline = ? WHERE section_id = ?";
                    try (Connection conn = DatabaseManager.getErpConnection();
                         PreparedStatement ps = conn.prepareStatement(sql)) {
                        ps.setString(1, room);
                        ps.setString(2, dayTime);
                        ps.setDate(3, addDeadline);
                        ps.setDate(4, dropDeadline);
                        ps.setInt(5, sectionId);
                        ps.executeUpdate();
                    } catch (SQLException ex) {
                        error = ex;
                        logger.log(Level.SEVERE, "Failed to update section details", ex);
                    }
                    return null;
                }
                @Override protected void done() {
                    if (error != null) JOptionPane.showMessageDialog(EditCourseDialog.this, "Failed to save: " + error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    else { JOptionPane.showMessageDialog(EditCourseDialog.this, "Saved successfully."); dispose(); }
                }
            }.execute();
        }
    }
}
