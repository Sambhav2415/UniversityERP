package edu.univ.erp.ui.dashboards.admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagConstraints;
import java.awt.GridBagLayout;
import java.awt.Insets;
import java.awt.event.ActionEvent;
import java.sql.Connection;
import java.sql.Date;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.Vector;

import javax.swing.BorderFactory;
import javax.swing.DefaultComboBoxModel;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JDialog;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTabbedPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.border.TitledBorder;
import javax.swing.table.DefaultTableModel;

import edu.univ.erp.data.DatabaseManager;

public class AdminCourseManagementPanel extends JPanel {

    private static final Color PRIMARY_ACCENT = new Color(75, 140, 200);
    private static final Color BACKGROUND_LIGHT = new Color(245, 248, 250);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(50, 50, 50);

    private static final Font TITLE_FONT = new Font("Segoe UI", Font.BOLD, 26);
    private static final Font CARD_TITLE_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font LABEL_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Font INPUT_FONT = new Font("Segoe UI", Font.PLAIN, 14);

    private final DefaultTableModel modelCourses;
    private final DefaultTableModel modelSections;
    private final JTable tblCourses;
    private final JTable tblSections;
    private final JTabbedPane tabbedPane;

    public AdminCourseManagementPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BACKGROUND_LIGHT);
        setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel title = new JLabel("Course Management Panel", SwingConstants.LEFT);
        title.setFont(TITLE_FONT);
        title.setForeground(PRIMARY_ACCENT);
        add(title, BorderLayout.NORTH);

        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 15, 15));
        buttonPanel.setBackground(BACKGROUND_LIGHT);

        JButton btnCreateCourse = createStyledButton("Create New Course", PRIMARY_ACCENT);
        btnCreateCourse.addActionListener(e -> new CreateCourseDialog().setVisible(true));
        
        JButton btnCreateSection = createStyledButton("Create Course Section", new Color(100, 180, 100));
        btnCreateSection.addActionListener(e -> new CreateSectionDialog().setVisible(true));
        
        JButton btnAssignInstructor = createStyledButton("Assign/Change Instructor", new Color(220, 160, 80));
        btnAssignInstructor.addActionListener(e -> new AssignInstructorDialog().setVisible(true));

        buttonPanel.add(btnCreateCourse);
        buttonPanel.add(btnCreateSection);
        buttonPanel.add(btnAssignInstructor);

        modelCourses = new DefaultTableModel(new String[] {
                "Course ID", "Code", "Title", "Credits", "Department"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        modelSections = new DefaultTableModel(new String[] {
                "Section ID", "Course Code", "Day/Time", "Room", "Capacity", "Semester", "Year",
                "Add Deadline", "Drop Deadline", "Instructor"
        }, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        tblCourses = createStyledTable(modelCourses);
        tblSections = createStyledTable(modelSections);

        JScrollPane spCourses = new JScrollPane(tblCourses);
        JScrollPane spSections = new JScrollPane(tblSections);

        tabbedPane = new JTabbedPane();
        tabbedPane.setFont(CARD_TITLE_FONT);
        tabbedPane.setForeground(TEXT_PRIMARY);
        tabbedPane.setBackground(CARD_BACKGROUND);
        
        tabbedPane.addTab("Courses List", spCourses);
        tabbedPane.addTab("Sections List", spSections);
        
        tabbedPane.setPreferredSize(new Dimension(1000, 600));

        JPanel contentPanel = new JPanel(new BorderLayout(0, 10)); 
        contentPanel.add(buttonPanel, BorderLayout.NORTH);
        contentPanel.add(tabbedPane, BorderLayout.CENTER);
        
        add(contentPanel, BorderLayout.CENTER);

        refreshAll();
    }

    private TitledBorder createTitledBorder(String title, Color color) {
        return BorderFactory.createTitledBorder(
            BorderFactory.createLineBorder(new Color(220, 220, 220)),
            title,
            TitledBorder.LEFT,
            TitledBorder.TOP,
            CARD_TITLE_FONT,
            color
        );
    }

    private JButton createStyledButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(new Font("Segoe UI", Font.BOLD, 14));
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 20, 10, 20));
        button.putClientProperty("JButton.buttonType", "roundRect");
        return button;
    }

    private JTable createStyledTable(DefaultTableModel model) {
        JTable table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(230, 235, 240));
        table.setSelectionBackground(new Color(200, 220, 240));
        table.setFillsViewportHeight(true);
        table.setBorder(BorderFactory.createEmptyBorder());
        return table;
    }

    public void refreshAll() {
        loadCoursesTable();
        loadSectionsTable();
    }

    private void loadCoursesTable() {
        modelCourses.setRowCount(0);
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() {
                String q = "SELECT c.course_id, c.code, c.title, c.credits, d.name as dept_name " +
                        "FROM courses c LEFT JOIN departments d ON c.department_id = d.department_id ORDER BY c.code";
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(q);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        modelCourses.addRow(new Object[] {
                                rs.getInt("course_id"),
                                rs.getString("code"),
                                rs.getString("title"),
                                rs.getInt("credits"),
                                rs.getString("dept_name")
                        });
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
                return null;
            }
        }.execute();
    }

    private void loadSectionsTable() {
        modelSections.setRowCount(0);
        new SwingWorker<Void, Void>() {
            @Override protected Void doInBackground() {
                String q = """
                        SELECT s.section_id, c.code AS course_code, s.day_time, s.room, s.capacity,
                               s.semester, s.year, s.add_deadline, s.drop_deadline, COALESCE(i.name,'Unassigned') AS instructor
                        FROM sections s
                        JOIN courses c ON s.course_id = c.course_id
                        LEFT JOIN instructors i ON s.instructor_id = i.user_id
                        ORDER BY s.section_id DESC
                        """;
                try (Connection conn = DatabaseManager.getErpConnection();
                     PreparedStatement ps = conn.prepareStatement(q);
                     ResultSet rs = ps.executeQuery()) {
                    while (rs.next()) {
                        Date add = rs.getDate("add_deadline");
                        Date drop = rs.getDate("drop_deadline");
                        modelSections.addRow(new Object[] {
                                rs.getInt("section_id"),
                                rs.getString("course_code"),
                                rs.getString("day_time"),
                                rs.getString("room"),
                                rs.getInt("capacity"),
                                rs.getString("semester"),
                                rs.getInt("year"),
                                // rs.getObject("term_id"),
                                add != null ? add.toString() : "",
                                drop != null ? drop.toString() : "",
                                rs.getString("instructor")
                        });
                    }
                } catch (Exception ex) { ex.printStackTrace(); }
                return null;
            }
        }.execute();
    }
    
    private static JLabel createLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.LEFT);
        label.setFont(LABEL_FONT);
        label.setForeground(TEXT_PRIMARY);
        return label;
    }

    private static final Dimension INPUT_SIZE = new Dimension(250, 32);

    private static JTextField createTextField() {
        JTextField tf = new JTextField();
        tf.setFont(INPUT_FONT);
        tf.setPreferredSize(INPUT_SIZE);
        return tf;
    }
    
    private static JComboBox<String> createComboBox() {
        JComboBox<String> cmb = new JComboBox<>();
        cmb.setFont(INPUT_FONT);
        cmb.setPreferredSize(INPUT_SIZE);
        return cmb;
    }

    abstract class BaseDialog extends JDialog {
        
        protected JPanel createFormPanel(String title) {
            JPanel panel = new JPanel(new GridBagLayout());
            panel.setBorder(BorderFactory.createEmptyBorder(20, 20, 20, 20));
            panel.setBackground(CARD_BACKGROUND);
            
            JLabel titleLabel = new JLabel(title, SwingConstants.CENTER);
            titleLabel.setFont(CARD_TITLE_FONT);
            titleLabel.setForeground(PRIMARY_ACCENT);

            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = 0;
            c.gridwidth = 2;
            c.insets = new Insets(0, 0, 20, 0);
            c.anchor = GridBagConstraints.CENTER;
            panel.add(titleLabel, c);

            return panel;
        }

        protected JButton createActionButton(String text, Color background, java.awt.event.ActionListener listener) {
            JButton button = new JButton(text);
            button.setFont(new Font("Segoe UI", Font.BOLD, 14));
            button.setBackground(background);
            button.setForeground(Color.WHITE);
            button.setFocusPainted(false);
            button.setBorder(new EmptyBorder(10, 20, 10, 20));
            button.putClientProperty("JButton.buttonType", "roundRect");
            button.addActionListener(listener);
            return button;
        }
        
        protected void addFormRow(JPanel panel, JLabel label, java.awt.Component field, int row) {
            GridBagConstraints c = new GridBagConstraints();
            c.insets = new Insets(5, 10, 5, 10);
            c.fill = GridBagConstraints.HORIZONTAL;
            c.anchor = GridBagConstraints.LINE_START;
            
            c.gridx = 0;
            c.gridy = row;
            panel.add(label, c);
            
            c.gridx = 1;
            c.gridy = row;
            panel.add(field, c);
        }
    }

    class CreateCourseDialog extends BaseDialog {
        private final JTextField txtCode = createTextField();
        private final JTextField txtName = createTextField();
        private final JTextField txtCredits = createTextField();
        private final JComboBox<String> cmbDepartments = createComboBox();

        public CreateCourseDialog() {
            super();
            setTitle("Create New Course");
            setModal(true);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            
            JPanel formPanel = createFormPanel("Define Course Details");
            int row = 1;
            
            addFormRow(formPanel, createLabel("Course Code (e.g., CS101):"), txtCode, row++);
            addFormRow(formPanel, createLabel("Course Title:"), txtName, row++);
            addFormRow(formPanel, createLabel("Credits (eg 4):"), txtCredits, row++);
            addFormRow(formPanel, createLabel("Department:"), cmbDepartments, row++);

            JButton btnCreate = createActionButton("Create Course", PRIMARY_ACCENT, this::onCreateCourse);
            
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = row;
            c.gridwidth = 2;
            c.insets = new Insets(20, 0, 0, 0);
            c.anchor = GridBagConstraints.CENTER;
            formPanel.add(btnCreate, c);
            loadDepartments();

            getContentPane().add(formPanel);
            pack();
            setLocationRelativeTo(AdminCourseManagementPanel.this);
        }
        
        private void loadDepartments() {
            cmbDepartments.setModel(new DefaultComboBoxModel<>(new String[] {"Loading..."}));
            new SwingWorker<Vector<String>, Void>() {
                @Override protected Vector<String> doInBackground() {
                    Vector<String> v = new Vector<>();
                    v.add("-- Select Department --");
                    String q = "SELECT department_id, name FROM departments ORDER BY name";
                    try (Connection conn = DatabaseManager.getErpConnection();
                         PreparedStatement ps = conn.prepareStatement(q);
                         ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) v.add(rs.getInt("department_id") + " - " + rs.getString("name"));
                    } catch (Exception ex) { ex.printStackTrace(); }
                    return v;
                }
                @Override protected void done() {
                    try { cmbDepartments.setModel(new DefaultComboBoxModel<>(get())); } catch (Exception e) {
                        cmbDepartments.setModel(new DefaultComboBoxModel<>(new String[] {"-- Error loading --"}));
                    }
                }
            }.execute();
        }

        private void onCreateCourse(ActionEvent e) {
            String code = txtCode.getText().trim();
            String title = txtName.getText().trim();
            String creditsStr = txtCredits.getText().trim();
            String deptItem = (String) cmbDepartments.getSelectedItem();

            if (code.isEmpty() || title.isEmpty() || creditsStr.isEmpty() || deptItem == null || deptItem.startsWith("--")) {
                JOptionPane.showMessageDialog(this, "Please fill all fields.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int credits, deptId;
            try {
                credits = Integer.parseInt(creditsStr);
                deptId = Integer.parseInt(deptItem.split(" - ")[0]);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Credits must be a number.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            new SwingWorker<Integer, Void>() {
                Exception err = null;

                @Override
                protected Integer doInBackground() {
                    String insertQ = "INSERT INTO courses(code, title, credits, department_id, created_at) VALUES (?, ?, ?, ?, NOW())";
                    try (Connection conn = DatabaseManager.getErpConnection();
                         PreparedStatement ps = conn.prepareStatement(insertQ, Statement.RETURN_GENERATED_KEYS)) {

                        ps.setString(1, code);
                        ps.setString(2, title);
                        ps.setInt(3, credits);
                        ps.setInt(4, deptId);
                        
                        ps.executeUpdate();
                        
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) {
                                return rs.getInt(1);
                            } else {
                                throw new IllegalStateException("Failed to retrieve new course ID.");
                            }
                        }
                    } catch (Exception ex) {
                        err = ex;
                        return null;
                    }
                }

                @Override
                protected void done() {
                    try {
                        if (err != null) {
                            JOptionPane.showMessageDialog(CreateCourseDialog.this, 
                                    "Course Creation Failed: " + err.getMessage(), 
                                    "Error", JOptionPane.ERROR_MESSAGE);
                        } else {
                            int courseId = get();
                            JOptionPane.showMessageDialog(CreateCourseDialog.this, 
                                    "Course '" + code + "' created successfully (ID: " + courseId + ").",
                                    "Success", JOptionPane.INFORMATION_MESSAGE);
                            AdminCourseManagementPanel.this.refreshAll();
                            tabbedPane.setSelectedIndex(0);
                            dispose();
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(CreateCourseDialog.this, "An unexpected error occurred.", "Fatal Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }
    }

    class CreateSectionDialog extends BaseDialog {
        private final JComboBox<String> cmbCourses = createComboBox();
        private final JTextField txtDayTime = createTextField();
        private final JTextField txtRoom = createTextField();
        private final JTextField txtCapacity = createTextField();
        private final JTextField txtSemester = createTextField();
        private final JTextField txtYear = createTextField();
        private final JComboBox<String> cmbTerms = createComboBox();
        private final JTextField txtAddDeadline = createTextField();
        private final JTextField txtDropDeadline = createTextField();

        public CreateSectionDialog() {
            super();
            setTitle("Create New Course Section");
            setModal(true);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            
            JPanel formPanel = createFormPanel("Define Section Details");
            int row = 1;
            
            addFormRow(formPanel, createLabel("Select Course:"), cmbCourses, row++);
            addFormRow(formPanel, createLabel("Day / Time (e.g. Mon 10:00-12:00):"), txtDayTime, row++);
            addFormRow(formPanel, createLabel("Room (e.g., AH101):"), txtRoom, row++);
            addFormRow(formPanel, createLabel("Capacity:"), txtCapacity, row++);
            addFormRow(formPanel, createLabel("Semester (e.g. Fall, Spring):"), txtSemester, row++);
            addFormRow(formPanel, createLabel("Year:"), txtYear, row++);
            addFormRow(formPanel, createLabel("Add Deadline (YYYY-MM-DD, Optional):"), txtAddDeadline, row++);
            addFormRow(formPanel, createLabel("Drop Deadline (YYYY-MM-DD, Optional):"), txtDropDeadline, row++);


            JButton btnCreate = createActionButton("Create Section", new Color(100, 180, 100), this::onCreateSection);
            
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = row;
            c.gridwidth = 2;
            c.insets = new Insets(20, 0, 0, 0);
            c.anchor = GridBagConstraints.CENTER;
            formPanel.add(btnCreate, c);
            loadCourses();
            loadTermsIntoCombo();

            getContentPane().add(formPanel);
            pack();
            setLocationRelativeTo(AdminCourseManagementPanel.this);
        }
        
        private void loadCourses() {
            cmbCourses.setModel(new DefaultComboBoxModel<>(new String[] {"Loading..."}));
            new SwingWorker<Vector<String>, Void>() {
                @Override protected Vector<String> doInBackground() {
                    Vector<String> v = new Vector<>();
                    v.add("-- Select Course --");
                    String q = "SELECT course_id, code, title FROM courses ORDER BY code";
                    try (Connection conn = DatabaseManager.getErpConnection();
                         PreparedStatement ps = conn.prepareStatement(q);
                         ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) v.add(rs.getInt("course_id") + " - " + rs.getString("code") + " (" + rs.getString("title") + ")");
                    } catch (Exception ex) { ex.printStackTrace(); }
                    return v;
                }
                @Override protected void done() {
                    try { cmbCourses.setModel(new DefaultComboBoxModel<>(get())); } catch (Exception e) {
                        cmbCourses.setModel(new DefaultComboBoxModel<>(new String[] {"-- Error loading --"}));
                    }
                }
            }.execute();
        }

        private void loadTermsIntoCombo() {
            cmbTerms.setModel(new DefaultComboBoxModel<>(new String[] {"Loading..."}));
            new SwingWorker<Vector<String>, Void>() {
                @Override protected Vector<String> doInBackground() {
                    Vector<String> v = new Vector<>();
                    v.add("-- Select Term --");
                    String q = "SELECT term_id, name, semester, year FROM terms ORDER BY year DESC, semester";
                    try (Connection conn = DatabaseManager.getErpConnection();
                         PreparedStatement ps = conn.prepareStatement(q);
                         ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            int termId = rs.getInt("term_id");
                            String name = rs.getString("name");
                            String sem = rs.getString("semester");
                            int year = rs.getInt("year");
                            v.add(termId + " - " + name + " (" + sem + " " + year + ")");
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                    return v;
                }
                @Override protected void done() {
                    try { cmbTerms.setModel(new DefaultComboBoxModel<>(get())); } catch (Exception e) {
                        cmbTerms.setModel(new DefaultComboBoxModel<>(new String[] {"-- Error loading --"}));
                    }
                }
            }.execute();
        }
        
        private boolean isValidDate(String dateStr) {
            if (dateStr.matches("\\d{4}-\\d{2}-\\d{2}")) {
                try {
                    Date.valueOf(dateStr);
                    return true;
                } catch (IllegalArgumentException e) {
                    return false;
                }
            }
            return false;
        }

        private void onCreateSection(ActionEvent e) {
            String courseItem = (String) cmbCourses.getSelectedItem();
            String dayTime = txtDayTime.getText().trim();
            String room = txtRoom.getText().trim();
            String cap = txtCapacity.getText().trim();
            String sem = txtSemester.getText().trim();
            String year = txtYear.getText().trim();
            String termItem = (String) cmbTerms.getSelectedItem();
            String addDead = txtAddDeadline.getText().trim();
            String dropDead = txtDropDeadline.getText().trim();

            if (courseItem == null || courseItem.startsWith("--") || dayTime.isEmpty() || cap.isEmpty() || sem.isEmpty() || year.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Please fill all required fields.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int courseId, capacity, yearNum;

            try {
                courseId = Integer.parseInt(courseItem.split(" - ")[0]);
                capacity = Integer.parseInt(cap);
                yearNum = Integer.parseInt(year);
                if(!addDead.isEmpty() && !isValidDate(addDead)) {
                    JOptionPane.showMessageDialog(this, "Add Deadline must be in YYYY-MM-DD format.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if(!dropDead.isEmpty() && !isValidDate(dropDead)) {
                    JOptionPane.showMessageDialog(this, "Drop Deadline must be in YYYY-MM-DD format.", "Validation", JOptionPane.WARNING_MESSAGE);
                    return;
                }
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Capacity, Year, Course ID must be numbers.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }
            final int fCourseId = courseId;
            final String fDayTime = dayTime;
            final String fRoom = room.isEmpty() ? null : room;
            final int fCapacity = capacity;
            final String fSem = sem;
            final int fYearNum = yearNum;
            final String fAddDead = addDead;
            final String fDropDead = dropDead;

            new SwingWorker<Integer, Void>() {
                Exception err = null;

                @Override
                protected Integer doInBackground() {
                    String insertQ = """
                        INSERT INTO sections(course_id, day_time, room, capacity, semester, year,
                                             enrolled_count, instructor_id, add_deadline, drop_deadline, created_at)
                        VALUES (?, ?, ?, ?, ?, ?, 0, NULL, ?, ?, NOW())
                        """;

                    try (Connection conn = DatabaseManager.getErpConnection();
                         PreparedStatement ps = conn.prepareStatement(insertQ, Statement.RETURN_GENERATED_KEYS)) {

                        ps.setInt(1, fCourseId);
                        ps.setString(2, fDayTime);
                        
                        if (fRoom == null) ps.setNull(3, java.sql.Types.VARCHAR); else ps.setString(3, fRoom);
                        
                        ps.setInt(4, fCapacity);
                        ps.setString(5, fSem);
                        ps.setInt(6, fYearNum);
                        // Fix: add_deadline is parameter index 7, drop_deadline is index 8
                        if (fAddDead.isEmpty()) ps.setNull(7, java.sql.Types.DATE); else ps.setDate(7, Date.valueOf(fAddDead));
                        if (fDropDead.isEmpty()) ps.setNull(8, java.sql.Types.DATE); else ps.setDate(8, Date.valueOf(fDropDead));

                        ps.executeUpdate();
                        
                        try (ResultSet rs = ps.getGeneratedKeys()) {
                            if (rs.next()) {
                                return rs.getInt(1);
                            } else {
                                throw new IllegalStateException("Failed to retrieve new section ID.");
                            }
                        }
                    } catch (Exception ex) {
                        err = ex;
                        return null;
                    }
                }

                @Override
                protected void done() {
                    try {
                        if (err != null) {
                            JOptionPane.showMessageDialog(CreateSectionDialog.this, 
                                    "Section Creation Failed: " + err.getMessage(), 
                                    "Error", JOptionPane.ERROR_MESSAGE);
                        } else {
                            int sectionId = get();
                            JOptionPane.showMessageDialog(CreateSectionDialog.this, 
                                    "Section created successfully (ID: " + sectionId + "). Please assign an instructor.",
                                    "Success", JOptionPane.INFORMATION_MESSAGE);
                            AdminCourseManagementPanel.this.refreshAll();
                            tabbedPane.setSelectedIndex(1);
                            dispose();
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(CreateSectionDialog.this, "An unexpected error occurred.", "Fatal Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }
    }

    class AssignInstructorDialog extends BaseDialog {
        private final JComboBox<String> cmbSections = createComboBox();
        private final JComboBox<String> cmbInstructors = createComboBox();

        public AssignInstructorDialog() {
            super();
            setTitle("Assign Instructor to Section");
            setModal(true);
            setDefaultCloseOperation(DISPOSE_ON_CLOSE);
            
            JPanel formPanel = createFormPanel("Select Section and Instructor");
            int row = 1;
            
            addFormRow(formPanel, createLabel("Select Section:"), cmbSections, row++);
            addFormRow(formPanel, createLabel("Select Instructor:"), cmbInstructors, row++);

            JButton btnAssign = createActionButton("Assign Instructor", new Color(220, 160, 80), this::onAssignInstructor);
            
            GridBagConstraints c = new GridBagConstraints();
            c.gridx = 0;
            c.gridy = row;
            c.gridwidth = 2;
            c.insets = new Insets(20, 0, 0, 0);
            c.anchor = GridBagConstraints.CENTER;
            formPanel.add(btnAssign, c);
            loadSections();
            loadInstructorsIntoCombo();

            getContentPane().add(formPanel);
            pack();
            setLocationRelativeTo(AdminCourseManagementPanel.this);
        }
        
        private void loadSections() {
            cmbSections.setModel(new DefaultComboBoxModel<>(new String[] {"Loading..."}));
            new SwingWorker<Vector<String>, Void>() {
                @Override protected Vector<String> doInBackground() {
                    Vector<String> v = new Vector<>();
                    v.add("-- Select Section --");
                    String q = """
                        SELECT s.section_id, c.code, s.semester, s.year, COALESCE(i.name, 'Unassigned') AS instructor_name
                        FROM sections s
                        JOIN courses c ON s.course_id = c.course_id
                        LEFT JOIN instructors i ON s.instructor_id = i.user_id
                        ORDER BY s.section_id DESC
                        """;
                    try (Connection conn = DatabaseManager.getErpConnection();
                         PreparedStatement ps = conn.prepareStatement(q);
                         ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) {
                            v.add(rs.getInt("section_id") + " - " + rs.getString("code") + 
                                  " (" + rs.getString("semester") + " " + rs.getInt("year") + 
                                  " - Current: " + rs.getString("instructor_name") + ")");
                        }
                    } catch (Exception ex) { ex.printStackTrace(); }
                    return v;
                }
                @Override protected void done() {
                    try { cmbSections.setModel(new DefaultComboBoxModel<>(get())); } catch (Exception e) {
                        cmbSections.setModel(new DefaultComboBoxModel<>(new String[] {"-- Error loading --"}));
                    }
                }
            }.execute();
        }

        private void loadInstructorsIntoCombo() {
            cmbInstructors.setModel(new DefaultComboBoxModel<>(new String[] {"Loading..."}));
            new SwingWorker<Vector<String>, Void>() {
                @Override protected Vector<String> doInBackground() {
                    Vector<String> v = new Vector<>();
                    v.add("-- Select Instructor --");
                    String q = "SELECT user_id, name FROM instructors WHERE status='ACTIVE' ORDER BY name";
                    try (Connection conn = DatabaseManager.getErpConnection();
                         PreparedStatement ps = conn.prepareStatement(q);
                         ResultSet rs = ps.executeQuery()) {
                        while (rs.next()) v.add(rs.getInt("user_id") + " - " + rs.getString("name"));
                    } catch (Exception ex) { ex.printStackTrace(); }
                    return v;
                }
                @Override protected void done() {
                    try { cmbInstructors.setModel(new DefaultComboBoxModel<>(get())); } catch (Exception e) {
                        cmbInstructors.setModel(new DefaultComboBoxModel<>(new String[] {"-- Error loading --"}));
                    }
                }
            }.execute();
        }

        private void onAssignInstructor(ActionEvent e) {
            String sectionItem = (String) cmbSections.getSelectedItem();
            String instructorItem = (String) cmbInstructors.getSelectedItem();

            if (sectionItem == null || sectionItem.startsWith("--") || instructorItem == null || instructorItem.startsWith("--")) {
                JOptionPane.showMessageDialog(this, "Please select both a Section and an Instructor.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            int sectionId, instructorId;
            try {
                sectionId = Integer.parseInt(sectionItem.split(" - ")[0]);
                instructorId = Integer.parseInt(instructorItem.split(" - ")[0]);
            } catch (NumberFormatException ex) {
                JOptionPane.showMessageDialog(this, "Selection error. Section ID or Instructor ID not found.", "Validation", JOptionPane.WARNING_MESSAGE);
                return;
            }

            final int fSectionId = sectionId;
            final int fInstructorId = instructorId;

            new SwingWorker<Void, Void>() {
                Exception err = null;

                @Override
                protected Void doInBackground() {
                    String updateQ = "UPDATE sections SET instructor_id = ? WHERE section_id = ?";
                    try (Connection conn = DatabaseManager.getErpConnection();
                         PreparedStatement ps = conn.prepareStatement(updateQ)) {

                        ps.setInt(1, fInstructorId);
                        ps.setInt(2, fSectionId);
                        
                        int rowsAffected = ps.executeUpdate();
                        if (rowsAffected == 0) {
                            throw new IllegalStateException("Section ID " + fSectionId + " not found or no change made.");
                        }
                        
                    } catch (Exception ex) {
                        err = ex;
                    }
                    return null;
                }

                @Override
                protected void done() {
                    try {
                        if (err != null) {
                            JOptionPane.showMessageDialog(AssignInstructorDialog.this, 
                                    "Assignment Failed: " + err.getMessage(), 
                                    "Error", JOptionPane.ERROR_MESSAGE);
                        } else {
                            JOptionPane.showMessageDialog(AssignInstructorDialog.this, 
                                    "Instructor successfully assigned to Section " + fSectionId + ".",
                                    "Success", JOptionPane.INFORMATION_MESSAGE);
                            AdminCourseManagementPanel.this.refreshAll();
                            tabbedPane.setSelectedIndex(1);
                            dispose();
                        }
                    } catch (Exception ex) {
                        JOptionPane.showMessageDialog(AssignInstructorDialog.this, "An unexpected error occurred.", "Fatal Error", JOptionPane.ERROR_MESSAGE);
                    }
                }
            }.execute();
        }
    }
}
