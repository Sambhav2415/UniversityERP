package edu.univ.erp.service;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.logging.Level;
import java.util.logging.Logger;

import edu.univ.erp.data.DatabaseManager;
import edu.univ.erp.util.SessionManager;

public class AccessControl {

    private static final Logger logger = Logger.getLogger(AccessControl.class.getName());

    public static boolean isMaintenanceOn() {
        final String sql = "SELECT setting_value FROM settings WHERE setting_key = 'maintenance_on' LIMIT 1";
        try (Connection conn = DatabaseManager.getErpConnection(); PreparedStatement ps = conn.prepareStatement(sql); ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                String v = rs.getString(1);
                return v != null && v.equalsIgnoreCase("true");
            }
            return false;
        } catch (Exception e) {
            logger.log(Level.WARNING, "Unable to read maintenance setting; treating as ON for safety.", e);
            return true;
        }
    }

    public static void assertWriteAllowed() {
        if (isMaintenanceOn()) {
            throw new IllegalStateException("System is in maintenance mode. Changes are not allowed.");
        }
    }

    public static boolean isCurrentUserAdmin() {
        String role = SessionManager.getRole();
        return role != null && role.equalsIgnoreCase("Admin");
    }
}
