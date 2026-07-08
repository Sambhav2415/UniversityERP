package edu.univ.erp.ui.dashboards;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridBagLayout;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.Map;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;

import com.formdev.flatlaf.intellijthemes.FlatLightFlatIJTheme;

import edu.univ.erp.ui.dashboards.instructor.AssignedCoursesPanel;
import edu.univ.erp.ui.dashboards.instructor.InstructorSettingsPanel;
import edu.univ.erp.ui.dashboards.instructor.SectionStatsPanel;
import edu.univ.erp.ui.dashboards.instructor.SectionWeightPanel;
import edu.univ.erp.util.SessionManager;

public class InstructorDashboard extends JFrame {

    private static final Color PRIMARY_ACCENT = new Color(50, 120, 180);
    private static final Color BACKGROUND_LIGHT = Color.WHITE;
    private static final Color SIDEBAR_BG = new Color(44, 62, 80);
    private static final Color LOGOUT_RED = new Color(200, 50, 50);
    private static final Font WELCOME_FONT = new Font("Segoe UI", Font.BOLD, 24);
    private static final Font CARD_FONT = new Font("Segoe UI", Font.BOLD, 16);
    private static final Font SIDEBAR_FONT = new Font("Segoe UI", Font.BOLD, 14);
    private static final Color COLOR_COURSES = new Color(50, 120, 180);
    private static final Color COLOR_STATS = new Color(180, 140, 50);
    private static final Color COLOR_WEIGHTS = new Color(120, 80, 160);
    private static final Color COLOR_SETTINGS = new Color(120, 120, 120);

    private CardLayout cardLayout;
    private JPanel contentPanel;
    private JPanel sidebarPanel;
    private JPanel centralContainer;

    private Map<String, JButton> sidebarButtons = new HashMap<>();
    private final String HOME_CARD = "Home";

    public InstructorDashboard() {
        FlatLightFlatIJTheme.setup();
        UIManager.put("Button.arc", 15);
        UIManager.put("Component.arc", 15);
        setTitle("University ERP – Instructor Dashboard | User: " + SessionManager.getUsername());
        setSize(1200, 700);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        sidebarPanel = buildSidebar();
        contentPanel = buildContentPanel();
        centralContainer = new JPanel(new BorderLayout());

        centralContainer.add(sidebarPanel, BorderLayout.WEST);
        centralContainer.add(contentPanel, BorderLayout.CENTER);

        add(centralContainer, BorderLayout.CENTER);

        JLabel footer = new JLabel("© 2025 University ERP | Instructor Module", SwingConstants.CENTER);
        footer.setForeground(Color.GRAY);
        footer.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        footer.setBorder(new EmptyBorder(5, 0, 5, 0));
        add(footer, BorderLayout.SOUTH);
        showPanel(HOME_CARD);
    }

    private JPanel buildSidebar() {
        JPanel sidebar = new JPanel(new BorderLayout());
        sidebar.setBackground(SIDEBAR_BG);
        sidebar.setPreferredSize(new Dimension(220, 0));

        JPanel menuPanel = new JPanel(new GridLayout(0, 1, 8, 8));
        menuPanel.setBackground(SIDEBAR_BG);
        menuPanel.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        String[][] menuItems = {
            {"Dashboard", HOME_CARD},
            {"Assigned Courses", "Courses"},
            {"Section Stats", "Stats"},
            {"Grade Weights", "Weights"},
            {"Profile / Settings", "Settings"}
        };

        for (String[] item : menuItems) {
            JButton b = createSidebarButton(item[0], item[1]);
            menuPanel.add(b);
            sidebarButtons.put(item[1], b);
        }

        sidebar.add(menuPanel, BorderLayout.NORTH);
        JPanel logoutWrapper = new JPanel(new FlowLayout(FlowLayout.CENTER, 0, 15));
        logoutWrapper.setBackground(SIDEBAR_BG);

        JButton btnLogout = createStyledLogoutButton("Logout");
        btnLogout.addActionListener(e -> {
            SessionManager.clear();
            dispose();
            new edu.univ.erp.ui.LoginFrame().setVisible(true);
        });

        logoutWrapper.add(btnLogout);
        sidebar.add(logoutWrapper, BorderLayout.SOUTH);
        sidebar.setVisible(false);

        return sidebar;
    }

    private JPanel buildContentPanel() {
        cardLayout = new CardLayout();
        JPanel mp = new JPanel(cardLayout);
        mp.setBackground(BACKGROUND_LIGHT);
        mp.setBorder(BorderFactory.createEmptyBorder(15, 15, 15, 15));

        JPanel homePanel = buildNavigationGrid();
        mp.add(homePanel, HOME_CARD);
        mp.add(new AssignedCoursesPanel(), "Courses");
        mp.add(new SectionStatsPanel(), "Stats");
        mp.add(new InstructorSettingsPanel(), "Settings");
        mp.add(new SectionWeightPanel(), "Weights");

        return mp;
    }

