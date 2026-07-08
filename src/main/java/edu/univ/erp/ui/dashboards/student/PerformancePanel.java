package edu.univ.erp.ui.dashboards.student;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.event.ActionEvent;
import java.io.FileOutputStream;
import java.io.FileWriter;
import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.text.DecimalFormat;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.filechooser.FileNameExtensionFilter;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import com.lowagie.text.Document;
import com.lowagie.text.Element;
import com.lowagie.text.FontFactory;
import com.lowagie.text.Paragraph;
import com.lowagie.text.Phrase;
import com.lowagie.text.pdf.PdfPCell;
import com.lowagie.text.pdf.PdfPTable;
import com.lowagie.text.pdf.PdfWriter;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.SessionManager;

public class PerformancePanel extends JPanel {
    private static final java.awt.Color PRIMARY_BLUE = new java.awt.Color(30, 144, 255); 
    private static final java.awt.Color ACCENT_GREY = new java.awt.Color(240, 240, 240);
    private static final java.awt.Color HEADER_BG = new java.awt.Color(20, 83, 137);
    private static final java.awt.Color HEADER_FG = java.awt.Color.WHITE;
    private static final java.awt.Color FONT_COLOR = new java.awt.Color(51, 51, 51);

    private JTable table;
    private DefaultTableModel model;
    private JLabel lblStatus;
    private JButton btnRefresh;
    private JButton btnExportPdf;
    private JButton btnExportCsv;

