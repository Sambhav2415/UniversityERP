package edu.univ.erp.ui.dashboards.instructor;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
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
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import org.jfree.chart.ChartFactory;
import org.jfree.chart.ChartPanel;
import org.jfree.chart.JFreeChart;
import org.jfree.chart.block.BlockBorder;
import org.jfree.chart.plot.CategoryPlot;
import org.jfree.chart.plot.PiePlot;
import org.jfree.chart.plot.PlotOrientation;
import org.jfree.chart.renderer.category.BarRenderer;
import org.jfree.data.category.DefaultCategoryDataset;
import org.jfree.data.general.DefaultPieDataset;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.SessionManager;

public class SectionStatsPanel extends JPanel {
    private static final Logger logger = Logger.getLogger(SectionStatsPanel.class.getName());

    // --- Aesthetic Constants for Professional Look ---
    private static final Color PRIMARY_ACCENT = new Color(50, 120, 180); // Blue
    private static final Color BACKGROUND_LIGHT = new Color(245, 247, 250); // Off-white
    private static final Color HEADER_BG = Color.WHITE;
    private static final Color TABLE_HEADER_BG = new Color(220, 230, 240);
    private static final Font HEADER_FONT = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    
    // Define a set of elegant colors for chart sections
    private static final Color[] CHART_COLORS = {
        new Color(40, 167, 69),   // Green (A/Pass)
        new Color(0, 123, 255),   // Blue
        new Color(255, 193, 7),   // Yellow/Orange
        new Color(17, 107, 123),  // Teal
        new Color(220, 53, 69),   // Red (F/Fail)
        new Color(108, 117, 125)  // Gray (N/A)
    };

    private JComboBox<String> cbCourse;
    private DefaultTableModel model;
    private JPanel chartContainer;
    private Map<String, Integer> courseSectionMap = new HashMap<>();
    private JPanel summaryPanel;
    
    // Store data sets at class level for easy access in setupPieChart
    private DefaultPieDataset currentPieDataset;

