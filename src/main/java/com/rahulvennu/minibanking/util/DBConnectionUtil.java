package com.rahulvennu.minibanking.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Component 1 of 5: Connection management.
 * Single responsibility — open a JDBC connection to MySQL. Nothing else.
 * Keeping this isolated means the DAO/service layers never construct a
 * Connection themselves, so the driver/URL/credentials can change in one
 * place without touching business logic.
 */
public final class DBConnectionUtil {

    // Update these to match your local MySQL setup, or export them as
    // environment variables (DB_URL, DB_USER, DB_PASSWORD) and read those
    // instead if you don't want credentials hardcoded.
    private static final String URL =
            System.getenv().getOrDefault("DB_URL", "jdbc:mysql://localhost:3306/mini_banking?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC");
    private static final String USER =
            System.getenv().getOrDefault("DB_USER", "root");
    private static final String PASSWORD =
            System.getenv().getOrDefault("DB_PASSWORD", "2210");

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("MySQL JDBC driver not found on classpath", e);
        }
    }

    private DBConnectionUtil() {
        // utility class — no instances
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
