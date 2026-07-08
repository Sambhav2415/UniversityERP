package edu.univ.erp.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.logging.Level;
import java.util.logging.Logger;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.PasswordUtils;

public class AdminService {

    private static final Logger logger = Logger.getLogger(AdminService.class.getName());

    public static int createUserWithProfile(String username, String role, String plainPassword, String email) throws SQLException {
        if (username == null || username.isBlank()) {
            throw new IllegalArgumentException("username required");
        }
        if (role == null || role.isBlank()) {
            throw new IllegalArgumentException("role required");
        }
        if (plainPassword == null || plainPassword.isBlank()) {
            throw new IllegalArgumentException("password required");
        }

        String hashed = PasswordUtils.hashPassword(plainPassword);
        int userId;
        final String insertAuthSql = "INSERT INTO users_auth (username, role, password_hash, email, status, created_at) VALUES (?,?,?,?, 'ACTIVE', NOW())";
        try (Connection authConn = DatabaseManager.getAuthConnection(); PreparedStatement ins = authConn.prepareStatement(insertAuthSql, Statement.RETURN_GENERATED_KEYS)) {

            ins.setString(1, username);
            ins.setString(2, role);
            ins.setString(3, hashed);
            ins.setString(4, email);
            ins.executeUpdate();
            try (ResultSet gk = ins.getGeneratedKeys()) {
                if (gk.next()) {
                    userId = gk.getInt(1); 
                }else {
                    throw new SQLException("Failed to retrieve generated user_id");
                }
            }
        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "Failed to create user in auth DB", ex);
            throw ex;
        }
        boolean profileOk = false;
        try (Connection erpConn = DatabaseManager.getErpConnection()) {
            if ("Student".equalsIgnoreCase(role)) {
                final String insertStudent = "INSERT INTO students (user_id, roll_no, program, year, name, created_at) VALUES (?, ?, ?, ?, ?, NOW())";
                try (PreparedStatement ps = erpConn.prepareStatement(insertStudent)) {
                    ps.setInt(1, userId);
                    ps.setString(2, "AUTO-" + userId);
                    ps.setString(3, "B.Tech CSE");
                    ps.setInt(4, 1);
                    ps.setString(5, username);
                    ps.executeUpdate();
                    profileOk = true;
                }
            } else if ("Instructor".equalsIgnoreCase(role)) {
                final String insertInst = "INSERT INTO instructors (user_id, name, email, status, created_at) VALUES (?, ?, ?, 'ACTIVE', NOW())";
                try (PreparedStatement ps = erpConn.prepareStatement(insertInst)) {
                    ps.setInt(1, userId);
                    ps.setString(2, username);
                    ps.setString(3, email);
                    ps.executeUpdate();
                    profileOk = true;
                }
            } else {
                profileOk = true;
            }
        } catch (SQLException ex) {
            profileOk = false;
            logger.log(Level.WARNING, "Failed to create ERP profile for user " + userId, ex);
        }

        if (!profileOk) {
            try (Connection c = DatabaseManager.getAuthConnection(); PreparedStatement del = c.prepareStatement("DELETE FROM users_auth WHERE user_id = ?")) {
                del.setInt(1, userId);
                del.executeUpdate();
                logger.warning("ERP profile creation failed; deleted auth user " + userId);
            } catch (SQLException ex) {
                logger.log(Level.SEVERE, "Failed to rollback auth user creation for user " + userId, ex);
                throw new SQLException("Failed to create ERP profile and failed to rollback auth user; manual cleanup required", ex);
            }
            throw new SQLException("Failed to create ERP profile; user creation rolled back.");
        }

        logger.info("Created user " + username + " with user_id=" + userId + " and role=" + role);
        return userId;
    }
}