    public SectionStatsPanel() {
        // --- Panel Setup ---
        setLayout(new BorderLayout(20, 20));
        setBackground(BACKGROUND_LIGHT);
        setBorder(new EmptyBorder(20, 20, 20, 20));

        // 1. Title
        JLabel lbl = new JLabel("Course Performance Statistics", SwingConstants.LEFT);
        lbl.setFont(HEADER_FONT);
        lbl.setForeground(PRIMARY_ACCENT.darker());
        lbl.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // 2. Top Controls
        JPanel top = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 5));
        top.setOpaque(false);
        top.add(new JLabel("Select Course:"));
        cbCourse = new JComboBox<>();
        cbCourse.setPreferredSize(new Dimension(300, 30));
        JButton btnLoad = createStyledButton("Load Statistics");
        top.add(cbCourse);
        top.add(btnLoad);
        
        JPanel northPanel = new JPanel(new BorderLayout());
        northPanel.setOpaque(false);
        northPanel.add(lbl, BorderLayout.NORTH);
        northPanel.add(top, BorderLayout.CENTER);

        // 3. Data Table (West)
        model = new DefaultTableModel(new String[]{"Grade", "Count"}, 0);
        JTable table = new JTable(model);
        table.getTableHeader().setFont(LABEL_FONT);
        table.getTableHeader().setBackground(TABLE_HEADER_BG);
        table.setRowHeight(25);
        table.setPreferredScrollableViewportSize(new Dimension(200, 400));
        JScrollPane tableScrollPane = new JScrollPane(table);
        tableScrollPane.setBorder(BorderFactory.createLineBorder(Color.LIGHT_GRAY));

        // 4. Chart and Summary Container (Center)
        chartContainer = new JPanel(new BorderLayout(15, 15));
        chartContainer.setOpaque(false);
        
        summaryPanel = new JPanel(new GridLayout(1, 4, 10, 0));
        summaryPanel.setOpaque(false);
        chartContainer.add(summaryPanel, BorderLayout.NORTH);

        // --- Add Components to Main Panel ---
        add(northPanel, BorderLayout.NORTH);
        add(tableScrollPane, BorderLayout.WEST);
        add(chartContainer, BorderLayout.CENTER);

        // --- Actions ---
        btnLoad.addActionListener(e -> loadStats());

        loadCourses();
    }
    
    private JButton createStyledButton(String text) {
        JButton button = new JButton(text);
        button.setFont(LABEL_FONT);
        button.setBackground(PRIMARY_ACCENT);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(PRIMARY_ACCENT.darker(), 1),
            new EmptyBorder(5, 15, 5, 15)
        ));
        return button;
    }
    
    private JPanel createSummaryCard(String title, String value, Color color) {
        JPanel card = new JPanel(new BorderLayout(5, 0));
        card.setBackground(HEADER_BG);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(color.brighter(), 1),
            new EmptyBorder(10, 10, 10, 10)
        ));
        
        JLabel titleLabel = new JLabel(title);
        titleLabel.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        titleLabel.setForeground(Color.GRAY);
        
        JLabel valueLabel = new JLabel(value);
        valueLabel.setFont(new Font("Segoe UI", Font.BOLD, 24));
        valueLabel.setForeground(color);
        
        card.add(titleLabel, BorderLayout.NORTH);
        card.add(valueLabel, BorderLayout.CENTER);
        return card;
    }

    public void loadCourses() {
        cbCourse.removeAllItems();
        courseSectionMap.clear();

        new SwingWorker<Void, Void>() {
            Exception error;
            @Override protected Void doInBackground() {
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
                            courseSectionMap.put(label, rs.getInt("section_id"));
                        }
                    }
                } catch (SQLException ex) { error = ex; logger.log(Level.WARNING, "loadCourses failed", ex); }
                return null;
            }
            @Override protected void done() {
                if (error != null) {
                    JOptionPane.showMessageDialog(SectionStatsPanel.this, "Failed to load courses: " + error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                } else {
                    courseSectionMap.keySet().forEach(cbCourse::addItem);
                    if (cbCourse.getItemCount() > 0) loadStats(); // Load stats automatically for the first course
                }
            }
        }.execute();
    }

    public void selectCourseBySectionId(int sectionId) {
        for (Map.Entry<String, Integer> en : courseSectionMap.entrySet()) {
            if (en.getValue() == sectionId) {
                cbCourse.setSelectedItem(en.getKey());
                loadStats(); // Load stats after selection
                return;
            }
        }
    }

    private void loadStats() {
        model.setRowCount(0);
        chartContainer.removeAll();
        summaryPanel.removeAll();

        String selected = (String) cbCourse.getSelectedItem();
        if (selected == null) { 
            summaryPanel.add(new JLabel("No course selected or found.")); 
            revalidate(); repaint(); 
            return; 
        }
        int sectionId = courseSectionMap.get(selected);

        new SwingWorker<Void, Void>() {
            Exception error;
            DefaultPieDataset pie = new DefaultPieDataset();
            DefaultCategoryDataset bar = new DefaultCategoryDataset();
            int totalStudents = 0;
            double totalScoreSum = 0;
            double passRate = 0;
            double attendancePct = -1;

            @Override protected Void doInBackground() {
                try (Connection conn = DatabaseManager.getErpConnection()) {
                    // Grade distribution and average score
                    String gradeDistributionSql = """
                        SELECT 
                            g.final_grade, 
                            COUNT(*) AS cnt, 
                            AVG(IFNULL(g.final_score, 
                                (g.quiz_score*0.2 + g.midterm_score*0.3 + g.endsem_score*0.5))) AS avg_score
                        FROM grades g
                        JOIN enrollments e ON g.enrollment_id = e.enrollment_id
                        WHERE e.section_id = ?
                        GROUP BY g.final_grade
                        ORDER BY FIELD(g.final_grade, 'A', 'B', 'C', 'D', 'F', NULL)
                    """;
                    try (PreparedStatement ps = conn.prepareStatement(gradeDistributionSql)) {
                        ps.setInt(1, sectionId);
                        try (ResultSet rs = ps.executeQuery()) {
                            while (rs.next()) {
                                String grade = rs.getString("final_grade");
                                int cnt = rs.getInt("cnt");
                                double avg = rs.getDouble("avg_score");
                                
                                model.addRow(new Object[]{grade == null ? "N/A" : grade, cnt});
                                pie.setValue(grade == null ? "N/A" : grade, cnt);
                                bar.addValue(cnt, "Students", grade == null ? "N/A" : grade);
                                totalStudents += cnt;
                                totalScoreSum += avg * cnt;
                            }
                        }
                    }

                    // Pass rate (assuming pass = not 'F' and not null)
                    String passRateSql = """
                        SELECT COUNT(*) AS passed FROM grades g
                        JOIN enrollments e ON g.enrollment_id = e.enrollment_id
                        WHERE e.section_id = ? AND (g.final_grade IS NOT NULL AND g.final_grade <> 'F')
                    """;
                    try (PreparedStatement ps2 = conn.prepareStatement(passRateSql)) {
                        ps2.setInt(1, sectionId);
                        try (ResultSet rs = ps2.executeQuery()) {
                            if (rs.next()) {
                                int passed = rs.getInt("passed");
                                if (totalStudents > 0) passRate = (passed * 100.0) / totalStudents;
                            }
                        }
                    }

                    // Attendance percent
                    String attendanceSql = """
                        SELECT SUM(CASE WHEN a.present = 1 THEN 1 ELSE 0 END) AS present_cnt,
                               COUNT(DISTINCT a.attend_date) AS days
                        FROM attendance a
                        JOIN enrollments e ON a.enrollment_id = e.enrollment_id
                        WHERE e.section_id = ?
                    """;
                    try (PreparedStatement ps3 = conn.prepareStatement(attendanceSql)) {
                        ps3.setInt(1, sectionId);
                        try (ResultSet rs = ps3.executeQuery()) {
                            if (rs.next()) {
                                int presentTotal = rs.getInt("present_cnt");
                                int days = rs.getInt("days");
                                
                                int enrolled = 0;
                                try (PreparedStatement ps4 = conn.prepareStatement("SELECT COUNT(*) AS enrolled_count FROM enrollments WHERE section_id = ?")) {
                                    ps4.setInt(1, sectionId);
                                    try (ResultSet rs2 = ps4.executeQuery()) {
                                        if (rs2.next()) enrolled = rs2.getInt("enrolled_count");
                                    }
                                }
                                
                                if (days > 0 && enrolled > 0) {
                                    double possible = enrolled * days;
                                    attendancePct = (presentTotal * 100.0) / possible;
                                }
                            }
                        }
                    }
                    currentPieDataset = pie; // Assign the loaded dataset to the class variable

                } catch (SQLException ex) { 
                    error = ex; 
                    logger.log(Level.WARNING, "loadStats failed", ex); 
                }
                return null;
            }

            @Override protected void done() {
                if (error != null) {
                    JOptionPane.showMessageDialog(SectionStatsPanel.this, "Failed to load stats: " + error.getMessage(), "Error", JOptionPane.ERROR_MESSAGE);
                    return;
                }
                
                double avgFinal = (totalStudents > 0) ? totalScoreSum / totalStudents : 0;

                // --- 1. Summary Cards (North) ---
                summaryPanel.add(createSummaryCard("Total Students", String.valueOf(totalStudents), PRIMARY_ACCENT.darker()));
                summaryPanel.add(createSummaryCard("Avg Final Score", String.format("%.2f", avgFinal), new Color(40, 167, 69)));
                summaryPanel.add(createSummaryCard("Pass Rate", String.format("%.1f%%", passRate), new Color(255, 193, 7).darker()));
                
                String attendanceValue = attendancePct >= 0 ? String.format("%.1f%%", attendancePct) : "N/A";
                summaryPanel.add(createSummaryCard("Avg Attendance", attendanceValue, new Color(0, 123, 255)));
                
                chartContainer.add(summaryPanel, BorderLayout.NORTH);
                
                // --- 2. Charts (Center) ---
                JPanel charts = new JPanel(new GridLayout(1, 2, 15, 0));
                charts.setOpaque(false);
                
                // Pie Chart: Grade Distribution
                JFreeChart pieChart = ChartFactory.createPieChart(
                    "Grade Distribution", currentPieDataset, true, true, false);
                setupPieChart(pieChart);
                charts.add(new ChartPanel(pieChart));

                // Bar Chart: Grade Counts
                JFreeChart barChart = ChartFactory.createBarChart(
                    "Grade Counts", "Grade", "Students", bar,
                    PlotOrientation.VERTICAL, false, true, false);
                setupBarChart(barChart);
                charts.add(new ChartPanel(barChart));
                
                chartContainer.add(charts, BorderLayout.CENTER);

                revalidate();
                repaint();
            }
            
            // --- JFreeChart Styling Methods ---
            private void setupPieChart(JFreeChart chart) {
                chart.setBackgroundPaint(HEADER_BG);
                chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 16));
                chart.getLegend().setFrame(BlockBorder.NONE);

                PiePlot plot = (PiePlot) chart.getPlot();
                plot.setBackgroundPaint(BACKGROUND_LIGHT);
                plot.setOutlineVisible(false);
                plot.setShadowPaint(null);
                plot.setLabelFont(new Font("Segoe UI", Font.PLAIN, 12));
                plot.setExplodePercent("F", 0.10); // Emphasize failing grade
                
                // Apply custom colors - FIXED LOOP
                if (currentPieDataset != null) {
                    for (int i = 0; i < currentPieDataset.getItemCount(); i++) {
                        String key = (String) currentPieDataset.getKey(i);
                        // Use modulo to cycle through CHART_COLORS if there are more grades than colors
                        plot.setSectionPaint(key, CHART_COLORS[i % CHART_COLORS.length]);
                    }
                }
            }

            private void setupBarChart(JFreeChart chart) {
                chart.setBackgroundPaint(HEADER_BG);
                chart.getTitle().setFont(new Font("Segoe UI", Font.BOLD, 16));
                
                CategoryPlot plot = (CategoryPlot) chart.getPlot();
                plot.setBackgroundPaint(BACKGROUND_LIGHT);
                plot.setDomainGridlinePaint(Color.LIGHT_GRAY);
                plot.setRangeGridlinePaint(Color.LIGHT_GRAY);
                plot.setOutlineVisible(false);
                
                BarRenderer renderer = (BarRenderer) plot.getRenderer();
                renderer.setSeriesPaint(0, PRIMARY_ACCENT); // Color the bars
                renderer.setDrawBarOutline(false);
                
                plot.getDomainAxis().setTickLabelFont(new Font("Segoe UI", Font.PLAIN, 12));
                plot.getDomainAxis().setLabelFont(new Font("Segoe UI", Font.BOLD, 14));
                plot.getRangeAxis().setLabelFont(new Font("Segoe UI", Font.BOLD, 14));
            }
        }.execute();
    }
}