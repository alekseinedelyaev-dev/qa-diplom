
package ru.netology.data;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class DatabaseHelper {

    // Выбор базы данных: mysql или postgres
    private static final String DB = System.getProperty("db", "mysql");

    private static final String URL = getDatabaseUrl();
    private static final String USER = "app";
    private static final String PASSWORD = "pass";

    private static String getDatabaseUrl() {
        switch (DB.toLowerCase()) {
            case "mysql":
                return "jdbc:mysql://localhost:3306/app";

            case "postgres":
            case "postgresql":
                return "jdbc:postgresql://localhost:5432/app";

            default:
                throw new IllegalArgumentException(
                        "Неизвестная база данных: " + DB
                );
        }
    }

    // Подключение к выбранной базе данных
    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }

    // Получение ID последней записи
    private static String getLatestId(String tableName)
            throws SQLException {

        String sql = "SELECT id FROM " + tableName
                + " ORDER BY created DESC, id DESC LIMIT 1";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            if (resultSet.next()) {
                return resultSet.getString("id");
            }

            return null;
        }
    }

    // Получение статуса операции по ID
    private static String getStatusById(String tableName, String id)
            throws SQLException {

        if (id == null) {
            return null;
        }

        String sql = "SELECT status FROM " + tableName
                + " WHERE id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return resultSet.getString("status");
                }
            }
        }

        return null;
    }

    // ========================================
    // ОПЛАТА КАРТОЙ
    // ========================================

    // ID последней оплаты
    public static String getLatestPaymentId()
            throws SQLException {

        return getLatestId("payment_entity");
    }

    // Статус оплаты по ID
    public static String getPaymentStatusById(String paymentId)
            throws SQLException {

        return getStatusById("payment_entity", paymentId);
    }

    // Статус последней оплаты
    public static String getLatestPaymentStatus()
            throws SQLException {

        String paymentId = getLatestPaymentId();

        if (paymentId == null) {
            return null;
        }

        return getPaymentStatusById(paymentId);
    }

    // ========================================
    // ПОКУПКА В КРЕДИТ
    // ========================================

    // ID последней кредитной заявки
    public static String getLatestCreditId()
            throws SQLException {

        return getLatestId("credit_request_entity");
    }

    // Статус кредитной заявки по ID
    public static String getCreditStatusById(String creditId)
            throws SQLException {

        return getStatusById("credit_request_entity", creditId);
    }

    // Статус последней кредитной заявки
    public static String getLatestCreditStatus()
            throws SQLException {

        String creditId = getLatestCreditId();

        if (creditId == null) {
            return null;
        }

        return getCreditStatusById(creditId);
    }

    // ========================================
    // ОЖИДАНИЕ НОВЫХ ЗАПИСЕЙ
    // ========================================

    // Ожидаем появления новой оплаты
    public static String waitForNewPaymentId(String previousId)
            throws SQLException, InterruptedException {

        for (int attempt = 0; attempt < 20; attempt++) {

            String currentId = getLatestPaymentId();

            if (currentId != null
                    && !currentId.equals(previousId)) {

                return currentId;
            }

            Thread.sleep(500);
        }

        return null;
    }

    // Ожидаем появления новой кредитной заявки
    public static String waitForNewCreditId(String previousId)
            throws SQLException, InterruptedException {

        for (int attempt = 0; attempt < 20; attempt++) {

            String currentId = getLatestCreditId();

            if (currentId != null
                    && !currentId.equals(previousId)) {

                return currentId;
            }

            Thread.sleep(500);
        }

        return null;
    }

    // ========================================
    // ПРОВЕРКА ЗАКАЗОВ
    // ========================================

    // Проверяем наличие заказа по ID оплаты
    public static boolean hasOrderForPayment(String paymentId)
            throws SQLException {

        if (paymentId == null) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM order_entity "
                + "WHERE payment_id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, paymentId);

            try (ResultSet resultSet = statement.executeQuery()) {

                resultSet.next();

                return resultSet.getInt(1) > 0;
            }
        }
    }

    // Проверяем наличие заказа по ID кредитной заявки
    public static boolean hasOrderForCredit(String creditId)
            throws SQLException {

        if (creditId == null) {
            return false;
        }

        String sql = "SELECT COUNT(*) FROM order_entity "
                + "WHERE credit_id = ?";

        try (Connection connection = getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, creditId);

            try (ResultSet resultSet = statement.executeQuery()) {

                resultSet.next();

                return resultSet.getInt(1) > 0;
            }
        }
    }
}
