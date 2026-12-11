package com.petcare.database;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    private static final String URL =
    		"jdbc:mysql://127.0.0.1:3306/petcare_db?useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=UTC";

    private static final String USER = "root";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            System.err.println("MySQL Driver not found: " + e.getMessage());
        }
    }

    public static Connection getConnection() throws SQLException {
        String envPass = System.getenv("PETCARE_DB_PASSWORD");
        String propPass = System.getProperty("petcare.db.password");

        // Try environment variable or system property first
        if (envPass != null) {
            return DriverManager.getConnection(URL, USER, envPass);
        }
        if (propPass != null) {
            return DriverManager.getConnection(URL, USER, propPass);
        }

        // Common default passwords if env variable is not set
        String[] fallbackPasswords = new String[]{"root", "", "admin", "password", "root123"};
        SQLException lastException = null;

        for (String pass : fallbackPasswords) {
            try {
                return DriverManager.getConnection(URL, USER, pass);
            } catch (SQLException e) {
                lastException = e;
            }
        }

        throw (lastException != null) ? lastException :
                new SQLException("Unable to connect to MySQL database at localhost:3306/petcare_db.");
    }

    public static boolean isAvailable() {
        try (Connection con = getConnection()) {
            return con != null && !con.isClosed();
        } catch (Exception e) {
            return false;
        }
    }
}
