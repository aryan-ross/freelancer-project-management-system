package util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Database connection helper.
 *
 * Credentials are read from environment variables so no password is ever
 * committed to source control:
 *   DB_URL      (default jdbc:mysql://localhost:3306/freelancer_pms)
 *   DB_USER     (default root)
 *   DB_PASSWORD (default empty — set this in your environment)
 *
 * Example (Windows PowerShell):
 *   $env:DB_PASSWORD = "your-mysql-password"
 * Example (macOS/Linux):
 *   export DB_PASSWORD="your-mysql-password"
 */
public class DBConnection {

    private static String envOrDefault(String name, String fallback) {
        String value = System.getenv(name);
        return (value == null || value.isBlank()) ? fallback : value;
    }

    private static final String URL = envOrDefault(
            "DB_URL", "jdbc:mysql://localhost:3306/freelancer_pms");
    private static final String USERNAME = envOrDefault("DB_USER", "root");
    private static final String PASSWORD = envOrDefault("DB_PASSWORD", "");

    /**
     * @return a live connection, or null if the database is unreachable
     *         (callers already handle null/empty results gracefully).
     */
    public static Connection getConnection() {
        try {
            return DriverManager.getConnection(URL, USERNAME, PASSWORD);
        } catch (SQLException e) {
            System.err.println("Database connection failed: " + e.getMessage());
            System.err.println("Check MySQL is running, schema.sql has been imported, "
                    + "and DB_URL / DB_USER / DB_PASSWORD are set correctly.");
            return null;
        }
    }

    public static void main(String[] args) {
        Connection c = getConnection();
        System.out.println(c != null ? "Database connected successfully!"
                                     : "Database connection failed.");
    }
}
