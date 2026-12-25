
package ru.netology.test;

import com.codeborne.selenide.Condition;
import org.junit.jupiter.api.Test;
import ru.netology.data.DatabaseHelper;
import ru.netology.page.PaymentPage;

import java.sql.SQLException;
import java.time.Duration;
import java.time.YearMonth;

import static com.codeborne.selenide.Selenide.$$;
import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

public class PaymentTest {

    private static final String APPROVED_CARD =
            "4444444444444441";

    private static final String DECLINED_CARD =
            "4444444444444442";

    private PaymentPage openPaymentForm() {
        return new PaymentPage().openForm();
    }

    private String validMonth() {
        return String.format(
                "%02d",
                YearMonth.now().getMonthValue()
        );
    }

    private String validYear() {
        return String.format(
                "%02d",
                (YearMonth.now().getYear() + 1) % 100
        );
    }

    private PaymentPage fillPaymentForm(
            PaymentPage page,
            String cardNumber,
            String month,
            String year,
            String owner,
            String cvc
    ) {
        return page
                .fillCardNumber(cardNumber)
                .fillMonth(month)
                .fillYear(year)
                .fillOwner(owner)
                .fillCvc(cvc);
    }

    private PaymentPage fillValidForm(PaymentPage page) {
        return fillPaymentForm(
                page,
                APPROVED_CARD,
                validMonth(),
                validYear(),
                "IVAN IVANOV",
                "123"
        );
    }

    // PAY-001: Успешная оплата одобренной картой
    @Test
    void shouldSuccessfullyPayForTour() throws SQLException {
        PaymentPage page = openPaymentForm();
        fillValidForm(page).submit();

        $$(".notification__content")
                .findBy(Condition.text(
                        "\u041E\u043F\u0435\u0440\u0430\u0446\u0438\u044F " +
                        "\u043E\u0434\u043E\u0431\u0440\u0435\u043D\u0430 " +
                        "\u0431\u0430\u043D\u043A\u043E\u043C"
                ))
                .shouldBe(
                        Condition.visible,
                        Duration.ofSeconds(15)
                );

        assertEquals(
                "APPROVED",
                DatabaseHelper.getLatestPaymentStatus()
        );
    }

