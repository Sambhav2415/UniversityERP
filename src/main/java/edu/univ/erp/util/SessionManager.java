package edu.univ.erp.util;

public class SessionManager {

    private static int userId;
    private static String username;
    private static String role;
    private static boolean maintenanceMode = false;   // NEW FLAG

    public static void startSession(int id, String user, String userRole) {
        userId = id;
        username = user;
        role = userRole;
    }

    // ---- Maintenance Mode Controls ----
    public static void enableMaintenance() {
        maintenanceMode = true;
    }

    public static void disableMaintenance() {
        maintenanceMode = false;
    }

    public static boolean isMaintenanceMode() {
        return maintenanceMode;
    }
    // -----------------------------------

    public static int getUserId() {
        return userId;
    }

    public static String getUsername() {
        return username;
    }

    public static String getRole() {
        return role;
    }

    public static boolean isAdmin() {
        return role != null && role.equalsIgnoreCase("Admin");
    }

    public static void clear() {
        userId = 0;
        username = null;
        role = null;
        maintenanceMode = false;   // reset
    }
}
