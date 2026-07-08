package edu.univ.erp.ui.dashboards;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;
import java.awt.event.ActionListener;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.io.File;
import java.net.URL;
import java.sql.Connection;
import java.sql.ResultSet;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFileChooser;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;

import com.formdev.flatlaf.intellijthemes.FlatLightFlatIJTheme;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.ui.dashboards.admin.AdminActivityLogPanel;
import edu.univ.erp.ui.dashboards.admin.AdminCourseManagementPanel;
import edu.univ.erp.ui.dashboards.admin.AdminExportPanel;
import edu.univ.erp.ui.dashboards.admin.ManageAdminsPanel;
import edu.univ.erp.ui.dashboards.admin.SettingsPanel;
import edu.univ.erp.ui.dashboards.admin.UserManagementPanel;
import edu.univ.erp.util.SessionManager;

public class AdminDashboard extends JFrame {

    private static final Logger logger = Logger.getLogger(AdminDashboard.class.getName());

    private CardLayout cardLayout;
    private JPanel mainContentPanel;
    private JPanel sidebar;
    private JButton currentActiveButton;
    private JButton btnBackupDB;

    private static final int SIDEBAR_WIDTH = 250;

    private static boolean getSystemMaintenanceStatus() {
        return false;
    }

    private static final Color PRIMARY_ACCENT = new Color(75, 140, 200);
    private static final Color SIDEBAR_DARK = new Color(48, 60, 80);
    private static final Color SIDEBAR_LIGHT = new Color(65, 80, 100);
    private static final Color CONTENT_BACKGROUND = new Color(240, 242, 245);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color TEXT_PRIMARY = new Color(50, 50, 50);
    private static final Color TEXT_SECONDARY = new Color(120, 120, 120);
    private static final Color FOOTER_TEXT = new Color(150, 150, 150);
    private static final Color TEXT_LIGHT = Color.WHITE;
    private static final Color STAT_STUDENT_COLOR = new Color(70, 180, 140);
    private static final Color STAT_INSTRUCTOR_COLOR = new Color(130, 100, 180);
    private static final Color STAT_COURSE_COLOR = new Color(220, 130, 80);
    private static final Color BUTTON_SYSTEM_ACTION = new Color(20, 150, 150);

    private static final String PROP_CARD_NAME = "cardName";
    private static final String PROP_TEXT_PLAIN = "plainText";

    private static final String ICON_STUDENT = "🎓";
    private static final String ICON_INSTRUCTOR = "👨‍🏫";
    private static final String ICON_COURSE = "📚";

    public AdminDashboard() {

        FlatLightFlatIJTheme.setup();
        UIManager.put("Button.arc", 8);
        UIManager.put("Component.arc", 8);

        setTitle("University ERP | Admin Dashboard");
        try {
            URL logoUrl = getClass().getResource("/images/logo.jpg");
            if (logoUrl != null) {
                setIconImage(Toolkit.getDefaultToolkit().getImage(logoUrl));
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error loading logo image.", e);
        }

        setSize(1300, 800);
        setMinimumSize(new Dimension(1000, 650));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());

        sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR_DARK);
        sidebar.setPreferredSize(new Dimension(SIDEBAR_WIDTH, getHeight()));
        sidebar.setBorder(new EmptyBorder(15, 0, 15, 0));

        JPanel sidebarHeader = new JPanel(new BorderLayout());
        sidebarHeader.setBackground(SIDEBAR_DARK);
        sidebarHeader.setBorder(new EmptyBorder(10, 10, 20, 10));

        JLabel logoLabel = new JLabel("ERP Admin", SwingConstants.CENTER);
        logoLabel.setFont(new Font("Segoe UI", Font.BOLD, 22));
        logoLabel.setForeground(PRIMARY_ACCENT);
        sidebarHeader.add(logoLabel, BorderLayout.CENTER);

        sidebar.add(sidebarHeader, BorderLayout.NORTH);

        JPanel navButtonsPanel = new JPanel(new GridLayout(0, 1, 0, 5));
        navButtonsPanel.setBackground(SIDEBAR_DARK);
        navButtonsPanel.setBorder(new EmptyBorder(0, 0, 10, 0));

        JButton btnHome = createSidebarButton("Dashboard", "Home");
        JButton btnUsers = createSidebarButton("Users", "Users");
        JButton btnManageAdmins = createSidebarButton("Manage Admins", "ManageAdmins");
        JButton btnCourses = createSidebarButton("Manage Courses", "Courses");
        JButton btnLogs = createSidebarButton("Activity Logs", "Logs");
        JButton btnExport = createSidebarButton("Export Reports", "Export");
        btnBackupDB = createSidebarButton("Backup Database", "BackupDB");
        JButton btnSettings = createSidebarButton("Settings", "Settings");

