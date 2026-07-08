package edu.univ.erp.ui.dashboards.admin;

import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JComboBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.service.AdminService;
import edu.univ.erp.util.AdminLogger;
import edu.univ.erp.util.Dialogs;
import edu.univ.erp.util.SessionManager;
import edu.univ.erp.util.ValidationUtils;
public class UserManagementPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    private JTextField txtUsername;
    private JTextField txtEmail;
    private JComboBox<String> cbRole;
    private JPasswordField txtPassword;
    private JButton btnAdd;
    private JButton btnToggle;
    private JButton btnDelete;
    private static final Color PRIMARY_ACCENT = new Color(75, 140, 200); 
    private static final Color BACKGROUND_LIGHT = new Color(245, 248, 250);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color STATUS_ACTIVE = new Color(70, 180, 140);
    private static final Color STATUS_INACTIVE = new Color(220, 70, 70);
    private static final Color TEXT_PRIMARY = new Color(50, 50, 50);

    public UserManagementPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BACKGROUND_LIGHT);
        setBorder(new EmptyBorder(25, 25, 25, 25));
        JLabel title = new JLabel("User Data", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(PRIMARY_ACCENT);
        add(title, BorderLayout.NORTH);
        model = new DefaultTableModel(new String[]{"ID", "Username", "Role", "Status"}, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };
        table = new JTable(model);

        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(230, 235, 240));
        table.setSelectionBackground(new Color(200, 220, 240));
        table.setFillsViewportHeight(true);
        table.setBorder(BorderFactory.createEmptyBorder());
        
        setupStatusRenderer();
        
        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        scrollPane.setBackground(CARD_BACKGROUND);

        add(scrollPane, BorderLayout.CENTER);
        JPanel southPanel = new JPanel(new BorderLayout(0, 15));
        southPanel.setBackground(BACKGROUND_LIGHT);
        JPanel formPanel = new JPanel(new GridLayout(2, 4, 20, 15));
        formPanel.setBackground(CARD_BACKGROUND);
        formPanel.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)), 
                "Add New User", 
                javax.swing.border.TitledBorder.LEFT, 
                javax.swing.border.TitledBorder.TOP, 
                new Font("Segoe UI", Font.BOLD, 16), 
                PRIMARY_ACCENT),
            new EmptyBorder(15, 15, 15, 15)
        ));
        txtUsername = new JTextField();
        txtEmail = new JTextField();
        cbRole = new JComboBox<>(new String[]{"Instructor", "Student"});
        txtPassword = new JPasswordField();
        Dimension preferredSize = new Dimension(200, 32);
        txtUsername.setPreferredSize(preferredSize);
        txtEmail.setPreferredSize(preferredSize);
        cbRole.setPreferredSize(preferredSize);
        txtPassword.setPreferredSize(preferredSize);
        
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 14);
        txtUsername.setFont(inputFont);
        txtEmail.setFont(inputFont);
        cbRole.setFont(inputFont);
        txtPassword.setFont(inputFont);
        formPanel.add(createLabel("Username:"));     formPanel.add(txtUsername);
        formPanel.add(createLabel("Role:"));         formPanel.add(cbRole);
        formPanel.add(createLabel("Password:"));     formPanel.add(txtPassword);
        formPanel.add(createLabel("Email:"));     formPanel.add(txtEmail);
        JPanel buttonsPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        buttonsPanel.setBackground(BACKGROUND_LIGHT);
        
        btnAdd = createStyledButton("Create User", PRIMARY_ACCENT);
        btnToggle = createStyledButton("Toggle Status", new Color(255, 165, 0));
        btnDelete = createStyledButton("Delete User", STATUS_INACTIVE); 

        buttonsPanel.add(btnAdd);
        buttonsPanel.add(btnToggle);
        buttonsPanel.add(btnDelete);

        southPanel.add(formPanel, BorderLayout.NORTH);
        southPanel.add(buttonsPanel, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);

        btnAdd.addActionListener(e -> addUser());
        btnToggle.addActionListener(e -> toggleStatus());
        btnDelete.addActionListener(e -> deleteUser());

        loadUsers();
    }
    private JLabel createLabel(String text) {
        JLabel label = new JLabel(text, SwingConstants.RIGHT);
        label.setFont(new Font("Segoe UI", Font.BOLD, 14));
        label.setForeground(TEXT_PRIMARY);
        return label;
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
    private void setupStatusRenderer() {
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable table, Object value, boolean isSelected, boolean hasFocus, int row, int column) {
                JLabel label = (JLabel) super.getTableCellRendererComponent(table, value, isSelected, hasFocus, row, column);
                
                if (column == 3) {
                    String status = (String) value;
                    label.setHorizontalAlignment(SwingConstants.CENTER);
                    
                    JPanel panel = new JPanel(new FlowLayout(FlowLayout.CENTER));
                    panel.setOpaque(true);
                    
                    JLabel statusLabel = new JLabel(status);
                    statusLabel.setFont(new Font("Segoe UI", Font.BOLD, 12));
                    statusLabel.setBorder(BorderFactory.createEmptyBorder(3, 8, 3, 8));
                    statusLabel.setOpaque(true);

                    if (status.equals("ACTIVE")) {
                        statusLabel.setBackground(STATUS_ACTIVE);
                        statusLabel.setForeground(Color.WHITE);
                    } else if (status.equals("INACTIVE")) {
                        statusLabel.setBackground(STATUS_INACTIVE);
                        statusLabel.setForeground(Color.WHITE);
                    } else {
                        statusLabel.setBackground(Color.GRAY);
                        statusLabel.setForeground(Color.WHITE);
                    }

                    if (isSelected) {
                        panel.setBackground(table.getSelectionBackground());
                    } else {
                        panel.setBackground(table.getBackground());
                    }
                    
                    panel.add(statusLabel);
                    return panel;

                } else {
                    label.setHorizontalAlignment(SwingConstants.LEFT);
                    return label;
                }
            }
        };
        table.getColumnModel().getColumn(3).setCellRenderer(renderer); 
        table.getColumnModel().getColumn(0).setMaxWidth(60);
    }
    private void loadUsers(){
        model.setRowCount(0);
        btnAdd.setEnabled(false);
        btnToggle.setEnabled(false);
        btnDelete.setEnabled(false);

        new SwingWorker<Void,Object[]>(){
            @Override
            protected Void doInBackground() throws Exception {
                String sql = "SELECT user_id, username, role, status FROM users_auth ORDER BY user_id DESC";
                try(Connection conn = DatabaseManager.getAuthConnection();
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery()){

                    while(rs.next()){
                        publish(new Object[]{
                                rs.getInt("user_id"),
                                rs.getString("username"),
                                rs.getString("role"),
                                rs.getString("status")
                        });
                    }
                }
                return null;
            }

            @Override
            protected void process(java.util.List<Object[]> rows){
                for(Object[] row : rows) model.addRow(row);
            }

            @Override
            protected void done(){
                btnAdd.setEnabled(true);
                btnToggle.setEnabled(true);
                btnDelete.setEnabled(true);
            }
        }.execute();
    }

    private void addUser(){
        String username = txtUsername.getText().trim();
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());
        String role = cbRole.getSelectedItem().toString();

        if(username.isEmpty() || password.isEmpty()){
            Dialogs.error(this, "Username and password are required.", "Validation Error");
            return;
        }

        if(!ValidationUtils.isValidName(username)){
            Dialogs.error(this, "Username must be alphabetic/spaces only.", "Validation Error");
            return;
        }

        if(!ValidationUtils.lengthBetween(username,3,100)){
            Dialogs.error(this, "Username length must be 3–100 characters.", "Validation Error");
            return;
        }

        if(!email.isEmpty() && !ValidationUtils.isEmail(email)){
            Dialogs.error(this, "Invalid email format!", "Validation Error");
            return;
        }

        if(!ValidationUtils.lengthBetween(password,6,128)){
            Dialogs.error(this, "Password must be at least 6 characters.", "Validation Error");
            return;
        }
        btnAdd.setEnabled(false);

        new SwingWorker<Void,Void>(){
            Exception error = null;

            @Override
            protected Void doInBackground(){
                try {
                    int newId = AdminService.createUserWithProfile(username, role, password, email);
                    AdminLogger.log(SessionManager.getUsername(), "ADD_USER",
                            "Created " + role + " user: " + username + " (ID=" + newId + ")");
                }
                catch(SQLException ex){
                    error = ex;
                }
                return null;
            }

            @Override
            protected void done(){
                btnAdd.setEnabled(true);

                if(error != null){
                    if(error.getMessage().contains("Duplicate")){
                        Dialogs.error(UserManagementPanel.this,
                                "Username already exists! Try another.",
                                "Duplicate User");
                    } else {
                        Dialogs.error(UserManagementPanel.this,
                                "Error creating user: " + error.getMessage(),
                                "DB Error");
                    }
                } else {
                    Dialogs.info(UserManagementPanel.this, "User added successfully!", "Success");
                    txtUsername.setText("");
                    txtPassword.setText("");
                    txtEmail.setText("");
                    loadUsers();
                }
            }
        }.execute();
    }
    private void toggleStatus(){
        int r = table.getSelectedRow();
        if(r == -1){
            Dialogs.error(this, "Select a user first.", "Select");
            return;
        }

        int userId = (int) model.getValueAt(r,0);
        String current = (String) model.getValueAt(r,3);
        String next = current.equals("ACTIVE") ? "INACTIVE" : "ACTIVE";

        if(!Dialogs.confirm(this, "Set user status to " + next + " ?", "Confirm Status Change")) return;

        btnToggle.setEnabled(false);

        new SwingWorker<Void,Void>(){
            Exception err;

            @Override
            protected Void doInBackground(){
                String sql = "UPDATE users_auth SET status=?, updated_at=NOW() WHERE user_id=?";

                try(Connection conn = DatabaseManager.getAuthConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)){

                    ps.setString(1, next);
                    ps.setInt(2, userId);
                    ps.executeUpdate();
                }
                catch(Exception e){ err = e; }

                return null;
            }

            @Override
            protected void done(){
                btnToggle.setEnabled(true);

                if(err != null){
                    Dialogs.error(UserManagementPanel.this,
                            "Error updating status: " + err.getMessage(),
                            "DB Error");
                } else {
                    AdminLogger.log(SessionManager.getUsername(), "TOGGLE_STATUS",
                            "User " + userId + " set to " + next);

                    Dialogs.info(UserManagementPanel.this,
                            "Status updated successfully!",
                            "Success");

                    loadUsers();
                }
            }
        }.execute();
    }
    private void deleteUser(){
        int r = table.getSelectedRow();
        if(r == -1){
            Dialogs.error(this, "Select a user first!", "Select");
            return;
        }

        int userId = (int) model.getValueAt(r,0);
        String username = (String) model.getValueAt(r,1);

        if(!Dialogs.confirm(this, "Permanently delete user '" + username + "' (ID: " + userId + ")? This cannot be undone!", "Confirm Deletion"))
            return;

        btnDelete.setEnabled(false);

        new SwingWorker<Void,Void>(){
            Exception err;

            @Override
            protected Void doInBackground(){
                String sql = "DELETE FROM users_auth WHERE user_id=?";

                try(Connection conn = DatabaseManager.getAuthConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)){

                    ps.setInt(1, userId);
                    ps.executeUpdate();

                }
                catch(SQLException ex){ err = ex; }

                return null;
            }

            @Override
            protected void done(){
                btnDelete.setEnabled(true);

                if(err != null){
                    Dialogs.error(UserManagementPanel.this,
                            "Error deleting user: " + err.getMessage(),
                            "DB Error");
                } else {
                    AdminLogger.log(SessionManager.getUsername(),"DELETE_USER",
                            "Deleted user ID " + userId + " (" + username + ")");

                    Dialogs.info(UserManagementPanel.this,
                            "User deleted successfully!",
                            "Success");

                    loadUsers();
                }
            }
        }.execute();
    }
}