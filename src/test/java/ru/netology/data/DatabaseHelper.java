package ru.netology.data;

import org.apache.commons.dbutils.QueryRunner;
import org.apache.commons.dbutils.handlers.ScalarHandler;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class DatabaseHelper {
    private static final String URL = System.getProperty("db.url", "jdbc:mysql://localhost:3306/app");
    private static final String USER = "app";
    private static final String PASSWORD = "pass";
    private static final QueryRunner RUNNER = new QueryRunner();

    private DatabaseHelper() {
    }

    private static <T> T query(String sql, Object... params) {
        try (Connection connection = DriverManager.getConnection(URL, USER, PASSWORD)) {
            return RUNNER.query(connection, sql, new ScalarHandler<T>(), params);
        } catch (SQLException e) {
            throw new IllegalStateException("Ошибка обращения к базе данных: " + sql, e);
        }
    }

    private static String latestId(String table) {
        return query("SELECT id FROM " + table + " ORDER BY created DESC, id DESC LIMIT 1");
    }

    private static String status(String table, String id) {
        return id == null ? null : query("SELECT status FROM " + table + " WHERE id = ?", id);
    }

    public static String getLatestPaymentId() {
        return latestId("payment_entity");
    }

    public static String getLatestCreditId() {
        return latestId("credit_request_entity");
    }

    public static String getPaymentStatusById(String id) {
        return status("payment_entity", id);
    }

    public static String getCreditStatusById(String id) {
        return status("credit_request_entity", id);
    }

    public static String getLatestPaymentStatus() {
        return getPaymentStatusById(getLatestPaymentId());
    }

    public static String getLatestCreditStatus() {
        return getCreditStatusById(getLatestCreditId());
    }

    private static String waitForNewId(String table, String previousId) {
        for (int attempt = 0; attempt < 20; attempt++) {
            String id = latestId(table);
            if (id != null && !id.equals(previousId)) return id;
            try {
                Thread.sleep(500);
            } catch (InterruptedException e) {
                Thread.currentThread().interrupt();
                throw new IllegalStateException("Ожидание записи прервано", e);
            }
        }
        return null;
    }

    public static String waitForNewPaymentId(String previousId) {
        return waitForNewId("payment_entity", previousId);
    }

    public static String waitForNewCreditId(String previousId) {
        return waitForNewId("credit_request_entity", previousId);
    }

    public static boolean hasOrderForPayment(String id) {
        if (id == null) return false;
        Number count = query("SELECT COUNT(*) FROM order_entity WHERE payment_id = ?", id);
        return count != null && count.longValue() > 0;
    }

    public static boolean hasOrderForCredit(String id) {
        if (id == null) return false;
        Number count = query("SELECT COUNT(*) FROM order_entity WHERE credit_id = ?", id);
        return count != null && count.longValue() > 0;
    }
}
