package edu.univ.erp.ui.dashboards.admin;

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

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JPasswordField;
import javax.swing.JScrollPane;
import javax.swing.JTable;
import javax.swing.JTextField;
import javax.swing.SwingConstants;
import javax.swing.SwingWorker;
import javax.swing.border.EmptyBorder;
import javax.swing.table.DefaultTableModel;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.AdminLogger;
import edu.univ.erp.util.Dialogs;
import edu.univ.erp.util.PasswordUtils;
import edu.univ.erp.util.SessionManager;
import edu.univ.erp.util.ValidationUtils;

public class ManageAdminsPanel extends JPanel {

    private JTable table;
    private DefaultTableModel model;

    private JTextField txtUsername;
    private JTextField txtEmail;
    private JPasswordField txtPassword;
    private JButton btnCreate;
    private JButton btnToggle;
    private JButton btnResetPassword;
    private JButton btnDelete;
    private static final Color PRIMARY_ACCENT = new Color(75, 140, 200); 
    private static final Color BACKGROUND_LIGHT = new Color(245, 248, 250);
    private static final Color CARD_BACKGROUND = Color.WHITE;
    private static final Color STATUS_ACTIVE = new Color(70, 180, 140);
    private static final Color STATUS_INACTIVE = new Color(220, 70, 70);
    private static final Color TEXT_PRIMARY = new Color(50, 50, 50);

