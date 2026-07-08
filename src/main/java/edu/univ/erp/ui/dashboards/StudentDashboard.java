package edu.univ.erp.ui.dashboards;

import java.awt.BorderLayout;
import java.awt.CardLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Insets;

import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.SwingConstants;
import javax.swing.SwingUtilities;
import javax.swing.UIManager;
import javax.swing.border.Border; 

import com.formdev.flatlaf.intellijthemes.FlatLightFlatIJTheme;

import edu.univ.erp.ui.LoginFrame;
import edu.univ.erp.ui.dashboards.student.EnrollmentsPanel;
import edu.univ.erp.ui.dashboards.student.PerformancePanel;
import edu.univ.erp.ui.dashboards.student.ProfilePanel;
import edu.univ.erp.ui.dashboards.student.RegistrationPanel;
import edu.univ.erp.ui.dashboards.student.TimetablePanel;
import edu.univ.erp.util.SessionManager; 

public class StudentDashboard extends JFrame {
    private static final Color PRIMARY_BLUE = new Color(0, 105, 179); 
    private static final Color SIDEBAR_BG = new Color(38, 50, 56); 
    private static final Color CONTENT_BG = Color.WHITE;
    private static final Color DANGER_RED = new Color(200, 30, 40); 
    private static final Color TEXT_DARK = new Color(52, 58, 64);
    private static final Color SIDEBAR_TEXT = Color.WHITE; 
    private static final Color HOVER_COLOR = new Color(55, 71, 79);
    private static final Color CATEGORY_TITLE = new Color(150, 150, 150);
    private static final Border PADDING_BORDER = BorderFactory.createEmptyBorder(8, 15, 8, 12);
    private static final Border ACTIVE_BORDER_LEFT = BorderFactory.createMatteBorder(0, 5, 0, 0, PRIMARY_BLUE);
    private static final Border ACTIVE_COMPOUND_BORDER = BorderFactory.createCompoundBorder(
        ACTIVE_BORDER_LEFT, 
        BorderFactory.createEmptyBorder(8, 10, 8, 12) 
    );

    private CardLayout cardLayout;
    private JPanel mainPanel;
    private JPanel sidebarPanel; 
    private SidebarButton activeButton = null;
    private static final String DEFAULT_CARD = "Profile"; 
    private EnrollmentsPanel enrollmentsPanel;
    private RegistrationPanel registrationPanel;
    private TimetablePanel timetablePanel;
    private ProfilePanel profilePanel;
    private PerformancePanel performancePanel;
    
    public StudentDashboard() {
        FlatLightFlatIJTheme.setup(); 
        UIManager.put("Panel.background", CONTENT_BG);

        setTitle("University ERP - Student Dashboard");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1350, 820);
        setMinimumSize(new Dimension(1000, 600));
        setLocationRelativeTo(null);
        setLayout(new BorderLayout());
        getContentPane().setBackground(CONTENT_BG); 

        enrollmentsPanel = new EnrollmentsPanel();
        registrationPanel = new RegistrationPanel();
        timetablePanel = new TimetablePanel();
        profilePanel = new ProfilePanel();
        performancePanel = new PerformancePanel();
        add(createHeader(), BorderLayout.NORTH);
        sidebarPanel = createSidebar();
        add(sidebarPanel, BorderLayout.WEST); 
        add(createMainPanel(), BorderLayout.CENTER); 
        SwingUtilities.invokeLater(() -> {
            switchPanel(DEFAULT_CARD); 
        });

