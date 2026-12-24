
package ru.netology.test;

import org.junit.jupiter.api.Test;
import ru.netology.data.DatabaseHelper;

import java.sql.Connection;
import java.sql.SQLException;

import static org.junit.jupiter.api.Assertions.assertTrue;

public class DatabaseConnectionTest {

    @Test
    void shouldConnectToMySQL() throws SQLException {

        // Открываем соединение с базой данных
        try (Connection connection = DatabaseHelper.getConnection()) {

            // Проверяем, что соединение установлено
            assertTrue(connection.isValid(5));
        }
    }
}