        navButtonsPanel.add(btnHome);
        navButtonsPanel.add(btnUsers);
        navButtonsPanel.add(btnManageAdmins);
        navButtonsPanel.add(btnCourses);
        navButtonsPanel.add(btnLogs);
        navButtonsPanel.add(btnExport);
        navButtonsPanel.add(btnBackupDB);
        navButtonsPanel.add(btnSettings);

        sidebar.add(navButtonsPanel, BorderLayout.CENTER);

        JButton btnLogout = createSidebarButton("Logout", "Logout");
        JPanel logoutPanel = new JPanel(new BorderLayout());
        logoutPanel.setBackground(SIDEBAR_DARK);
        logoutPanel.setBorder(new EmptyBorder(10, 0, 0, 0));
        logoutPanel.add(btnLogout, BorderLayout.NORTH);
        sidebar.add(logoutPanel, BorderLayout.SOUTH);

        cardLayout = new CardLayout();
        JPanel contentContainer = new JPanel(new BorderLayout());
        contentContainer.setBorder(new EmptyBorder(20, 20, 20, 20));
        contentContainer.setBackground(CONTENT_BACKGROUND);

        mainContentPanel = new JPanel(cardLayout);
        mainContentPanel.setBackground(CONTENT_BACKGROUND);

        mainContentPanel.add(createHomePanel(), "Home");
        mainContentPanel.add(new UserManagementPanel(), "Users");
        mainContentPanel.add(new ManageAdminsPanel(), "ManageAdmins");
        mainContentPanel.add(new AdminCourseManagementPanel(), "Courses");
        mainContentPanel.add(new AdminActivityLogPanel(), "Logs");
        mainContentPanel.add(new AdminExportPanel(), "Export");
        mainContentPanel.add(new SettingsPanel(), "Settings");
        mainContentPanel.add(new JPanel(), "BackupDB");

        contentContainer.add(mainContentPanel, BorderLayout.CENTER);