        setVisible(true);
    }
    public void switchPanel(String cardName) {
        cardLayout.show(mainPanel, cardName);
        activateButtonForCard(cardName);
        refreshPanel(cardName);
    }
    private JPanel createHeader() {
        JPanel header = new JPanel(new BorderLayout());
        header.setBackground(CONTENT_BG);
        header.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(220, 220, 220)),
            BorderFactory.createEmptyBorder(15, 20, 15, 20)
        ));

        JLabel lblTitle = new JLabel("University ERP");
        lblTitle.setFont(new Font("Segoe UI", Font.BOLD, 22)); 
        lblTitle.setForeground(TEXT_DARK); 
        JButton btnDashboard = new JButton("My Profile");
        btnDashboard.setFont(new Font("Segoe UI", Font.BOLD, 14));
        btnDashboard.setBackground(PRIMARY_BLUE);
        btnDashboard.setForeground(Color.WHITE);
        btnDashboard.setFocusPainted(false);
        btnDashboard.addActionListener(e -> switchPanel(DEFAULT_CARD));

        JPanel eastPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT, 15, 0));
        eastPanel.setBackground(CONTENT_BG);
        
        JLabel lblUser = new JLabel("Welcome, " + SessionManager.getUsername());
        lblUser.setFont(new Font("Segoe UI", Font.PLAIN, 15));
        lblUser.setForeground(TEXT_DARK);

        eastPanel.add(btnDashboard);
        eastPanel.add(lblUser);

        header.add(lblTitle, BorderLayout.WEST);
        header.add(eastPanel, BorderLayout.EAST);

        return header;
    }

    private JPanel createSidebar() {
        JPanel sidebar = new JPanel();
        sidebar.setBackground(SIDEBAR_BG); 
        sidebar.setPreferredSize(new Dimension(250, 0)); 
        sidebar.setLayout(new BoxLayout(sidebar, BoxLayout.Y_AXIS));
        sidebar.setBorder(BorderFactory.createEmptyBorder(20, 5, 20, 5)); 

        sidebar.add(createCategoryTitle("CORE"));
        sidebar.add(createButton("My Profile", "Profile")); 
        sidebar.add(Box.createRigidArea(new Dimension(0, 5))); 
        sidebar.add(createCategoryTitle("ACADEMICS"));
        sidebar.add(createButton("Enrollments", "Enrollments"));
        sidebar.add(createButton("Timetable", "Timetable"));
        sidebar.add(createButton("Performance", "Performance"));
        sidebar.add(Box.createRigidArea(new Dimension(0, 5))); 
        sidebar.add(createCategoryTitle("PLANNING & SUPPORT"));
        sidebar.add(createButton("Register / Drop", "Register"));

        sidebar.add(Box.createVerticalGlue());
        JButton logout = new JButton("Logout");
        logout.setMaximumSize(new Dimension(Integer.MAX_VALUE, 45)); 
        logout.setHorizontalAlignment(SwingConstants.CENTER); 
        logout.setBackground(DANGER_RED);
        logout.setForeground(Color.WHITE);
        logout.setFont(new Font("Segoe UI", Font.BOLD, 15));
        logout.setMargin(new Insets(10, 10, 10, 10)); 
        logout.setFocusPainted(false);
        logout.setBorder(BorderFactory.createEmptyBorder(10, 15, 10, 15)); 
        logout.addActionListener(e -> {
            SessionManager.clear();
            dispose();
            new LoginFrame().setVisible(true);
        });

        sidebar.add(logout);
        return sidebar;
    }
    
    private JLabel createCategoryTitle(String title) {
        JLabel lbl = new JLabel(title);
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 12));
        lbl.setForeground(CATEGORY_TITLE); 
        lbl.setBorder(BorderFactory.createEmptyBorder(10, 15, 5, 0)); 
        lbl.setAlignmentX(LEFT_ALIGNMENT);
        return lbl;
    }

    private SidebarButton createButton(String text, String card) {
        SidebarButton btn = new SidebarButton(text, card);

        btn.addActionListener(e -> {
            switchPanel(card);
        });

        return btn;
    }

    private void activateButtonForCard(String cardName) {
        for (java.awt.Component comp : sidebarPanel.getComponents()) {
            if (comp instanceof SidebarButton btn && btn.getCardName().equals(cardName)) {
                activateButton(btn);
                return;
            }
        }
    }
    
    private void activateButton(SidebarButton btn) {
        if (activeButton != null) activeButton.setInactive();
        btn.setActive();
        activeButton = btn;
    }

    private JPanel createMainPanel() {
        cardLayout = new CardLayout();
        mainPanel = new JPanel(cardLayout);
        mainPanel.setBackground(CONTENT_BG);
        mainPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createEmptyBorder(15, 15, 15, 15),
            BorderFactory.createLineBorder(new Color(220, 220, 220), 1) 
        ));
        mainPanel.add(profilePanel, "Profile"); 
        mainPanel.add(enrollmentsPanel, "Enrollments");
        mainPanel.add(registrationPanel, "Register");
        mainPanel.add(timetablePanel, "Timetable");
        mainPanel.add(performancePanel, "Performance");
        

        return mainPanel;
    }

    public void refreshPanel(String card) {
        SwingUtilities.invokeLater(() -> {
            try {
                switch (card) {
                    case "Enrollments" -> enrollmentsPanel.reloadData();
                    case "Timetable" -> timetablePanel.reloadData();
                    case "Performance" -> performancePanel.reloadData();
                    case "Profile" -> profilePanel.reloadData();
                }
            } catch (Exception ex) {
                ex.printStackTrace();
            }
        });
    }
    private class SidebarButton extends JButton {
        private String cardName;
        
        public SidebarButton(String text, String cardName) {
            super(text);
            this.cardName = cardName;
            setMaximumSize(new Dimension(Integer.MAX_VALUE, 40)); 
            setHorizontalAlignment(SwingConstants.LEFT); 
            
            setInactive();
            
            setFont(new Font("Segoe UI", Font.PLAIN, 14)); 
            setFocusPainted(false);
            
            addMouseListener(new java.awt.event.MouseAdapter() {
                public void mouseEntered(java.awt.event.MouseEvent evt) {
                    if (activeButton != SidebarButton.this) {
                        setBackground(HOVER_COLOR); 
                    }
                }
                public void mouseExited(java.awt.event.MouseEvent evt) {
                    if (activeButton != SidebarButton.this) {
                        setInactive(); 
                    }
                }
            });
        }
        
        public String getCardName() {
            return cardName;
        }

        public void setActive() {
            setBackground(PRIMARY_BLUE); 
            setForeground(Color.WHITE); 
            setFont(new Font("Segoe UI", Font.BOLD, 14)); 
            setBorder(ACTIVE_COMPOUND_BORDER); 
        }

        public void setInactive() {
            setBackground(SIDEBAR_BG); 
            setForeground(SIDEBAR_TEXT); 
            setFont(new Font("Segoe UI", Font.PLAIN, 14)); 
            setBorder(PADDING_BORDER); 
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new StudentDashboard();
        });
    }
}