    public PerformancePanel() {
        setLayout(new BorderLayout(15, 15));
        setBackground(java.awt.Color.WHITE);
        setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));

        JLabel title = new JLabel("Course Performance Analysis", SwingConstants.CENTER);
        title.setFont(new Font("Segoe UI", Font.BOLD, 28));
        title.setForeground(PRIMARY_BLUE);
        add(title, BorderLayout.NORTH);

        model = new DefaultTableModel(new String[]{"Course Code","Course Title","Quiz Avg","Mid Avg","End Avg","Overall Score"}, 0);
        table = new JTable(model);
        
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.setRowHeight(30);
        table.setGridColor(ACCENT_GREY);
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 16));
        table.getTableHeader().setBackground(HEADER_BG);
        table.getTableHeader().setForeground(HEADER_FG);
        
        DefaultTableCellRenderer centerRenderer = new DefaultTableCellRenderer();
        centerRenderer.setHorizontalAlignment(JLabel.CENTER);
        for (int i = 2; i < model.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(centerRenderer);
        }
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(ACCENT_GREY, 1));
        add(scrollPane, BorderLayout.CENTER);


        JPanel controlPanel = new JPanel(new BorderLayout());
        controlPanel.setOpaque(false);
        
        JPanel exportButtons = new JPanel(new GridLayout(1, 3, 10, 0));
        exportButtons.setOpaque(false);
        
        btnRefresh = new JButton("Refresh Data");
        btnExportPdf = new JButton("Export to PDF");
        btnExportCsv = new JButton("Export to CSV");
        
        styleButton(btnRefresh);
        styleButton(btnExportPdf);
        styleButton(btnExportCsv);

        exportButtons.add(btnRefresh);
        exportButtons.add(btnExportPdf);
        exportButtons.add(btnExportCsv);
        
        lblStatus = new JLabel("Click Refresh to load or update performance data.", SwingConstants.LEFT);
        lblStatus.setFont(new Font("Segoe UI", Font.ITALIC, 12));
        lblStatus.setForeground(FONT_COLOR);
        
        controlPanel.add(exportButtons, BorderLayout.CENTER);
        controlPanel.add(lblStatus, BorderLayout.SOUTH);
        add(controlPanel, BorderLayout.SOUTH);
        btnRefresh.addActionListener(e -> loadPerformance());
        btnExportCsv.addActionListener(this::exportToCsv);
        btnExportPdf.addActionListener(this::exportToPdf);
        loadPerformance();
    }

    private void styleButton(JButton button) {
        button.setBackground(PRIMARY_BLUE);
        button.setForeground(java.awt.Color.WHITE);
        button.setFocusPainted(false);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(PRIMARY_BLUE, 1),
                BorderFactory.createEmptyBorder(8, 15, 8, 15)));
    }
    private String getStudentName() {
        String name = "Student Name Not Found";
        int userId = SessionManager.getUserId();
        String sql = "SELECT name FROM students WHERE user_id = ?";

        try (Connection conn = DatabaseManager.getErpConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, userId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    name = rs.getString("name");
                }
            }
        } catch (Exception e) {
            Logger.getLogger(PerformancePanel.class.getName()).log(Level.SEVERE, "Error fetching student name", e);
        }
        return name;
    }

    public void loadPerformance() {
        model.setRowCount(0);
        String sql = """
            SELECT c.code, c.title,
                   AVG(g.quiz_score) AS quiz_avg,
                   AVG(g.midterm_score) AS mid_avg,
                   AVG(g.endsem_score) AS end_avg,
                   AVG(COALESCE(g.final_score, (g.quiz_score*0.2+g.midterm_score*0.3+g.endsem_score*0.5))) AS overall
            FROM grades g
            JOIN enrollments e ON g.enrollment_id = e.enrollment_id
            JOIN sections s ON e.section_id = s.section_id
            JOIN courses c ON s.course_id = c.course_id
            WHERE e.user_id = ?
            GROUP BY c.code, c.title
            ORDER BY c.code
        """;
        try (Connection conn = DatabaseManager.getErpConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, SessionManager.getUserId());
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    model.addRow(new Object[]{
                            rs.getString("code"),
                            rs.getString("title"),
                            round(rs.getDouble("quiz_avg")),
                            round(rs.getDouble("mid_avg")),
                            round(rs.getDouble("end_avg")),
                            round(rs.getDouble("overall"))
                    });
                }
                lblStatus.setText("Performance data loaded successfully for " + model.getRowCount() + " courses.");
            }
        } catch (Exception ex) {
            Logger.getLogger(PerformancePanel.class.getName()).log(Level.SEVERE, "Database error during loadPerformance", ex);
            lblStatus.setText("Error loading performance. See console for details.");
        }
    }

    private static String round(double v) { 
        DecimalFormat df = new DecimalFormat("0.00");
        return df.format(v); 
    }

    public void reloadData() { 
        loadPerformance(); 
    }
    private void exportToCsv(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Grades to CSV");
        fileChooser.setFileFilter(new FileNameExtensionFilter("CSV Files (*.csv)", "csv"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".csv")) {
                filePath += ".csv";
            }
            
            try (FileWriter fw = new FileWriter(filePath)) {
                for (int i = 0; i < model.getColumnCount(); i++) {
                    fw.write(model.getColumnName(i) + (i == model.getColumnCount() - 1 ? "" : ","));
                }
                fw.write("\n");
                for (int i = 0; i < model.getRowCount(); i++) {
                    for (int j = 0; j < model.getColumnCount(); j++) {
                        fw.write(model.getValueAt(i, j).toString() + (j == model.getColumnCount() - 1 ? "" : ","));
                    }
                    fw.write("\n");
                }
                
                JOptionPane.showMessageDialog(this, "Grades successfully exported to:\n" + filePath, 
                        "Export Successful", JOptionPane.INFORMATION_MESSAGE);
                lblStatus.setText("Exported data to CSV.");
                
            } catch (IOException ex) {
                Logger.getLogger(PerformancePanel.class.getName()).log(Level.SEVERE, "CSV Export Error", ex);
                JOptionPane.showMessageDialog(this, "Error writing CSV file: " + ex.getMessage(), 
                        "Export Error", JOptionPane.ERROR_MESSAGE);
                lblStatus.setText("CSV export failed.");
            }
        }
    }
    private void exportToPdf(ActionEvent e) {
        JFileChooser fileChooser = new JFileChooser();
        fileChooser.setDialogTitle("Export Performance to PDF");
        fileChooser.setFileFilter(new FileNameExtensionFilter("PDF Documents (*.pdf)", "pdf"));
        
        if (fileChooser.showSaveDialog(this) == JFileChooser.APPROVE_OPTION) {
            String filePath = fileChooser.getSelectedFile().getAbsolutePath();
            if (!filePath.toLowerCase().endsWith(".pdf")) {
                filePath += ".pdf";
            }
            
            String studentName = getStudentName();

            Document document = new Document();
            try {
                PdfWriter.getInstance(document, new FileOutputStream(filePath));
                document.open();
                com.lowagie.text.Font titleFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 20, Color.BLUE);
                document.add(new Paragraph("Student Performance Report", titleFont));
                
                document.add(new Paragraph("Student Name: " + studentName)); 
                document.add(new Paragraph("User ID: " + SessionManager.getUserId() + " - Date: " + new java.util.Date() + "\n\n"));
                
                PdfPTable pdfTable = new PdfPTable(model.getColumnCount());
                pdfTable.setWidthPercentage(100);
                pdfTable.setSpacingBefore(10f);
                pdfTable.setSpacingAfter(10f);
                com.lowagie.text.Font headerFont = FontFactory.getFont(FontFactory.HELVETICA_BOLD, 12, Color.WHITE);
                for (int i = 0; i < model.getColumnCount(); i++) {
                    PdfPCell cell = new PdfPCell(new Phrase(model.getColumnName(i), headerFont));
                    
                    Color headerColor = new Color(HEADER_BG.getRed(), HEADER_BG.getGreen(), HEADER_BG.getBlue());
                    cell.setBackgroundColor(headerColor); 
                    
                    cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                    cell.setPadding(5);
                    pdfTable.addCell(cell);
                }
                
                // 4. Add Data Rows
                com.lowagie.text.Font dataFont = FontFactory.getFont(FontFactory.HELVETICA, 10, Color.BLACK);
                for (int i = 0; i < model.getRowCount(); i++) {
                    for (int j = 0; j < model.getColumnCount(); j++) {
                        PdfPCell cell = new PdfPCell(new Phrase(model.getValueAt(i, j).toString(), dataFont));
                        // Align numeric data (columns 2 through 5) to the center
                        if (j >= 2) {
                            cell.setHorizontalAlignment(Element.ALIGN_CENTER);
                        }
                        pdfTable.addCell(cell);
                    }
                }

                document.add(pdfTable);
                document.close();
                
                JOptionPane.showMessageDialog(this, "Performance successfully exported to PDF:\n" + filePath, 
                        "Export Successful", JOptionPane.INFORMATION_MESSAGE);
                lblStatus.setText("Exported data to PDF.");

            } catch (Exception ex) {
                Logger.getLogger(PerformancePanel.class.getName()).log(Level.SEVERE, "PDF Export Error", ex);
                JOptionPane.showMessageDialog(this, "Error writing PDF file:\n" + ex.getMessage(), 
                        "Export Error", JOptionPane.ERROR_MESSAGE);
                lblStatus.setText("PDF export failed.");
            }
        }
    }
}