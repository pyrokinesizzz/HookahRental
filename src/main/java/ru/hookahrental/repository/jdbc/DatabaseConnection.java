
package ru.hookahrental.repository.jdbc;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseConnection {

    private static final String URL =
            "jdbc:postgresql://127.0.0.1:5433/hookah_rental";

    private static final String USER = "hookah_user";
    private static final String PASSWORD = "hookah_password";

    private DatabaseConnection() {
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}