        JLabel footer = new JLabel("© 2025 University ERP - Administration System", SwingConstants.CENTER);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 12));
        footer.setForeground(FOOTER_TEXT);

        JPanel footerPanel = new JPanel(new BorderLayout());
        footerPanel.setBackground(CARD_BACKGROUND);
        footerPanel.add(footer, BorderLayout.CENTER);
        footerPanel.setBorder(new EmptyBorder(8, 0, 8, 0));

        add(sidebar, BorderLayout.WEST);
        add(contentContainer, BorderLayout.CENTER);
        add(footerPanel, BorderLayout.SOUTH);

        ActionListener navListener = e -> {
            JButton sourceButton = (JButton) e.getSource();
            String cardName = (String) sourceButton.getClientProperty("cardName");
            if (cardName != null && !cardName.equals("BackupDB")) {
                navigate(sourceButton, cardName);
            }
        };

        btnHome.addActionListener(navListener);
        btnUsers.addActionListener(navListener);
        btnManageAdmins.addActionListener(navListener);
        btnCourses.addActionListener(navListener);
        btnLogs.addActionListener(navListener);
        btnExport.addActionListener(navListener);
        btnSettings.addActionListener(navListener);

        btnBackupDB.addActionListener(e -> backupDatabase());

        btnLogout.addActionListener(e -> {
            SessionManager.clear();
            dispose();
            new edu.univ.erp.ui.LoginFrame().setVisible(true);
        });

        navigate(btnHome, "Home");
    }

    private JButton createSidebarButton(String fullText, String cardName) {

        JButton button = new JButton(fullText);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setBorder(new EmptyBorder(12, 20, 12, 20));
        button.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        button.setForeground(TEXT_LIGHT);
        button.setBackground(SIDEBAR_DARK);
        button.setFocusPainted(false);
        button.setOpaque(true);

        button.putClientProperty(PROP_TEXT_PLAIN, fullText);
        button.putClientProperty(PROP_CARD_NAME, cardName);

        if (cardName.equals("BackupDB")) {
            button.setBackground(BUTTON_SYSTEM_ACTION);
        }

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent evt) {
                if (button != currentActiveButton) {
                    button.setBackground(SIDEBAR_LIGHT);
                }
            }

            @Override
            public void mouseExited(MouseEvent evt) {
                if (button != currentActiveButton) {
                    Color defaultColor = cardName.equals("BackupDB") ? BUTTON_SYSTEM_ACTION : SIDEBAR_DARK;
                    button.setBackground(defaultColor);
                }
            }
        });

        return button;
    }

    private void navigate(JButton clickedButton, String cardName) {
        cardLayout.show(mainContentPanel, cardName);

        if (currentActiveButton != null) {
            Color defaultColor = currentActiveButton.getClientProperty(PROP_CARD_NAME).equals("BackupDB")
                    ? BUTTON_SYSTEM_ACTION
                    : SIDEBAR_DARK;
            currentActiveButton.setBackground(defaultColor);
            currentActiveButton.setText((String) currentActiveButton.getClientProperty(PROP_TEXT_PLAIN));
        }

        clickedButton.setBackground(PRIMARY_ACCENT);
        clickedButton.setText((String) clickedButton.getClientProperty(PROP_TEXT_PLAIN));
        currentActiveButton = clickedButton;
    }

    // ---------------------------------------------------------
    // 🔥 UPDATED BACKUP: FILE CHOOSER ADDED
    // ---------------------------------------------------------
    private void backupDatabase() {

        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("Save ERP Database Backup");
        chooser.setSelectedFile(new File("erp_backup.sql"));

        int choice = chooser.showSaveDialog(this);

        if (choice != JFileChooser.APPROVE_OPTION) {
            return;
        }

        File selectedFile = chooser.getSelectedFile();
        String backupPath = selectedFile.getAbsolutePath();

        btnBackupDB.setEnabled(false);
        btnBackupDB.setText("Backing up...");

        new SwingWorker<Boolean, Void>() {
            @Override
            protected Boolean doInBackground() {

                try {
                    File file = new File(backupPath);
                    File parent = file.getParentFile();

                    if (!parent.exists()) parent.mkdirs();

                    return DatabaseManager.triggerErpBackup(backupPath);

                } catch (Exception ex) {
                    logger.log(Level.SEVERE, "Backup error", ex);
                }

                return false;
            }

            @Override
            protected void done() {

                btnBackupDB.setEnabled(true);
                btnBackupDB.setText("Backup Database");

                try {
                    if (get()) {
                        JOptionPane.showMessageDialog(AdminDashboard.this,
                                "✅ Backup created successfully at:\n\n" + backupPath,
                                "Backup Successful", JOptionPane.INFORMATION_MESSAGE);
                    } else {
                        JOptionPane.showMessageDialog(AdminDashboard.this,
                                "❌ Backup failed.\nCheck permissions or verify mysqldump installation.",
                                "Backup Error", JOptionPane.ERROR_MESSAGE);
                    }
                } catch (Exception ex) {
                    logger.log(Level.SEVERE, "Backup result fetch failed", ex);
                }
            }

        }.execute();
    }

    private JPanel createHomePanel() {
        JPanel home = new JPanel(new BorderLayout(30, 30));
        home.setBackground(CONTENT_BACKGROUND);
        home.setBorder(new EmptyBorder(25, 25, 25, 25));

        JLabel lblWelcome = new JLabel("Welcome, " + SessionManager.getUsername(), SwingConstants.LEFT);
        lblWelcome.setFont(new Font("Segoe UI", Font.BOLD, 30));
        lblWelcome.setForeground(TEXT_PRIMARY);
        home.add(lblWelcome, BorderLayout.NORTH);

        JPanel stats = new JPanel(new GridLayout(1, 3, 20, 20));
        stats.setBackground(CONTENT_BACKGROUND);

        stats.add(createStatBox("Students", count("students"), STAT_STUDENT_COLOR, ICON_STUDENT));
        stats.add(createStatBox("Instructors", count("instructors"), STAT_INSTRUCTOR_COLOR, ICON_INSTRUCTOR));
        stats.add(createStatBox("Courses", count("courses"), STAT_COURSE_COLOR, ICON_COURSE));

        home.add(stats, BorderLayout.CENTER);

        return home;
    }

    private JPanel createStatBox(String title, int value, Color accent, String icon) {

        JPanel panel = new JPanel(new BorderLayout(15, 10));
        panel.setBackground(CARD_BACKGROUND);
        panel.setBorder(BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(new Color(230, 230, 230), 1),
                new EmptyBorder(20, 20, 20, 20)));

        JLabel iconLabel = new JLabel(icon);
        iconLabel.setFont(new Font("Segoe UI Emoji", Font.PLAIN, 40));
        iconLabel.setForeground(accent);

        JLabel lblTitle = new JLabel(title);
        lblTitle.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        lblTitle.setForeground(TEXT_SECONDARY);

        JLabel lblValue = new JLabel(String.valueOf(value));
        lblValue.setFont(new Font("Segoe UI", Font.BOLD, 48));
        lblValue.setForeground(TEXT_PRIMARY);
        lblValue.setHorizontalAlignment(SwingConstants.RIGHT);

        JPanel top = new JPanel(new BorderLayout());
        top.setBackground(CARD_BACKGROUND);
        top.add(iconLabel, BorderLayout.WEST);
        top.add(lblValue, BorderLayout.EAST);

        panel.add(top, BorderLayout.CENTER);
        panel.add(lblTitle, BorderLayout.NORTH);

        return panel;
    }

    private int count(String table) {
        try (Connection conn = DatabaseManager.getErpConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM " + table)) {

            rs.next();
            return rs.getInt(1);

        } catch (Exception ex) {
            logger.log(Level.SEVERE, "Count error: " + table, ex);
        }

        return 0;
    }
}
