
package ru.netology.test;

import com.codeborne.selenide.Condition;
import org.junit.jupiter.api.Test;
import ru.netology.data.DatabaseHelper;
import ru.netology.page.PaymentPage;

import java.sql.SQLException;
import java.time.Duration;
import java.time.YearMonth;

import static com.codeborne.selenide.Selenide.$$;
import static org.junit.jupiter.api.Assertions.*;

public class CreditTest {

    private static final String APPROVED_CARD =
            "4444444444444441";

    private static final String DECLINED_CARD =
            "4444444444444442";

    private static final String APPROVED_MESSAGE =
            "\u041E\u043F\u0435\u0440\u0430\u0446\u0438\u044F " +
                    "\u043E\u0434\u043E\u0431\u0440\u0435\u043D\u0430 " +
                    "\u0431\u0430\u043D\u043A\u043E\u043C";

    private static final String ERROR_MESSAGE =
            "\u041E\u0448\u0438\u0431\u043A\u0430";

    private PaymentPage openCreditForm() {
        return new PaymentPage().openCreditForm();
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

    private PaymentPage fillForm(
            PaymentPage page,
            String card,
            String month,
            String year,
            String owner,
            String cvc
    ) {
        return page
                .fillCardNumber(card)
                .fillMonth(month)
                .fillYear(year)
                .fillOwner(owner)
                .fillCvc(cvc);
    }

    private PaymentPage fillValidForm(PaymentPage page) {
        return fillForm(
                page,
                APPROVED_CARD,
                validMonth(),
                validYear(),
                "IVAN IVANOV",
                "123"
        );
    }

    // CRD-001
    // Одобренная кредитная заявка:
    // проверяем уведомление, статус в БД и заказ.
    @Test
    void shouldApproveCreditWithApprovedCard()
            throws SQLException, InterruptedException {

        PaymentPage page = openCreditForm();

        String previousId =
                DatabaseHelper.getLatestCreditId();

        fillValidForm(page).submit();

        $$(".notification__content")
                .findBy(Condition.text(APPROVED_MESSAGE))
                .shouldBe(
                        Condition.visible,
                        Duration.ofSeconds(15)
                );

        String creditId =
                DatabaseHelper.waitForNewCreditId(previousId);

        assertNotNull(
                creditId,
                "После отправки формы в БД должна "
                        + "появиться новая кредитная заявка"
        );

        String status =
                DatabaseHelper.getCreditStatusById(creditId);

        assertEquals(
                "APPROVED",
                status,
                "Одобренная кредитная заявка "
                        + "должна иметь статус APPROVED"
        );

        assertTrue(
                DatabaseHelper.hasOrderForCredit(creditId),
                "Для одобренной кредитной заявки "
                        + "должен существовать заказ"
        );
    }

    // CRD-002
    // Отклонённая кредитная заявка:
    // проверяем статус в БД и уведомление об отказе.
    @Test
    void shouldDeclineCreditWithDeclinedCard()
            throws SQLException, InterruptedException {

        PaymentPage page = openCreditForm();

        String previousId =
                DatabaseHelper.getLatestCreditId();

        fillForm(
                page,
                DECLINED_CARD,
                validMonth(),
                validYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        // Сначала проверяем запись в базе.
        // Так мы узнаем фактический статус заявки,
        // даже если интерфейс показывает ошибочный успех.
        String creditId =
                DatabaseHelper.waitForNewCreditId(previousId);

        assertNotNull(
                creditId,
                "После отправки формы в БД должна "
                        + "появиться кредитная заявка"
        );

        String status =
                DatabaseHelper.getCreditStatusById(creditId);

        assertEquals(
                "DECLINED",
                status,
                "Заявка по отклонённой карте "
                        + "должна иметь статус DECLINED"
        );

        // Затем проверяем сообщение пользователю.
        $$(".notification_status_error")
                .findBy(Condition.visible)
                .shouldBe(Condition.visible, Duration.ofSeconds(15));
    }

    // CRD-003: Полностью пустая форма
    @Test
    void shouldNotSubmitEmptyCreditForm() {
        PaymentPage page = openCreditForm();

        page.submit();

        page.checkInvalidFormat(page.getCardNumberField());
        page.checkInvalidFormat(page.getMonthField());
        page.checkInvalidFormat(page.getYearField());
        page.checkRequired(page.getOwnerField());
        page.checkInvalidFormat(page.getCvcField());
    }

    // CRD-004: Пустой номер карты
    @Test
    void shouldNotSubmitCreditWithEmptyCardNumber() {
        PaymentPage page = openCreditForm();

        fillForm(
                page, "", validMonth(), validYear(),
                "IVAN IVANOV", "123"
        ).submit();

        page.checkInvalidFormat(page.getCardNumberField());
    }

    // CRD-005: Пустой месяц
    @Test
    void shouldNotSubmitCreditWithEmptyMonth() {
        PaymentPage page = openCreditForm();

        fillForm(
                page, APPROVED_CARD, "", validYear(),
                "IVAN IVANOV", "123"
        ).submit();

        page.checkInvalidFormat(page.getMonthField());
    }

    // CRD-006: Пустой год
    @Test
    void shouldNotSubmitCreditWithEmptyYear() {
        PaymentPage page = openCreditForm();

        fillForm(
                page, APPROVED_CARD, validMonth(), "",
                "IVAN IVANOV", "123"
        ).submit();

        page.checkInvalidFormat(page.getYearField());
    }

    // CRD-007: Пустой владелец
    @Test
    void shouldNotSubmitCreditWithEmptyOwner() {
        PaymentPage page = openCreditForm();

        fillForm(
                page, APPROVED_CARD, validMonth(),
                validYear(), "", "123"
        ).submit();

        page.checkRequired(page.getOwnerField());
    }

    // CRD-008: Пустой CVC
    @Test
    void shouldNotSubmitCreditWithEmptyCvc() {
        PaymentPage page = openCreditForm();

        fillForm(
                page, APPROVED_CARD, validMonth(),
                validYear(), "IVAN IVANOV", ""
        ).submit();

        page.checkInvalidFormat(page.getCvcField());
    }

    // CRD-009: Номер карты из 15 цифр
    @Test
    void shouldNotSubmitCreditWithShortCardNumber() {
        PaymentPage page = openCreditForm();

        fillForm(
                page, "444444444444444", validMonth(),
                validYear(), "IVAN IVANOV", "123"
        ).submit();

        page.checkInvalidFormat(page.getCardNumberField());
    }

    // CRD-010: Месяц из одной цифры
    @Test
    void shouldNotSubmitCreditWithOneDigitMonth() {
        PaymentPage page = openCreditForm();

        fillForm(
                page, APPROVED_CARD, "1",
                validYear(), "IVAN IVANOV", "123"
        ).submit();

        page.checkInvalidFormat(page.getMonthField());
    }

    // CRD-011: Месяц 00
    @Test
    void shouldNotSubmitCreditWithZeroMonth() {
        PaymentPage page = openCreditForm();

        fillForm(
                page, APPROVED_CARD, "00",
                validYear(), "IVAN IVANOV", "123"
        ).submit();

        page.checkFieldError(page.getMonthField());
    }

    // CRD-012: Месяц 13
    @Test
    void shouldNotSubmitCreditWithMonthThirteen() {
        PaymentPage page = openCreditForm();

        fillForm(
                page, APPROVED_CARD, "13",
                validYear(), "IVAN IVANOV", "123"
        ).submit();

        page.checkFieldError(page.getMonthField());
    }

    // CRD-013: Истёкший год
    @Test
    void shouldNotSubmitCreditWithExpiredYear() {
        PaymentPage page = openCreditForm();

        String expiredYear = String.format(
                "%02d",
                (YearMonth.now().getYear() - 1) % 100
        );

        fillForm(
                page, APPROVED_CARD, "12",
                expiredYear, "IVAN IVANOV", "123"
        ).submit();

        page.checkFieldError(page.getYearField());
    }

    // CRD-014: Истёкший месяц текущего года
    @Test
    void shouldNotSubmitCreditWithExpiredMonth() {
        YearMonth now = YearMonth.now();

        if (now.getMonthValue() == 1) {
            return;
        }

        PaymentPage page = openCreditForm();

        String expiredMonth = String.format(
                "%02d",
                now.getMonthValue() - 1
        );

        String currentYear = String.format(
                "%02d",
                now.getYear() % 100
        );

        fillForm(
                page, APPROVED_CARD, expiredMonth,
                currentYear, "IVAN IVANOV", "123"
        ).submit();

        page.checkFieldError(page.getMonthField());
    }

    // CRD-016: Цифры в поле владельца
    @Test
    void shouldNotSubmitCreditWithNumericOwner() {
        PaymentPage page = openCreditForm();

        fillForm(
                page, APPROVED_CARD, validMonth(),
                validYear(), "123456", "123"
        ).submit();

        page.checkFieldError(page.getOwnerField());
    }

    // CRD-017: CVC из двух цифр
    @Test
    void shouldNotSubmitCreditWithShortCvc() {
        PaymentPage page = openCreditForm();

        fillForm(
                page, APPROVED_CARD, validMonth(),
                validYear(), "IVAN IVANOV", "12"
        ).submit();

        page.checkInvalidFormat(page.getCvcField());
    }
}
