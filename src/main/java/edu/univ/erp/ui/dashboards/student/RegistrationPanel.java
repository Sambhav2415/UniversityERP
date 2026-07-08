package edu.univ.erp.ui.dashboards.student;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Window;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingUtilities;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.SessionManager;

public class RegistrationPanel extends JPanel {

    private static final Color PRIMARY_BLUE = new Color(0, 123, 255);
    private static final Color DANGER_RED = new Color(220, 53, 69);
    private static final Color SUCCESS_GREEN = new Color(40, 167, 69);
    private static final Color WARNING_ORANGE = new Color(255, 193, 7);
    private static final Color TABLE_HEADER_BG = new Color(230, 230, 230);
    private static final Color TEXT_DARK = new Color(52, 58, 64);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 26);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 13);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 13);

    private JTable table;
    private DefaultTableModel model;
    private JButton btnEnroll, btnDrop, btnRefresh;
    private JLabel lblStatus;

    private boolean maintenanceMode = false;

    public RegistrationPanel() {
        setLayout(new BorderLayout(0, 15));
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        add(createTitlePanel(), BorderLayout.NORTH);
        add(createTablePane(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        loadMaintenanceStatus();
        applyMaintenanceMode();
        hookMaintenanceListeners();

        btnEnroll.addActionListener(e -> handleEnrollClick());
        btnDrop.addActionListener(e -> handleDropClick());
        btnRefresh.addActionListener(e -> loadSections());

        loadSections();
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

    private void applyMaintenanceMode() {
        boolean enabled = !maintenanceMode;

        btnEnroll.setEnabled(enabled);
        btnDrop.setEnabled(enabled);
    }

    private void showMaintenanceBannerIfNeeded() {
        if (maintenanceMode) {
            showStatus("System is in Maintenance Mode. Enrollment actions disabled.", DANGER_RED);
        }
    }

    private void hookMaintenanceListeners() {
        btnEnroll.addChangeListener(e -> showMaintenanceBannerIfNeeded());
        btnDrop.addChangeListener(e -> showMaintenanceBannerIfNeeded());
    }

    private void handleEnrollClick() {
        if (maintenanceMode) {
            showMaintenanceBannerIfNeeded();
            return;
        }
        enrollSelected();
    }

    private void handleDropClick() {
        if (maintenanceMode) {
            showMaintenanceBannerIfNeeded();
            return;
        }
        dropSelected();
    }

    private JPanel createTitlePanel() {
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(Color.WHITE);

        JLabel title = new JLabel("Course Registration");
        title.setFont(TITLE_FONT);
        title.setForeground(TEXT_DARK);

        titlePanel.add(title, BorderLayout.WEST);
        return titlePanel;
    }

    private JScrollPane createTablePane() {
        model = new DefaultTableModel(new String[]{
                "Section ID", "Code", "Title", "Instructor",
                "Day/Time", "Room", "Cap", "Enr",
                "Add Deadline", "Drop Deadline", "Status"
        }, 0) {
            @Override
            public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(model);
        table.setRowHeight(30);
        table.setIntercellSpacing(new Dimension(0, 0));
        table.setShowGrid(false);
        table.setFillsViewportHeight(true);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        JTableHeader header = table.getTableHeader();
        header.setFont(HEADER_FONT);
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(TEXT_DARK);
        header.setPreferredSize(new Dimension(1, 35));

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(TABLE_HEADER_BG, 1));

        TableColumnModel columnModel = table.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(70);
        columnModel.getColumn(1).setPreferredWidth(100);
        columnModel.getColumn(2).setPreferredWidth(250);
        columnModel.getColumn(3).setPreferredWidth(150);
        columnModel.getColumn(4).setPreferredWidth(120);
        columnModel.getColumn(5).setPreferredWidth(60);
        columnModel.getColumn(6).setPreferredWidth(40);
        columnModel.getColumn(7).setPreferredWidth(40);
        columnModel.getColumn(8).setPreferredWidth(100);
        columnModel.getColumn(9).setPreferredWidth(100);
        columnModel.getColumn(10).setPreferredWidth(70);

        return scrollPane;
    }

    private JPanel createBottomPanel() {
        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBackground(Color.WHITE);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        buttonPanel.setBackground(Color.WHITE);

        btnEnroll = new JButton("Enroll Selected");
        btnEnroll.setFont(BUTTON_FONT);
        btnEnroll.setBackground(PRIMARY_BLUE);
        btnEnroll.setForeground(Color.WHITE);
        btnEnroll.setFocusPainted(false);
        btnEnroll.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        btnDrop = new JButton("Drop Selected");
        btnDrop.setFont(BUTTON_FONT);
        btnDrop.setBackground(DANGER_RED);
        btnDrop.setForeground(Color.WHITE);
        btnDrop.setFocusPainted(false);
        btnDrop.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        btnRefresh = new JButton("Refresh List");
        btnRefresh.setFont(BUTTON_FONT);
        btnRefresh.setBackground(Color.LIGHT_GRAY);
        btnRefresh.setForeground(TEXT_DARK);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        buttonPanel.add(btnEnroll);
        buttonPanel.add(btnDrop);
        buttonPanel.add(btnRefresh);

        JPanel statusPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 0, 8));
        statusPanel.setBackground(Color.WHITE);

        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.PLAIN, 13));
        statusPanel.add(lblStatus);

        bottomPanel.add(buttonPanel, BorderLayout.WEST);
        bottomPanel.add(statusPanel, BorderLayout.EAST);

        return bottomPanel;
    }

    public void loadSections() {
        model.setRowCount(0);
        showStatus("Loading...", Color.GRAY);

        String sql = """
            SELECT s.section_id, c.code, c.title, COALESCE(i.name, '(TBA)') AS instructor,
                   s.day_time, s.room, s.capacity, s.enrolled_count,
                   s.add_deadline, s.drop_deadline, s.status
            FROM sections s
            JOIN courses c ON s.course_id = c.course_id
            LEFT JOIN instructors i ON s.instructor_id = i.user_id
            WHERE s.status = 'OPEN'
            ORDER BY c.code
            """;

        try (Connection conn = DatabaseManager.getErpConnection();
             PreparedStatement ps = conn.prepareStatement(sql);
             ResultSet rs = ps.executeQuery()) {

            int count = 0;
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("section_id"),
                        rs.getString("code"),
                        rs.getString("title"),
                        rs.getString("instructor"),
                        rs.getString("day_time"),
                        rs.getString("room"),
                        rs.getInt("capacity"),
                        rs.getInt("enrolled_count"),
                        rs.getDate("add_deadline") != null ? rs.getDate("add_deadline").toString() : "N/A",
                        rs.getDate("drop_deadline") != null ? rs.getDate("drop_deadline").toString() : "N/A",
                        rs.getString("status")
                });
                count++;
            }

            showStatus("Sections loaded successfully. (" + count + " available)", SUCCESS_GREEN);

        } catch (SQLException ex) {
            ex.printStackTrace();
            showStatus("Failed to load sections: " + ex.getMessage(), DANGER_RED);
        }
    }

    private void enrollSelected() {
        int row = table.getSelectedRow();
        if (row == -1) { showStatus("Select a section first.", WARNING_ORANGE); return; }

        String status = (String) model.getValueAt(row, 10);
        if (!"OPEN".equals(status)) {
            showStatus("Cannot enroll: Section not OPEN.", DANGER_RED);
            return;
        }

        int sectionId = (int) model.getValueAt(row, 0);
        int userId = SessionManager.getUserId();

        try (Connection conn = DatabaseManager.getErpConnection()) {
            conn.setAutoCommit(false);

            try {
                if (!isStudentProfileValid(conn, userId)) {
                    showStatus("Student profile missing. Contact admin.", DANGER_RED);
                    conn.rollback();
                    return;
                }

                Date addDeadline = getSectionDeadline(conn, sectionId, "add_deadline");
                if (addDeadline == null || LocalDate.now().isAfter(addDeadline.toLocalDate())) {
                    showStatus("Add deadline passed.", DANGER_RED);
                    conn.rollback();
                    return;
                }

                if (isAlreadyEnrolled(conn, userId, sectionId)) {
                    showStatus("Already enrolled.", WARNING_ORANGE);
                    conn.rollback();
                    return;
                }

                if (!checkCapacityAndLock(conn, sectionId)) {
                    showStatus("Section full.", DANGER_RED);
                    conn.rollback();
                    return;
                }

                try (PreparedStatement ins = conn.prepareStatement(
                        "INSERT INTO enrollments (user_id, section_id, status, created_at) VALUES (?, ?, 'ENROLLED', NOW())")) {
                    ins.setInt(1, userId);
                    ins.setInt(2, sectionId);
                    ins.executeUpdate();
                }

                try (PreparedStatement upd = conn.prepareStatement(
                        "UPDATE sections SET enrolled_count = enrolled_count + 1 WHERE section_id=?")) {
                    upd.setInt(1, sectionId);
                    upd.executeUpdate();
                }

                conn.commit();
                showStatus("Enrolled successfully!", SUCCESS_GREEN);
                loadSections();
                refreshExternalPanel("Enrollments");

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                showStatus("Error: " + e.getMessage(), DANGER_RED);
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            showStatus("DB error: " + ex.getMessage(), DANGER_RED);
        }
    }

    private void dropSelected() {
        int row = table.getSelectedRow();
        if (row == -1) { showStatus("Select a course to drop.", WARNING_ORANGE); return; }

        int sectionId = (int) model.getValueAt(row, 0);
        int userId = SessionManager.getUserId();

        try (Connection conn = DatabaseManager.getErpConnection()) {

            Date dropDeadline = getSectionDeadline(conn, sectionId, "drop_deadline");
            if (dropDeadline == null || LocalDate.now().isAfter(dropDeadline.toLocalDate())) {
                showStatus("Drop deadline passed.", DANGER_RED);
                return;
            }

            conn.setAutoCommit(false);

            try {
                try (PreparedStatement del = conn.prepareStatement(
                        "DELETE FROM enrollments WHERE user_id=? AND section_id=?")) {
                    del.setInt(1, userId);
                    del.setInt(2, sectionId);
                    int affected = del.executeUpdate();

                    if (affected == 0) {
                        showStatus("Not enrolled in this section.", WARNING_ORANGE);
                        conn.rollback();
                        return;
                    }
                }

                try (PreparedStatement upd = conn.prepareStatement(
                        "UPDATE sections SET enrolled_count = GREATEST(enrolled_count - 1, 0) WHERE section_id=?")) {
                    upd.setInt(1, sectionId);
                    upd.executeUpdate();
                }

                conn.commit();
                showStatus("Course dropped successfully!", SUCCESS_GREEN);
                loadSections();
                refreshExternalPanel("Enrollments");

            } catch (SQLException e) {
                conn.rollback();
                e.printStackTrace();
                showStatus("Error: " + e.getMessage(), DANGER_RED);
            } finally {
                conn.setAutoCommit(true);
            }

        } catch (SQLException ex) {
            ex.printStackTrace();
            showStatus("DB error: " + ex.getMessage(), DANGER_RED);
        }
    }

    private boolean isStudentProfileValid(Connection conn, int userId) throws SQLException {
        try (PreparedStatement checkStudent = conn.prepareStatement(
                "SELECT COUNT(*) FROM students WHERE user_id = ?")) {
            checkStudent.setInt(1, userId);
            try (ResultSet rs = checkStudent.executeQuery()) {
                rs.next();
                return rs.getInt(1) > 0;
            }
        }
    }

    private Date getSectionDeadline(Connection conn, int sectionId, String column) throws SQLException {
        try (PreparedStatement chkDead = conn.prepareStatement(
                "SELECT " + column + " FROM sections WHERE section_id = ?")) {
            chkDead.setInt(1, sectionId);
            try (ResultSet rs = chkDead.executeQuery()) {
                return rs.next() ? rs.getDate(column) : null;
            }
        }
    }

    private boolean isAlreadyEnrolled(Connection conn, int userId, int sectionId) throws SQLException {
        try (PreparedStatement dup = conn.prepareStatement(
                "SELECT COUNT(*) FROM enrollments WHERE user_id=? AND section_id=?")) {
            dup.setInt(1, userId);
            dup.setInt(2, sectionId);
            try (ResultSet dr = dup.executeQuery()) {
                dr.next();
                return dr.getInt(1) > 0;
            }
        }
    }

    private boolean checkCapacityAndLock(Connection conn, int sectionId) throws SQLException {
        try (PreparedStatement seat = conn.prepareStatement(
                "SELECT capacity, enrolled_count FROM sections WHERE section_id=? FOR UPDATE")) {
            seat.setInt(1, sectionId);
            try (ResultSet sr = seat.executeQuery()) {
                if (!sr.next()) return false;
                return sr.getInt("enrolled_count") < sr.getInt("capacity");
            }
        }
    }

    private void showStatus(String msg, Color color) {
        lblStatus.setText(msg);
        lblStatus.setForeground(color);
    }

    private void refreshExternalPanel(String panelName) {
        SwingUtilities.invokeLater(() -> {
            Window w = SwingUtilities.getWindowAncestor(this);
            if (w instanceof edu.univ.erp.ui.dashboards.StudentDashboard sd) {
                sd.refreshPanel(panelName);
            }
        });
    }

    public void reloadData() {
        loadSections();
    }
}
