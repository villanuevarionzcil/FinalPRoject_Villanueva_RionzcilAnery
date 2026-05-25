package database;

import java.io.*;
import java.nio.file.Files;
import java.nio.file.Paths;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.Properties;

/**
 * DBConnection - Singleton pattern for JDBC connection management.
 * Provides a shared connection and handles dynamic credentials configuration.
 */
public class DBConnection {

    private static final String CONFIG_FILE = "db.properties";

    private static String host = "localhost";
    private static String port = "3306";
    private static String dbName = "dormitory_db";
    private static String user = "root";
    private static String password = ""; // Empty password default or prompt

    private static Connection connection = null;

    static {
        loadConfig();
    }

    private DBConnection() {}

    /**
     * Loads database configuration from db.properties if it exists.
     */
    public static void loadConfig() {
        File file = new File(CONFIG_FILE);
        if (file.exists()) {
            try (InputStream input = new FileInputStream(file)) {
                Properties prop = new Properties();
                prop.load(input);
                host = prop.getProperty("db.host", "localhost");
                port = prop.getProperty("db.port", "3306");
                dbName = prop.getProperty("db.database", "dormitory_db");
                user = prop.getProperty("db.user", "root");
                password = prop.getProperty("db.password", "989596");
            } catch (IOException ex) {
                System.err.println("Error loading config: " + ex.getMessage());
            }
        }
    }

    /**
     * Saves database configuration to db.properties.
     */
    public static void saveConfig(String newHost, String newPort, String newUser, String newPassword, String newDbName) throws IOException {
        Properties prop = new Properties();
        prop.setProperty("db.host", newHost);
        prop.setProperty("db.port", newPort);
        prop.setProperty("db.user", newUser);
        prop.setProperty("db.password", newPassword);
        prop.setProperty("db.database", newDbName);

        try (OutputStream output = new FileOutputStream(CONFIG_FILE)) {
            prop.store(output, "Dormitory Management System DB Config");
        }

        // Apply to current session
        host = newHost;
        port = newPort;
        user = newUser;
        password = newPassword;
        dbName = newDbName;

        // Force reset current connection
        closeConnection();
    }

    /**
     * Gets the connection string URL based on current configuration.
     */
    private static String getUrl() {
        return "jdbc:mysql://" + host + ":" + port + "/" + dbName + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
    }

    /**
     * Returns the single shared Connection instance.
     */
    public static Connection getConnection() throws SQLException {
        try {
            if (connection == null || connection.isClosed()) {
                Class.forName("com.mysql.cj.jdbc.Driver");
                connection = DriverManager.getConnection(getUrl(), user, password);
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found. Add mysql-connector-j.jar to classpath.", e);
        }
        return connection;
    }

    /**
     * Tests a specific set of database connection parameters.
     */
    public static void testConnection(String tHost, String tPort, String tUser, String tPassword, String tDbName) throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
            String testUrl = "jdbc:mysql://" + tHost + ":" + tPort + "/" + tDbName + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
            try (Connection conn = DriverManager.getConnection(testUrl, tUser, tPassword)) {
                // Connection successful
            }
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver not found.", e);
        }
    }

    /**
     * Runs the schema initialization script dormitory_db.sql.
     */
    public static void initializeDatabase(String tHost, String tPort, String tUser, String tPassword, String tDbName) throws Exception {
        Class.forName("com.mysql.cj.jdbc.Driver");
        
        // 1. Connect to MySQL server without database
        String serverUrl = "jdbc:mysql://" + tHost + ":" + tPort + "/?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        try (Connection serverConn = DriverManager.getConnection(serverUrl, tUser, tPassword);
             Statement stmt = serverConn.createStatement()) {
            
            // 2. Create the database
            stmt.executeUpdate("DROP DATABASE IF EXISTS " + tDbName);
            stmt.executeUpdate("CREATE DATABASE " + tDbName);
        }

        // 3. Connect to the newly created database
        String dbUrl = "jdbc:mysql://" + tHost + ":" + tPort + "/" + tDbName + "?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";
        try (Connection dbConn = DriverManager.getConnection(dbUrl, tUser, tPassword);
             Statement stmt = dbConn.createStatement()) {
            
            // 4. Read and execute sql file
            File sqlFile = new File("sql/dormitory_db.sql");
            if (!sqlFile.exists()) {
                // Try parent folder fallback (if working directory is src/)
                sqlFile = new File("../sql/dormitory_db.sql");
            }
            if (!sqlFile.exists()) {
                // Try inside src/ folder fallback
                sqlFile = new File("src/sql/dormitory_db.sql");
            }
            if (!sqlFile.exists()) {
                throw new FileNotFoundException("SQL file not found. Checked paths:\n" +
                    " - sql/dormitory_db.sql\n" +
                    " - ../sql/dormitory_db.sql\n" +
                    " - src/sql/dormitory_db.sql");
            }

            byte[] encoded = Files.readAllBytes(Paths.get(sqlFile.toURI()));
            String sqlContent = new String(encoded);
            
            // Split by ';' but be careful of commented lines. A basic approach:
            String[] lines = sqlContent.split("\n");
            StringBuilder queryBuilder = new StringBuilder();
            
            for (String line : lines) {
                String trimmed = line.trim();
                if (trimmed.isEmpty() || trimmed.startsWith("--") || trimmed.startsWith("//")) {
                    continue;
                }
                queryBuilder.append(line).append("\n");
                if (trimmed.endsWith(";")) {
                    String query = queryBuilder.toString().trim();
                    // Remove ending semicolon for execute
                    if (query.endsWith(";")) {
                        query = query.substring(0, query.length() - 1);
                    }
                    if (!query.isEmpty() && !query.toUpperCase().startsWith("USE ")) {
                        stmt.execute(query);
                    }
                    queryBuilder.setLength(0);
                }
            }
        }
    }

    /**
     * Closes the current connection if open.
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                connection = null;
            }
        } catch (SQLException e) {
            System.err.println("Error closing connection: " + e.getMessage());
        }
    }

    // Getters for configuration values
    public static String getHost() { return host; }
    public static String getPort() { return port; }
    public static String getDbName() { return dbName; }
    public static String getUser() { return user; }
    public static String getPassword() { return password; }
}
