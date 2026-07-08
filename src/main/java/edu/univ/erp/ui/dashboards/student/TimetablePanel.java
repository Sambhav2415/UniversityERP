package edu.univ.erp.ui.dashboards.student;

import java.awt.BorderLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.table.DefaultTableModel;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.SessionManager;

public class TimetablePanel extends JPanel {
    private JTable table;

    public TimetablePanel() {
        setLayout(new BorderLayout());
        JLabel lbl = new JLabel("My Timetable", SwingConstants.CENTER);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 20));

        DefaultTableModel model = new DefaultTableModel(
                new String[]{"Course Code", "Course Title", "Day/Time", "Room", "Instructor"}, 0
        );
        table = new JTable(model);
        table.setRowHeight(24);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        add(lbl, BorderLayout.NORTH);
        add(new JScrollPane(table), BorderLayout.CENTER);
        loadTimetable(model);
    }

    private void loadTimetable(DefaultTableModel model) {
        model.setRowCount(0);
        int userId = SessionManager.getUserId();

        String sql = """
            SELECT c.code, c.title, s.day_time, s.room, u.username AS instructor
            FROM enrollments e
            JOIN sections s ON e.section_id = s.section_id
            JOIN courses c ON s.course_id = c.course_id
            JOIN auth_db.users_auth u ON s.instructor_id = u.user_id
            WHERE e.user_id = ?
        """;

        try (Connection conn = DatabaseManager.getErpConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getString("code"),
                        rs.getString("title"),
                        rs.getString("day_time"),
                        rs.getString("room"),
                        rs.getString("instructor")
                });
            }
        } catch (Exception e) {
            JOptionPane.showMessageDialog(this, "Error loading timetable: " + e.getMessage());
        }
    }

    public void reloadData() {
        DefaultTableModel model = (DefaultTableModel) table.getModel();
        loadTimetable(model);
    }
}
