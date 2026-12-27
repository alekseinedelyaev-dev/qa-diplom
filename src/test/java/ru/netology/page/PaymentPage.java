
package ru.netology.page;

import com.codeborne.selenide.Condition;
import com.codeborne.selenide.SelenideElement;
import ru.netology.data.DataHelper.Card;

import java.time.Duration;

import static com.codeborne.selenide.Selenide.$;
import static com.codeborne.selenide.Selenide.$$;
import static com.codeborne.selenide.Selenide.open;

public class PaymentPage {

    public enum Field {
        CARD_NUMBER,
        MONTH,
        YEAR,
        OWNER,
        CVC
    }

    private final SelenideElement cardNumber =
            $("[placeholder='0000 0000 0000 0000']");

    private final SelenideElement month =
            $("[placeholder='08']");

    private final SelenideElement year =
            $("[placeholder='22']");

    private final SelenideElement owner =
            $$(".form-field")
                    .findBy(Condition.text("Владелец"))
                    .$(".input__control");

    private final SelenideElement cvc =
            $("[placeholder='999']");

    public PaymentPage(boolean credit) {
        open("http://localhost:8080");

        $$("button")
                .findBy(Condition.exactText(
                        credit ? "Купить в кредит" : "Купить"
                ))
                .click();

        cardNumber.shouldBe(Condition.visible);
    }

    public PaymentPage fillForm(Card card) {
        cardNumber.setValue(card.number);
        month.setValue(card.month);
        year.setValue(card.year);
        owner.setValue(card.owner);
        cvc.setValue(card.cvc);

        return this;
    }

    public void submit() {
        $$("button")
                .findBy(Condition.exactText("Продолжить"))
                .click();
    }

    private SelenideElement field(Field field) {
        switch (field) {
            case CARD_NUMBER:
                return cardNumber.closest(".form-field");

            case MONTH:
                return month.closest(".form-field");

            case YEAR:
                return year.closest(".form-field");

            case OWNER:
                return owner.closest(".form-field");

            case CVC:
                return cvc.closest(".form-field");

            default:
                throw new IllegalArgumentException(
                        "Неизвестное поле: " + field
                );
        }
    }

    private void checkError(Field field, String expectedMessage) {
        field(field)
                .$(".input__sub")
                .shouldBe(
                        Condition.visible,
                        Duration.ofSeconds(10)
                )
                .shouldHave(
                        Condition.exactText(expectedMessage)
                );
    }

    public void checkInvalidFormat(Field field) {
        checkError(field, "Неверный формат");
    }

    public void checkRequired(Field field) {
        checkError(field, "Поле обязательно для заполнения");
    }

    public void checkInvalidCardExpiration(Field field) {
        checkError(field, "Неверно указан срок действия карты");
    }

    public void checkFieldError(Field field) {
        field(field)
                .$(".input__sub")
                .shouldBe(
                        Condition.visible,
                        Duration.ofSeconds(10)
                )
                .shouldNotBe(Condition.empty);
    }

    public void checkFieldError(Field field, String expectedMessage) {
        checkError(field, expectedMessage);
    }

    public void checkSuccess() {
        SelenideElement notification =
                $(".notification_status_ok");

        notification.shouldBe(
                Condition.visible,
                Duration.ofSeconds(15)
        );

        notification.$(".notification__title")
                .shouldHave(
                        Condition.exactText("Успешно")
                );

        notification.$(".notification__content")
                .shouldHave(
                        Condition.exactText("Операция одобрена Банком.")
                );
    }

    public void checkDeclined() {
        SelenideElement notification =
                $(".notification_status_error");

        notification.shouldBe(
                Condition.visible,
                Duration.ofSeconds(15)
        );

        notification.$(".notification__title")
                .shouldHave(
                        Condition.exactText("Ошибка")
                );

        notification.$(".notification__content")
                .shouldHave(
                        Condition.text("Банк отказал в проведении операции")
                );
    }
}