    public ManageAdminsPanel() {
        setLayout(new BorderLayout(20, 20));
        setBackground(BACKGROUND_LIGHT);
        setBorder(new EmptyBorder(25, 25, 25, 25));
        JLabel title = new JLabel("Admin Accounts", SwingConstants.LEFT);
        title.setFont(new Font("Segoe UI", Font.BOLD, 26));
        title.setForeground(PRIMARY_ACCENT);
        add(title, BorderLayout.NORTH);
        model = new DefaultTableModel(new String[]{"ID","Username","Email","Role","Status"}, 0){
            @Override public boolean isCellEditable(int r,int c){ return false; }
        };
        table = new JTable(model);
        table.setRowHeight(30);
        table.setFont(new Font("Segoe UI", Font.PLAIN, 14));
        table.getTableHeader().setFont(new Font("Segoe UI", Font.BOLD, 14));
        table.getTableHeader().setBackground(new Color(230, 235, 240));
        table.setSelectionBackground(new Color(200, 220, 240));
        table.setFillsViewportHeight(true);
        table.setBorder(BorderFactory.createEmptyBorder());

        JScrollPane scrollPane = new JScrollPane(table);
        scrollPane.setBorder(BorderFactory.createLineBorder(new Color(220, 220, 220), 1));
        scrollPane.setBackground(CARD_BACKGROUND);
        add(scrollPane, BorderLayout.CENTER);
        JPanel southPanel = new JPanel(new BorderLayout(0, 15));
        southPanel.setBackground(BACKGROUND_LIGHT);
        JPanel form = new JPanel(new GridLayout(2, 4, 20, 15));
        form.setBackground(CARD_BACKGROUND);
        form.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(new Color(220, 220, 220)), 
                "Create New Admin", 
                javax.swing.border.TitledBorder.LEFT, 
                javax.swing.border.TitledBorder.TOP, 
                new Font("Segoe UI", Font.BOLD, 16), 
                PRIMARY_ACCENT),
            new EmptyBorder(15, 15, 15, 15)
        ));
        
        txtUsername = new JTextField();
        txtEmail = new JTextField();
        txtPassword = new JPasswordField();
        Dimension preferredSize = new Dimension(200, 32);
        Font inputFont = new Font("Segoe UI", Font.PLAIN, 14);
        txtUsername.setFont(inputFont);
        txtEmail.setFont(inputFont);
        txtPassword.setFont(inputFont);
        form.add(createLabel("Username:"));
        form.add(txtUsername);
        form.add(createLabel("Email:"));
        form.add(txtEmail);
        form.add(createLabel("Password:"));
        form.add(txtPassword);
        form.add(new JLabel(""));
        form.add(new JLabel(""));
        JPanel actions = new JPanel(new FlowLayout(FlowLayout.CENTER, 25, 10));
        actions.setBackground(BACKGROUND_LIGHT);
        
        btnCreate = createStyledButton("Create Admin", PRIMARY_ACCENT);
        btnToggle = createStyledButton("Toggle Status", new Color(255, 165, 0));
        btnResetPassword = createStyledButton("Reset Password", new Color(100, 100, 200));
        btnDelete = createStyledButton("Delete Admin", STATUS_INACTIVE); 

        actions.add(btnCreate);
        actions.add(btnToggle);
        actions.add(btnResetPassword);
        actions.add(btnDelete);

        southPanel.add(form, BorderLayout.NORTH);
        southPanel.add(actions, BorderLayout.SOUTH);

        add(southPanel, BorderLayout.SOUTH);
        btnCreate.addActionListener(e -> createAdmin());
        btnToggle.addActionListener(e -> toggleStatus());
        btnResetPassword.addActionListener(e -> resetPassword());
        btnDelete.addActionListener(e -> deleteAdmin());

        loadAdmins();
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
    private void loadAdmins(){
        model.setRowCount(0);

        new SwingWorker<Void,Object[]>(){
            @Override
            protected Void doInBackground() throws Exception {
                String sql = "SELECT user_id, username, email, role, status FROM users_auth WHERE role='Admin' ORDER BY user_id DESC";

                try(Connection conn = DatabaseManager.getAuthConnection();
                    PreparedStatement ps = conn.prepareStatement(sql);
                    ResultSet rs = ps.executeQuery()){

                    while(rs.next()){
                        publish(new Object[]{
                                rs.getInt("user_id"),
                                rs.getString("username"),
                                rs.getString("email"),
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
        }.execute();
    }

    private void createAdmin(){
        String username = txtUsername.getText().trim();
        String email = txtEmail.getText().trim();
        String password = new String(txtPassword.getPassword());
        if(username.isEmpty() || password.isEmpty()){
            Dialogs.error(this, "Username and password are required.", "Validation Error");
            return;
        }

        if(!ValidationUtils.isValidName(username)){
            Dialogs.error(this, "Username must contain alphabets and spaces only.", "Invalid Username");
            return;
        }

        if(!ValidationUtils.lengthBetween(username,3,100)){
            Dialogs.error(this, "Username length must be between 3 and 100.", "Invalid Username");
            return;
        }

        if(!email.isEmpty() && !ValidationUtils.isEmail(email)){
            Dialogs.error(this, "Invalid email format!", "Email Error");
            return;
        }

        if(password.length() < 6){
            Dialogs.error(this, "Password must be at least 6 characters.", "Password Error");
            return;
        }

        btnCreate.setEnabled(false);

        new SwingWorker<Void,Void>(){
            Exception error = null;

            @Override
            protected Void doInBackground(){
                String hashed = PasswordUtils.hashPassword(password);
                String sql = "INSERT INTO users_auth(username, role, password_hash, email, status, created_at) VALUES (?, 'Admin', ?, ?, 'ACTIVE', NOW())";

                try(Connection conn = DatabaseManager.getAuthConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)){
                    ps.setString(1, username);
                    ps.setString(2, hashed);
                    ps.setString(3, email.isEmpty() ? null : email);
                    ps.executeUpdate();
                }
                catch(SQLException ex){ error = ex; }

                return null;
            }

            @Override
            protected void done(){
                btnCreate.setEnabled(true);

                if(error != null){
                    if(error.getMessage().contains("Duplicate")){
                        Dialogs.error(ManageAdminsPanel.this, "Username already exists!", "Error");
                    } else {
                        Dialogs.error(ManageAdminsPanel.this, "Failed to create admin: " + error.getMessage(), "DB Error");
                    }
                } else {
                    AdminLogger.log(SessionManager.getUsername(), "ADD_ADMIN", "Created admin: " + username);

                    Dialogs.info(ManageAdminsPanel.this, "Admin created successfully!", "Success");
                    txtUsername.setText("");
                    txtPassword.setText("");
                    txtEmail.setText("");
                    loadAdmins();
                }
            }
        }.execute();
    }
    private void toggleStatus(){
        int row = table.getSelectedRow();
        if(row == -1){
            Dialogs.error(this, "Select an admin first.", "Select");
            return;
        }

        int id = (int) model.getValueAt(row,0);
        String status = (String) model.getValueAt(row,4);
        String next = status.equals("ACTIVE") ? "INACTIVE" : "ACTIVE";

        if(!Dialogs.confirm(this, "Set status to " + next + " ?", "Confirm")) return;

        new SwingWorker<Void,Void>(){
            Exception err;

            @Override
            protected Void doInBackground(){
                String sql = "UPDATE users_auth SET status=? WHERE user_id=?";
                try(Connection conn = DatabaseManager.getAuthConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)){
                    ps.setString(1, next);
                    ps.setInt(2, id);
                    ps.executeUpdate();
                }
                catch(SQLException e){ err = e; }

                return null;
            }

            @Override
            protected void done(){
                if(err != null){
                    Dialogs.error(ManageAdminsPanel.this, "Error updating status: " + err.getMessage(), "Error");
                } else {
                    AdminLogger.log(SessionManager.getUsername(),"TOGGLE_ADMIN", "Admin " + id + " -> " + next);
                    Dialogs.info(ManageAdminsPanel.this, "Status updated successfully.", "Success");
                    loadAdmins();
                }
            }
        }.execute();
    }
    private void resetPassword(){
        int row = table.getSelectedRow();
        if(row == -1){
            Dialogs.error(this, "Select an admin first!", "Select");
            return;
        }

        int id = (int) model.getValueAt(row,0);

        String newPass = JOptionPane.showInputDialog(this,"Enter new password:");
        if(newPass == null) return;
        if(newPass.length() < 6){
            Dialogs.error(this, "Password must be ≥ 6 characters.", "Error");
            return;
        }

        if(!Dialogs.confirm(this,"Reset password for admin ID " + id + "?", "Confirm")) return;

        new SwingWorker<Void,Void>(){
            Exception err;

            @Override
            protected Void doInBackground(){
                String sql = "UPDATE users_auth SET password_hash=?, password_reset_token=NULL, password_reset_expires=NULL WHERE user_id=?";
                try(Connection conn = DatabaseManager.getAuthConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)){
                    ps.setString(1, PasswordUtils.hashPassword(newPass));
                    ps.setInt(2, id);
                    ps.executeUpdate();
                } catch(SQLException e){ err = e; }
                return null;
            }

            @Override
            protected void done(){
                if(err != null){
                    Dialogs.error(ManageAdminsPanel.this, "Failed to reset password: " + err.getMessage(), "Error");
                } else {
                    AdminLogger.log(SessionManager.getUsername(),"RESET_PASS", "Reset password for admin " + id);
                    Dialogs.info(ManageAdminsPanel.this,"Password reset successfully!", "Success");
                }
            }
        }.execute();
    }
    private void deleteAdmin(){
        int row = table.getSelectedRow();
        if(row == -1){
            Dialogs.error(this, "Select an admin first!", "Select");
            return;
        }

        int id = (int) model.getValueAt(row,0);

        if(!Dialogs.confirm(this, "Delete admin ID " + id + "? This cannot be undone!", "Confirm Delete"))
            return;

        new SwingWorker<Void,Void>(){
            Exception err;

            @Override
            protected Void doInBackground(){
                String sql = "DELETE FROM users_auth WHERE user_id=?";
                try(Connection conn = DatabaseManager.getAuthConnection();
                    PreparedStatement ps = conn.prepareStatement(sql)){
                    ps.setInt(1, id);
                    ps.executeUpdate();
                }
                catch(Exception e){ err = e; }

                return null;
            }

            @Override
            protected void done(){
                if(err != null){
                    Dialogs.error(ManageAdminsPanel.this,"Failed to delete admin: " + err.getMessage(),"Error");
                } else {
                    AdminLogger.log(SessionManager.getUsername(), "DELETE_ADMIN", "Deleted admin ID " + id);
                    Dialogs.info(ManageAdminsPanel.this, "Admin deleted.", "Success");
                    loadAdmins();
                }
            }
        }.execute();
    }
}