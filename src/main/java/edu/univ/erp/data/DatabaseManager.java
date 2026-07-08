package edu.univ.erp.data;

import java.io.FileInputStream;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;
import java.util.concurrent.ConcurrentHashMap;
import java.util.logging.Level;
import java.util.logging.Logger;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

public class DatabaseManager {

    private static final Logger logger = Logger.getLogger(DatabaseManager.class.getName());

    private static HikariDataSource authDataSource;
    private static HikariDataSource erpDataSource;
    private static final ConcurrentHashMap<String, String> ERP_CONFIG = new ConcurrentHashMap<>();

    static {
        Properties props = new Properties();
        try (InputStream in = new FileInputStream("config.properties")) {
            props.load(in);
            logger.info("Loaded config.properties");
        } catch (Exception e) {
            logger.fine("No config.properties loaded; will use environment variables / defaults.");
        }

        try {
            String authUrl = getenvOrProp("DB_AUTH_URL", props, "jdbc:mysql://localhost:3306/auth_db");
            String authUser = getenvOrProp("DB_AUTH_USER", props, "root");
            String authPass = getenvOrProp("DB_AUTH_PASSWORD", props, "");
            HikariConfig authConfig = new HikariConfig();
            authConfig.setJdbcUrl(authUrl);
            authConfig.setUsername(authUser);
            authConfig.setPassword(authPass);
            authConfig.setMaximumPoolSize(5);
            authConfig.setDriverClassName("com.mysql.cj.jdbc.Driver");
            authConfig.setConnectionTestQuery("SELECT 1");
            authConfig.setMinimumIdle(1);
            authConfig.setPoolName("auth-pool");
            authConfig.setLeakDetectionThreshold(15_000);

            authDataSource = new HikariDataSource(authConfig);
            logger.info("Auth datasource initialized.");

            String erpUrl = getenvOrProp("DB_ERP_URL", props, "jdbc:mysql://localhost:3306/erp_db");
            String erpUser = getenvOrProp("DB_ERP_USER", props, authUser);
            String erpPass = getenvOrProp("DB_ERP_PASSWORD", props, authPass);
            ERP_CONFIG.put("DB_URL", erpUrl);
            ERP_CONFIG.put("DB_USER", erpUser);
            ERP_CONFIG.put("DB_PASS", erpPass);
            ERP_CONFIG.put("DB_NAME", erpUrl.substring(erpUrl.lastIndexOf('/') + 1));
            HikariConfig erpConfig = new HikariConfig();
            erpConfig.setJdbcUrl(erpUrl);
            erpConfig.setUsername(erpUser);
            erpConfig.setPassword(erpPass);
            erpConfig.setMaximumPoolSize(5);
            erpConfig.setDriverClassName("com.mysql.cj.jdbc.Driver");
            erpConfig.setConnectionTestQuery("SELECT 1");
            erpConfig.setMinimumIdle(1);
            erpConfig.setPoolName("erp-pool");
            erpConfig.setLeakDetectionThreshold(15_000);

            erpDataSource = new HikariDataSource(erpConfig);
            logger.info("ERP datasource initialized.");

        } catch (Exception e) {
            logger.log(Level.SEVERE, "Failed to initialize database pools (fatal).", e);
            System.err.println("Fatal: could not initialize database connections. See logs.");
            System.exit(1);
        }
    }

    private static String getenvOrProp(String name, Properties props, String defaultVal) {
        String v = System.getenv(name);
        if (v != null && !v.isBlank()) {
            return v;
        }
        v = props.getProperty(name);
        if (v != null && !v.isBlank()) {
            return v;
        }
        return defaultVal;
    }

    public static Connection getAuthConnection() throws SQLException {
        if (authDataSource == null) {
            throw new SQLException("Auth datasource not initialized");
        }
        return authDataSource.getConnection();
    }

    public static Connection getErpConnection() throws SQLException {
        if (erpDataSource == null) {
            throw new SQLException("ERP datasource not initialized");
        }
        return erpDataSource.getConnection();
    }

