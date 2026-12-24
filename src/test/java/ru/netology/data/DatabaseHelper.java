
package ru.netology.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseHelper {

    private static final String URL =
            "jdbc:mysql://localhost:3306/app";

    private static final String USER = "app";
    private static final String PASSWORD = "pass";

    // Подключение к MySQL
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(
                URL,
                USER,
                PASSWORD
        );
    }

    // Получаем статус последней оплаты
    public static String getLatestPaymentStatus()
            throws SQLException {

        String sql = "SELECT status FROM payment_entity " +
                "ORDER BY created DESC, id DESC LIMIT 1";

        try (Connection connection = getConnection();
             Statement statement = connection.createStatement();
             ResultSet resultSet = statement.executeQuery(sql)) {

            if (resultSet.next()) {
                return resultSet.getString("status");
            }

            return null;
        }
    }
}
