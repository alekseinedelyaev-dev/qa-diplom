
package ru.netology.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

public class PaymentPage {

    private static final String BUY =
            "\u041A\u0443\u043F\u0438\u0442\u044C";

    private static final String BUY_ON_CREDIT =
            "\u041A\u0443\u043F\u0438\u0442\u044C \u0432 " +
            "\u043A\u0440\u0435\u0434\u0438\u0442";

    private static final String CONTINUE =
            "\u041F\u0440\u043E\u0434\u043E\u043B\u0436\u0438\u0442\u044C";

    private static final String OWNER =
            "\u0412\u043B\u0430\u0434\u0435\u043B\u0435\u0446";

    private static final String INVALID_FORMAT =
            "\u041D\u0435\u0432\u0435\u0440\u043D\u044B\u0439 " +
            "\u0444\u043E\u0440\u043C\u0430\u0442";

    private static final String REQUIRED =
            "\u041F\u043E\u043B\u0435 " +
            "\u043E\u0431\u044F\u0437\u0430\u0442\u0435\u043B\u044C\u043D\u043E " +
            "\u0434\u043B\u044F " +
            "\u0437\u0430\u043F\u043E\u043B\u043D\u0435\u043D\u0438\u044F";

    // Поля формы
    private final SelenideElement cardNumber =
            $("[placeholder='0000 0000 0000 0000']");

    private final SelenideElement month =
            $("[placeholder='08']");

    private final SelenideElement year =
            $("[placeholder='22']");

    private final SelenideElement owner =
            $$(".form-field")
                    .findBy(Condition.text(OWNER))
                    .$(".input__control");

    private final SelenideElement cvc =
            $("[placeholder='999']");

    // Открытие формы обычной оплаты
    public PaymentPage openForm() {
        open("http://localhost:8080");

        $$("button")
                .findBy(Condition.exactText(BUY))
                .click();

        cardNumber.shouldBe(Condition.visible);
        return this;
    }

    // Открытие формы покупки в кредит
    public PaymentPage openCreditForm() {
        open("http://localhost:8080");

        $$("button")
                .findBy(Condition.exactText(BUY_ON_CREDIT))
                .click();

        cardNumber.shouldBe(Condition.visible);
        return this;
    }

    // Заполнение номера карты
    public PaymentPage fillCardNumber(String value) {
        cardNumber.setValue(value);
        return this;
    }

    // Заполнение месяца
    public PaymentPage fillMonth(String value) {
        month.setValue(value);
        return this;
    }

    // Заполнение года
    public PaymentPage fillYear(String value) {
        year.setValue(value);
        return this;
    }

    // Заполнение владельца карты
    public PaymentPage fillOwner(String value) {
        owner.setValue(value);
        return this;
    }

    // Заполнение CVC/CVV
    public PaymentPage fillCvc(String value) {
        cvc.setValue(value);
        return this;
    }

    // Отправка формы
    public PaymentPage submit() {
        $$("button")
                .findBy(Condition.exactText(CONTINUE))
                .click();

        return this;
    }

    // Блок номера карты
    public SelenideElement getCardNumberField() {
        return cardNumber.closest(".form-field");
    }

    // Блок месяца
    public SelenideElement getMonthField() {
        return month.closest(".form-field");
    }

    // Блок года
    public SelenideElement getYearField() {
        return year.closest(".form-field");
    }

    // Блок владельца
    public SelenideElement getOwnerField() {
        return owner.closest(".form-field");
    }

    // Блок CVC/CVV
    public SelenideElement getCvcField() {
        return cvc.closest(".form-field");
    }

    // Проверка сообщения "Неверный формат"
    public void checkInvalidFormat(SelenideElement field) {
        field.shouldHave(
                Condition.text(INVALID_FORMAT),
                Duration.ofSeconds(10)
        );
    }

    // Проверка сообщения "Поле обязательно для заполнения"
    public void checkRequired(SelenideElement field) {
        field.shouldHave(
                Condition.text(REQUIRED),
                Duration.ofSeconds(10)
        );
    }

    // Проверка появления сообщения об ошибке
    public void checkFieldError(SelenideElement field) {
        field.$(".input__sub")
                .shouldBe(
                        Condition.visible,
                        Duration.ofSeconds(10)
                );
    }
}
