package edu.univ.erp.ui.dashboards.student;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableColumnModel;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.SessionManager;

public class EnrollmentsPanel extends JPanel {
    
    // --- UI Constants ---
    private static final Color PRIMARY_BLUE = new Color(0, 123, 255);
    private static final Color ACCENT_GREEN = new Color(40, 167, 69); // For status/success
    private static final Color TABLE_HEADER_BG = new Color(230, 230, 230); // Light gray header
    private static final Color TEXT_DARK = new Color(52, 58, 64);
    private static final Color DANGER_RED = new Color(220, 53, 69);
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 26);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);

    private JTable table;
    private DefaultTableModel model;
    private JButton btnRefresh;
    private JLabel lblStatus;

    public EnrollmentsPanel() {
        // Set main panel layout and background
        setLayout(new BorderLayout(0, 15)); // Reduced horizontal gap, added vertical gap
        setBackground(Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10)); // Outer padding

        add(createTitlePanel(), BorderLayout.NORTH);
        add(createTablePane(), BorderLayout.CENTER);
        add(createBottomPanel(), BorderLayout.SOUTH);

        btnRefresh.addActionListener(e -> loadEnrollments());

        loadEnrollments();
    }

    private JPanel createTitlePanel() {
        JPanel titlePanel = new JPanel(new BorderLayout());
        titlePanel.setBackground(Color.WHITE);
        
        JLabel title = new JLabel("My Enrollments");
        title.setFont(TITLE_FONT);
        title.setForeground(TEXT_DARK);
        
        titlePanel.add(title, BorderLayout.WEST);
        return titlePanel;
    }

    private JScrollPane createTablePane() {
        model = new DefaultTableModel(new String[]{
                "Section ID", "Course Code", "Course Title", "Instructor", "Status", "Semester", "Year"}, 0) {
            @Override
            public boolean isCellEditable(int r, int c) {
                return false;
            }
        };
        table = new JTable(model);
        
        // --- Professional Table Styling ---
        table.setRowHeight(30);
        table.setIntercellSpacing(new Dimension(0, 0)); // No space between cells
        table.setShowGrid(false); // Hide internal grid lines
        table.setFillsViewportHeight(true);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 13));

        // Header Styling
        JTableHeader header = table.getTableHeader();
        header.setFont(HEADER_FONT);
        header.setBackground(TABLE_HEADER_BG);
        header.setForeground(TEXT_DARK);
        header.setOpaque(false);
        header.setPreferredSize(new Dimension(1, 35)); // Set header height

        // JScrollPane setup
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(TABLE_HEADER_BG, 1)); // Subtle border
        
        // Adjust column widths for better use of space
        TableColumnModel columnModel = table.getColumnModel();
        columnModel.getColumn(0).setPreferredWidth(80);  // Section ID
        columnModel.getColumn(1).setPreferredWidth(120); // Course Code
        columnModel.getColumn(2).setPreferredWidth(300); // Course Title (Widest)
        columnModel.getColumn(3).setPreferredWidth(180); // Instructor
        columnModel.getColumn(4).setPreferredWidth(100); // Status
        columnModel.getColumn(5).setPreferredWidth(100); // Semester
        columnModel.getColumn(6).setPreferredWidth(80);  // Year
        
        return scrollPane;
    }

    private JPanel createBottomPanel() {
        JPanel bottom = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 0));
        bottom.setBackground(Color.WHITE);
        
        // Refresh Button Styling
        btnRefresh = new JButton("Refresh Data");
        btnRefresh.setFont(BUTTON_FONT);
        btnRefresh.setBackground(PRIMARY_BLUE);
        btnRefresh.setForeground(Color.WHITE);
        btnRefresh.setFocusPainted(false);
        btnRefresh.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));

        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));

        bottom.add(btnRefresh);
        bottom.add(lblStatus);
        
        return bottom;
    }

    public void loadEnrollments() {
        model.setRowCount(0);
        lblStatus.setText("Loading...");

        String sql = """
            SELECT s.section_id, c.code, c.title, i.name AS instructor,
                    e.status, t.name AS semester, s.year
            FROM enrollments e
            JOIN sections s ON e.section_id = s.section_id
            JOIN courses c ON s.course_id = c.course_id
            LEFT JOIN instructors i ON s.instructor_id = i.user_id
            LEFT JOIN terms t ON s.term_id = t.term_id
            WHERE e.user_id = ?
            ORDER BY s.year DESC, t.term_id DESC
        """;
        try (Connection conn = DatabaseManager.getErpConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            
            ps.setInt(1, SessionManager.getUserId());
            ResultSet rs = ps.executeQuery();
            
            while (rs.next()) {
                model.addRow(new Object[]{
                        rs.getInt("section_id"),
                        rs.getString("code"),
                        rs.getString("title"),
                        rs.getString("instructor"),
                        rs.getString("status"),
                        rs.getString("semester"),
                        rs.getInt("year")
                });
            }
            lblStatus.setText("Enrollments loaded successfully (" + model.getRowCount() + " records)");
            lblStatus.setForeground(ACCENT_GREEN);

        } catch (SQLException e) {
            e.printStackTrace();
            lblStatus.setText("Error loading data: " + e.getMessage());
            lblStatus.setForeground(DANGER_RED);
        }
    }

    public void reloadData() {
        loadEnrollments();
    }
}