    private void showPanel(String panelName) {
        boolean isHome = panelName.equals(HOME_CARD);
        sidebarPanel.setVisible(!isHome);
        centralContainer.revalidate();
        centralContainer.repaint();

        getCardLayout().show(contentPanel, panelName);
        if (!isHome) {
            for (Map.Entry<String, JButton> entry : sidebarButtons.entrySet()) {
                JButton btn = entry.getValue();
                if (entry.getKey().equals(panelName)) {
                    btn.setBackground(PRIMARY_ACCENT.brighter());
                    btn.setForeground(Color.WHITE);
                } else {
                    btn.setBackground(SIDEBAR_BG);
                    btn.setForeground(Color.WHITE);
                }
            }
        }
    }

    private JPanel buildNavigationGrid() {
        JPanel wrapper = new JPanel(new BorderLayout(0, 40));
        wrapper.setBackground(BACKGROUND_LIGHT);
        JPanel welcomePanel = new JPanel(new FlowLayout(FlowLayout.CENTER));
        welcomePanel.setBackground(BACKGROUND_LIGHT);
        JLabel welcome = new JLabel(
                "Welcome back, " + SessionManager.getUsername(),
                SwingConstants.CENTER);
        welcome.setFont(WELCOME_FONT);
        welcome.setForeground(PRIMARY_ACCENT.darker());
        welcomePanel.add(welcome);

        JLabel prompt = new JLabel("Select an option to proceed to your module.", SwingConstants.CENTER);
        prompt.setFont(new Font("Segoe UI", Font.PLAIN, 16));
        prompt.setBorder(new EmptyBorder(5, 0, 0, 0));

        JPanel headerPanel = new JPanel(new BorderLayout());
        headerPanel.add(welcomePanel, BorderLayout.NORTH);
        headerPanel.add(prompt, BorderLayout.CENTER);
        headerPanel.setBackground(BACKGROUND_LIGHT);

        wrapper.add(headerPanel, BorderLayout.NORTH);
        JPanel centerContainer = new JPanel(new GridBagLayout());
        centerContainer.setBackground(BACKGROUND_LIGHT);
        JPanel grid = new JPanel(new GridLayout(2, 2, 40, 40));
        grid.setBackground(BACKGROUND_LIGHT);
        grid.setBorder(new EmptyBorder(30, 0, 30, 0));

        Object[][] buttons = {
            {"Assigned Courses", "Courses", COLOR_COURSES},
            {"Section Statistics", "Stats", COLOR_STATS},
            {"Grade Weights", "Weights", COLOR_WEIGHTS},
            {"Profile / Settings", "Settings", COLOR_SETTINGS}
        };

        for (Object[] btnData : buttons) {
            JButton button = createActionButton((String) btnData[0], (Color) btnData[2]);
            button.addActionListener(e -> showPanel((String) btnData[1]));
            grid.add(button);
        }
        centerContainer.add(grid);
        wrapper.add(centerContainer, BorderLayout.CENTER);
        return wrapper;
    }

    private JButton createActionButton(String text, Color background) {
        JButton button = new JButton(text);
        button.setFont(CARD_FONT);
        button.setBackground(background);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setPreferredSize(new Dimension(250, 150));

        button.putClientProperty("FlatLaf.style", "arc: 20");
        button.putClientProperty("JButton.buttonType", "roundRect");
        EmptyBorder padding = new EmptyBorder(25, 25, 25, 25);
        LineBorder roundedBorder = new LineBorder(background.darker().darker(), 1, true);

        button.setBorder(BorderFactory.createCompoundBorder(
                roundedBorder,
                padding
        ));

        button.putClientProperty("JComponent.outline", Color.BLACK);

        return button;
    }

    private JButton createSidebarButton(String text, String cardName) {
        JButton button = new JButton(text);
        button.setFont(SIDEBAR_FONT);
        button.setBackground(SIDEBAR_BG);
        button.setForeground(Color.WHITE);
        button.setHorizontalAlignment(SwingConstants.LEFT);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(10, 10, 10, 10));
        button.putClientProperty("FlatLaf.style", "arc: 8");

        button.addActionListener(e -> showPanel(cardName));
        return button;
    }

    private JButton createStyledLogoutButton(String text) {
        JButton button = new JButton(text);
        button.setFont(SIDEBAR_FONT);
        button.setBackground(LOGOUT_RED);
        button.setForeground(Color.WHITE);
        button.setFocusPainted(false);
        button.setBorder(new EmptyBorder(8, 20, 8, 20));
        button.putClientProperty("JButton.buttonType", "roundRect");
        return button;
    }

    private CardLayout getCardLayout() {
        return cardLayout;
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new InstructorDashboard().setVisible(true));
    }
}
