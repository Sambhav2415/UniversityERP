package edu.univ.erp.util;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.util.logging.Level;
import java.util.logging.Logger;

import edu.univ.erp.data.DatabaseManager;

public class AdminLogger {

    private static final Logger logger = Logger.getLogger(AdminLogger.class.getName());

    public static void log(String adminUsername, String actionType, String description) {
        if (adminUsername == null) {
            adminUsername = "SYSTEM";
        }
        final String sql = "INSERT INTO admin_logs (admin_username, action_type, action_description) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseManager.getErpConnection(); PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, adminUsername);
            ps.setString(2, actionType);
            ps.setString(3, description);
            ps.executeUpdate();
        } catch (Exception e) {
            logger.log(Level.WARNING, "[AdminLogger] Failed to log action: " + e.getMessage(), e);
        }
    }
}