    // PAY-002: Оплата отклонённой картой
    @Test
    void shouldDeclinePaymentWithDeclinedCard()
            throws SQLException {

        PaymentPage page = openPaymentForm();

        fillPaymentForm(
                page,
                DECLINED_CARD,
                validMonth(),
                validYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        boolean errorVisible = $$(".notification_status_error")
                .findBy(Condition.visible)
                .exists();

        String paymentStatus =
                DatabaseHelper.getLatestPaymentStatus();

        assertAll(
                "Declined payment checks",
                () -> assertTrue(
                        errorVisible,
                        "The site must show an error for declined payment"
                ),
                () -> assertEquals(
                        "DECLINED",
                        paymentStatus
                )
        );
    }

    // PAY-003: Отправка полностью пустой формы
    @Test
    void shouldNotPayWithEmptyForm() {
        PaymentPage page = openPaymentForm();
        page.submit();

        page.checkInvalidFormat(page.getCardNumberField());
        page.checkInvalidFormat(page.getMonthField());
        page.checkInvalidFormat(page.getYearField());
        page.checkRequired(page.getOwnerField());
        page.checkInvalidFormat(page.getCvcField());
    }

    // PAY-004: Пустой номер карты
    @Test
    void shouldNotPayWithEmptyCardNumber() {
        PaymentPage page = openPaymentForm();

        fillPaymentForm(
                page,
                "",
                validMonth(),
                validYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkInvalidFormat(page.getCardNumberField());
    }

    // PAY-005: Пустой месяц
    @Test
    void shouldNotPayWithEmptyMonth() {
        PaymentPage page = openPaymentForm();

        fillPaymentForm(
                page,
                APPROVED_CARD,
                "",
                validYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkInvalidFormat(page.getMonthField());
    }

    // PAY-006: Пустой год
    @Test
    void shouldNotPayWithEmptyYear() {
        PaymentPage page = openPaymentForm();

        fillPaymentForm(
                page,
                APPROVED_CARD,
                validMonth(),
                "",
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkInvalidFormat(page.getYearField());
    }

    // PAY-007: Пустое имя владельца
    @Test
    void shouldNotPayWithEmptyOwner() {
        PaymentPage page = openPaymentForm();

        fillPaymentForm(
                page,
                APPROVED_CARD,
                validMonth(),
                validYear(),
                "",
                "123"
        ).submit();

        page.checkRequired(page.getOwnerField());
    }

    // PAY-008: Пустой CVC/CVV
    @Test
    void shouldNotPayWithEmptyCvc() {
        PaymentPage page = openPaymentForm();

        fillPaymentForm(
                page,
                APPROVED_CARD,
                validMonth(),
                validYear(),
                "IVAN IVANOV",
                ""
        ).submit();

        page.checkInvalidFormat(page.getCvcField());
    }

    // PAY-009: Номер карты из 15 цифр
    @Test
    void shouldNotPayWithShortCardNumber() {
        PaymentPage page = openPaymentForm();

        fillPaymentForm(
                page,
                "444444444444444",
                validMonth(),
                validYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkInvalidFormat(page.getCardNumberField());
    }

    // PAY-010: Месяц из одной цифры
    @Test
    void shouldNotPayWithOneDigitMonth() {
        PaymentPage page = openPaymentForm();

        fillPaymentForm(
                page,
                APPROVED_CARD,
                "1",
                validYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkInvalidFormat(page.getMonthField());
    }

    // PAY-011: Месяц 00
    @Test
    void shouldNotPayWithZeroMonth() {
        PaymentPage page = openPaymentForm();

        fillPaymentForm(
                page,
                APPROVED_CARD,
                "00",
                validYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkFieldError(page.getMonthField());
    }

    // PAY-012: Месяц 13
    @Test
    void shouldNotPayWithMonthThirteen() {
        PaymentPage page = openPaymentForm();

        fillPaymentForm(
                page,
                APPROVED_CARD,
                "13",
                validYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkFieldError(page.getMonthField());
    }

    // PAY-013: Истёкший год действия карты
    @Test
    void shouldNotPayWithExpiredYear() {
        PaymentPage page = openPaymentForm();

        String expiredYear = String.format(
                "%02d",
                (YearMonth.now().getYear() - 1) % 100
        );

        fillPaymentForm(
                page,
                APPROVED_CARD,
                "12",
                expiredYear,
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkFieldError(page.getYearField());
    }

    // PAY-014: Истёкший месяц текущего года
    @Test
    void shouldNotPayWithExpiredMonth() {
        YearMonth now = YearMonth.now();

        if (now.getMonthValue() == 1) {
            return;
        }

        PaymentPage page = openPaymentForm();

        String expiredMonth = String.format(
                "%02d",
                now.getMonthValue() - 1
        );

        String currentYear = String.format(
                "%02d",
                now.getYear() % 100
        );

        fillPaymentForm(
                page,
                APPROVED_CARD,
                expiredMonth,
                currentYear,
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkFieldError(page.getMonthField());
    }

    // PAY-016: Цифры в поле владельца
    @Test
    void shouldNotPayWithNumericOwner() {
        PaymentPage page = openPaymentForm();

        fillPaymentForm(
                page,
                APPROVED_CARD,
                validMonth(),
                validYear(),
                "123456",
                "123"
        ).submit();

        page.checkFieldError(page.getOwnerField());
    }

    // PAY-017: CVC/CVV из двух цифр
    @Test
    void shouldNotPayWithShortCvc() {
        PaymentPage page = openPaymentForm();

        fillPaymentForm(
                page,
                APPROVED_CARD,
                validMonth(),
                validYear(),
                "IVAN IVANOV",
                "12"
        ).submit();

        page.checkInvalidFormat(page.getCvcField());
    }
}
