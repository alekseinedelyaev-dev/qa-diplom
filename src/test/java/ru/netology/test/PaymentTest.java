
package ru.netology.test;

import com.codeborne.selenide.Condition;
import org.junit.jupiter.api.Test;
import ru.netology.data.DatabaseHelper;

import java.sql.SQLException;
import java.time.Duration;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;
import static org.junit.jupiter.api.Assertions.assertEquals;

public class PaymentTest {

    // Проверяем открытие формы оплаты
    @Test
    void shouldOpenPaymentForm() {
        open("http://localhost:8080");

        // Нажимаем кнопку "Купить"
        $$("button")
                .findBy(Condition.exactText(
                        "\u041A\u0443\u043F\u0438\u0442\u044C"))
                .click();

        // Проверяем наличие поля номера карты
        $("[placeholder='0000 0000 0000 0000']")
                .shouldBe(Condition.visible);
    }

    // Проверяем успешную оплату тура
    @Test
    void shouldSuccessfullyPayForTour() throws SQLException {
        open("http://localhost:8080");

        // Открываем форму оплаты
        $$("button")
                .findBy(Condition.exactText(
                        "\u041A\u0443\u043F\u0438\u0442\u044C"))
                .click();

        // Вводим номер одобренной карты
        $("[placeholder='0000 0000 0000 0000']")
                .setValue("4444444444444441");

        // Вводим месяц действия карты
        $("[placeholder='08']")
                .setValue("12");

        // Вводим год действия карты
        $("[placeholder='22']")
                .setValue("27");

        // Вводим имя и фамилию владельца карты
        $$(".form-field")
                .findBy(Condition.text(
                        "\u0412\u043B\u0430\u0434\u0435\u043B\u0435\u0446"))
                .$(".input__control")
                .setValue("IVAN IVANOV");

        // Вводим CVC/CVV
        $("[placeholder='999']")
                .setValue("123");

        // Нажимаем кнопку "Продолжить"
        $$("button")
                .findBy(Condition.exactText(
                        "\u041F\u0440\u043E\u0434\u043E\u043B\u0436\u0438\u0442\u044C"))
                .click();

        // Ожидаем сообщение об одобрении банка до 15 секунд
        $$ (".notification__content")
                .findBy(Condition.text(
                        "\u041E\u043F\u0435\u0440\u0430\u0446\u0438\u044F " +
                                "\u043E\u0434\u043E\u0431\u0440\u0435\u043D\u0430 " +
                                "\u0431\u0430\u043D\u043A\u043E\u043C"))
                .shouldBe(
                        Condition.visible,
                        Duration.ofSeconds(15)
                );

        // Получаем статус последней оплаты из MySQL
        String paymentStatus =
                DatabaseHelper.getLatestPaymentStatus();

        // Проверяем, что статус оплаты APPROVED
        assertEquals(
                "APPROVED",
                paymentStatus,
                "Статус последней оплаты в базе данных должен быть APPROVED"
        );
    }
}
