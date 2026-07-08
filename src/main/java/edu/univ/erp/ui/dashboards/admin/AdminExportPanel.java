package edu.univ.erp.ui.dashboards.admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.FlowLayout;
import java.awt.Font;
import java.io.File;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JDialog;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.AdminLogger;
import edu.univ.erp.util.Dialogs;
import edu.univ.erp.util.SessionManager;
import edu.univ.erp.utils.ExportUtils;

public class AdminExportPanel extends JPanel {
    private static final Color PRIMARY_ACCENT = new Color(75, 140, 200);
    private static final Color BACKGROUND_LIGHT = Color.WHITE;
    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font BUTTON_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Color BUTTON_CSV_COLOR = new Color(100, 180, 100);
    private static final Color BUTTON_PDF_COLOR = new Color(220, 160, 80);
    private final JButton btnStudents = createCategoryButton("Students Report", "students");
    private final JButton btnCourses = createCategoryButton("Courses Report", "courses");
    private final JButton btnEnrollments = createCategoryButton("Enrollments Report", "enrollments");

    public AdminExportPanel() {
        setLayout(new BorderLayout(25, 25));
        setBackground(BACKGROUND_LIGHT);
        setBorder(new EmptyBorder(30, 30, 30, 30));

        JLabel heading = new JLabel("Export Reports Dashboard", SwingConstants.CENTER);
        heading.setFont(TITLE_FONT);
        heading.setForeground(PRIMARY_ACCENT);
        add(heading, BorderLayout.NORTH);
        JPanel centerPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 30));
        centerPanel.setBackground(BACKGROUND_LIGHT);

        centerPanel.add(btnStudents);
        centerPanel.add(btnCourses);
        centerPanel.add(btnEnrollments);

        add(centerPanel, BorderLayout.CENTER);

        btnStudents.addActionListener(e -> showExportOptionsDialog("students", "Students Report"));
        btnCourses.addActionListener(e -> showExportOptionsDialog("courses", "Courses Report"));
        btnEnrollments.addActionListener(e -> showExportOptionsDialog("enrollments", "Enrollments Report"));
    }
    private JButton createCategoryButton(String text, String actionCommand) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(new Color(240, 245, 250));
        button.setForeground(Color.DARK_GRAY);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            new LineBorder(PRIMARY_ACCENT.brighter(), 3, true), 
            new EmptyBorder(20, 25, 20, 25)
        ));
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setActionCommand(actionCommand);
        return button;
    }
    private JButton createActionButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(BUTTON_FONT);
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 15, 10, 15)); 
        button.putClientProperty("JButton.buttonType", "roundRect");
        return button;
    }

    private void showExportOptionsDialog(final String type, final String title) {
        JDialog dialog = new JDialog();
        dialog.setTitle("Export Options for " + title);
        dialog.setModal(true);
        dialog.setLayout(new BorderLayout(15, 15));
        
        JLabel header = new JLabel("Choose Export Format:", SwingConstants.CENTER);
        header.setFont(TITLE_FONT.deriveFont(Font.BOLD, 18));
        header.setBorder(new EmptyBorder(15, 15, 0, 15));
        dialog.add(header, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 20, 15));
        
        JButton btnCSV = createActionButton("Export as CSV", BUTTON_CSV_COLOR);
        btnCSV.addActionListener(e -> {
            dialog.dispose();
            startExport(type, "csv");
        });
        
        JButton btnPDF = createActionButton("Export as PDF", BUTTON_PDF_COLOR);
        btnPDF.addActionListener(e -> {
            dialog.dispose();
            startExport(type, "pdf");
        });
        
        buttonPanel.add(btnCSV);
        buttonPanel.add(btnPDF);
        
        dialog.add(buttonPanel, BorderLayout.CENTER);
        dialog.pack();
        dialog.setLocationRelativeTo(this);
        dialog.setResizable(false);
        dialog.setVisible(true);
    }

    private void startExport(String type, String format) {
        JFileChooser fc = new JFileChooser();
        fc.setDialogTitle("Save " + type + " report as " + format.toUpperCase());
        fc.setSelectedFile(new File(type + "_report." + format));
        int rv = fc.showSaveDialog(this);
        if (rv != JFileChooser.APPROVE_OPTION) return;
        final File out = fc.getSelectedFile();
        if (out == null) return;

        final String sql;
        final String title;
        switch (type) {
            case "students" -> {
                sql = "SELECT user_id, name, program, year, email, status FROM students";
                title = "Students Report";
            }
            case "courses" -> {
                sql = "SELECT course_id, code, title, credits, active FROM courses";
                title = "Courses Report";
            }
            case "enrollments" -> {
                sql = "SELECT e.enrollment_id, s.name AS student_name, c.title AS course, e.status, sec.semester, sec.year " +
                      "FROM enrollments e " +
                      "JOIN students s ON e.user_id = s.user_id " +
                      "JOIN sections sec ON e.section_id = sec.section_id " +
                      "JOIN courses c ON sec.course_id = c.course_id";
                title = "Enrollments Report";
            }
            default -> {
                Dialogs.error(this, "Unknown export type: " + type, "Export Error");
                return;
            }
        }
        SwingWorker<Void, Void> worker = new SwingWorker<>() {
            Exception error = null;

            @Override
            protected Void doInBackground() {
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(sql);
                     ResultSet rs = ps.executeQuery()) {

                    if (!rs.isBeforeFirst()) {
                        error = new Exception("No data available to export.");
                        return null;
                    }

                    if ("csv".equalsIgnoreCase(format)) {
                        ExportUtils.exportToCSV(rs, out.getAbsolutePath());
                    } else {
                        ExportUtils.exportToPDF(rs, out.getAbsolutePath(), title); 
                    }

                } catch (Exception ex) {
                    error = ex;
                }
                return null;
            }

            @Override
            protected void done() {
                if (error != null) {
                    Dialogs.error(AdminExportPanel.this, "Export failed: " + error.getMessage(), "Export Error");
                } else {
                    AdminLogger.log(SessionManager.getUsername(), "EXPORT", "Exported " + type + " as " + format.toUpperCase());
                    Dialogs.info(AdminExportPanel.this, "Export saved to:\n" + out.getAbsolutePath(), "Export Complete");
                }
            }
        };

        worker.execute();
    }
}