    public static void close() {
        try {
            if (authDataSource != null) {
                authDataSource.close();
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error closing auth datasource", e);
        }
        try {
            if (erpDataSource != null) {
                erpDataSource.close();
            }
        } catch (Exception e) {
            logger.log(Level.WARNING, "Error closing erp datasource", e);
        }
    }

    public static void ensureStudentExists(int userId) {
        final String checkSql = "SELECT COUNT(*) FROM students WHERE user_id = ?";
        final String insertSql = "INSERT INTO students (user_id, roll_no, program, year, name) VALUES (?, ?, ?, ?, ?)";
        try (Connection conn = getErpConnection(); java.sql.PreparedStatement check = conn.prepareStatement(checkSql)) {

            check.setInt(1, userId);
            try (java.sql.ResultSet rs = check.executeQuery()) {
                if (rs.next() && rs.getInt(1) == 0) {
                    try (java.sql.PreparedStatement insert = conn.prepareStatement(insertSql)) {
                        insert.setInt(1, userId);
                        insert.setString(2, "AUTO-" + userId);
                        insert.setString(3, "B.Tech CSE");
                        insert.setInt(4, 1);
                        insert.setString(5, "Student " + userId);
                        insert.executeUpdate();
                        logger.info("Auto-created student entry for user_id = " + userId);
                    }
                }
            }

        } catch (SQLException ex) {
            logger.log(Level.SEVERE, "ensureStudentExists failed for userId=" + userId, ex);
        }
    }

    public static boolean triggerErpBackup(String filePath) {
        String dbUser = ERP_CONFIG.getOrDefault("DB_USER", "root");
        String dbPass = ERP_CONFIG.getOrDefault("DB_PASS", "");
        String dbName = ERP_CONFIG.getOrDefault("DB_NAME", "erp_db");

        java.util.List<String> commandList = new java.util.ArrayList<>();
        commandList.add("mysqldump");
        commandList.add("-u" + dbUser);
        if (!dbPass.isEmpty()) {
            commandList.add("-p" + dbPass);
        }
        commandList.add(dbName);
        commandList.add("-r");
        commandList.add(filePath);

        logger.info("Executing ERP Backup command: " + commandList);

        try {
            ProcessBuilder pb = new ProcessBuilder(commandList);
            pb.redirectErrorStream(true);
            Process process = pb.start();

            // Log output/errors
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                logger.warning("Backup process output: " + line);
            }

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                logger.info("ERP Database backup successful to: " + filePath);
                return true;
            } else {
                logger.log(Level.SEVERE, "ERP Backup failed. Exit code: " + exitCode);
                return false;
            }
        } catch (java.io.IOException | InterruptedException e) {
            logger.log(Level.SEVERE, "Error executing backup command. Ensure 'mysqldump' is in your system PATH.", e);
            return false;
        }
    }

    public static boolean performErpRestore(String filePath) {
        String dbUser = ERP_CONFIG.getOrDefault("DB_USER", "root");
        String dbPass = ERP_CONFIG.getOrDefault("DB_PASS", "");
        String dbName = ERP_CONFIG.getOrDefault("DB_NAME", "erp_db");
        java.util.List<String> commandList = new java.util.ArrayList<>();
        commandList.add("mysql");
        commandList.add("-u" + dbUser);
        if (!dbPass.isEmpty()) {
            commandList.add("-p" + dbPass);
        }
        commandList.add(dbName);

        logger.info("Executing ERP Restore command: " + commandList + " < " + filePath);

        try {
            ProcessBuilder pb = new ProcessBuilder(commandList);
            pb.redirectErrorStream(true);
            pb.redirectInput(new java.io.File(filePath));
            Process process = pb.start();
            java.io.BufferedReader reader = new java.io.BufferedReader(new java.io.InputStreamReader(process.getInputStream()));
            String line;
            while ((line = reader.readLine()) != null) {
                logger.warning("Restore process output: " + line);
            }

            int exitCode = process.waitFor();
            if (exitCode == 0) {
                logger.info("ERP Database restore successful from: " + filePath);
                return true;
            } else {
                logger.log(Level.SEVERE, "ERP Restore failed. Exit code: " + exitCode);
                return false;
            }
        } catch (java.io.IOException | InterruptedException e) {
            logger.log(Level.SEVERE, "Error executing restore command. Ensure 'mysql' is in your system PATH.", e);
            return false;
        }
    }
}
