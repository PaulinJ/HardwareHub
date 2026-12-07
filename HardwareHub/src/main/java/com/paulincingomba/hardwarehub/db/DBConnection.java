package com.paulincingomba.hardwarehub.db;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    // connection details come from environment variables, with local XAMPP defaults
    private static final String URL = env("HARDWAREHUB_DB_URL",
            "jdbc:mysql://localhost:3306/hardwarehub_db?useSSL=false&serverTimezone=UTC");
    private static final String USER = env("HARDWAREHUB_DB_USER", "root");
    private static final String PASSWORD = env("HARDWAREHUB_DB_PASSWORD", "");

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL Driver not found.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    private static String env(String name, String fallback) {
        String value = System.getenv(name);
        return value == null || value.isBlank() ? fallback : value;
    }
}
