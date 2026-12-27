
package ru.netology.test;

import org.junit.jupiter.api.Test;
import ru.netology.data.DatabaseHelper;
import ru.netology.data.DataHelper;
import ru.netology.page.PaymentPage;

import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static ru.netology.page.PaymentPage.Field.*;

public class PaymentTest {

    private PaymentPage openPaymentForm() {
        return new PaymentPage(false);
    }

    private PaymentPage fillForm(
            PaymentPage page,
            String number,
            String month,
            String year,
            String owner,
            String cvc
    ) {
        return page.fillForm(
                DataHelper.card(number, month, year, owner, cvc)
        );
    }

    @Test
    void shouldSuccessfullyPayForTour() {
        PaymentPage page = openPaymentForm();
        String previousId = DatabaseHelper.getLatestPaymentId();

        page.fillForm(DataHelper.validCard()).submit();
        page.checkSuccess();

        String paymentId =
                DatabaseHelper.waitForNewPaymentId(previousId);

        assertNotNull(
                paymentId,
                "После оплаты в базе должна появиться новая запись"
        );

        assertEquals(
                "APPROVED",
                DatabaseHelper.getPaymentStatusById(paymentId),
                "Успешная оплата должна иметь статус APPROVED"
        );
    }

    @Test
    void shouldDeclinePaymentWithDeclinedCard() {
        PaymentPage page = openPaymentForm();
        String previousId = DatabaseHelper.getLatestPaymentId();

        page.fillForm(DataHelper.declinedCard()).submit();

        String paymentId =
                DatabaseHelper.waitForNewPaymentId(previousId);

        assertNotNull(
                paymentId,
                "После отправки формы в базе должна появиться запись"
        );

        assertEquals(
                "DECLINED",
                DatabaseHelper.getPaymentStatusById(paymentId),
                "Отклонённая операция должна иметь статус DECLINED"
        );

        page.checkDeclined();
    }

    @Test
    void shouldNotPayWithEmptyForm() {
        PaymentPage page = openPaymentForm();

        page.submit();

        page.checkInvalidFormat(CARD_NUMBER);
        page.checkInvalidFormat(MONTH);
        page.checkInvalidFormat(YEAR);
        page.checkRequired(OWNER);
        page.checkRequired(CVC);
    }

    @Test
    void shouldNotPayWithEmptyCardNumber() {
        PaymentPage page = openPaymentForm();

        fillForm(
                page,
                "",
                DataHelper.validMonth(),
                DataHelper.validYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkInvalidFormat(CARD_NUMBER);
    }

    @Test
    void shouldNotPayWithEmptyMonth() {
        PaymentPage page = openPaymentForm();

        fillForm(
                page,
                DataHelper.APPROVED_CARD,
                "",
                DataHelper.validYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkInvalidFormat(MONTH);
    }

    @Test
    void shouldNotPayWithEmptyYear() {
        PaymentPage page = openPaymentForm();

        fillForm(
                page,
                DataHelper.APPROVED_CARD,
                DataHelper.validMonth(),
                "",
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkInvalidFormat(YEAR);
    }

    @Test
    void shouldNotPayWithEmptyOwner() {
        PaymentPage page = openPaymentForm();

        fillForm(
                page,
                DataHelper.APPROVED_CARD,
                DataHelper.validMonth(),
                DataHelper.validYear(),
                "",
                "123"
        ).submit();

        page.checkRequired(OWNER);
    }

    @Test
    void shouldNotPayWithEmptyCvc() {
        PaymentPage page = openPaymentForm();

        fillForm(
                page,
                DataHelper.APPROVED_CARD,
                DataHelper.validMonth(),
                DataHelper.validYear(),
                "IVAN IVANOV",
                ""
        ).submit();

        page.checkRequired(CVC);
    }

    @Test
    void shouldNotPayWithShortCardNumber() {
        PaymentPage page = openPaymentForm();

        fillForm(
                page,
                "444444444444444",
                DataHelper.validMonth(),
                DataHelper.validYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkInvalidFormat(CARD_NUMBER);
    }

    @Test
    void shouldNotPayWithOneDigitMonth() {
        PaymentPage page = openPaymentForm();

        fillForm(
                page,
                DataHelper.APPROVED_CARD,
                "1",
                DataHelper.validYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkInvalidFormat(MONTH);
    }

    @Test
    void shouldNotPayWithZeroMonth() {
        PaymentPage page = openPaymentForm();

        page.fillForm(
                DataHelper.cardWithZeroMonth()
        ).submit();

        page.checkInvalidCardExpiration(MONTH);
    }

    @Test
    void shouldNotPayWithMonthThirteen() {
        PaymentPage page = openPaymentForm();

        fillForm(
                page,
                DataHelper.APPROVED_CARD,
                "13",
                DataHelper.validYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkInvalidCardExpiration(MONTH);
    }

    @Test
    void shouldNotPayWithExpiredYear() {
        PaymentPage page = openPaymentForm();

        fillForm(
                page,
                DataHelper.APPROVED_CARD,
                "12",
                DataHelper.expiredYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkFieldError(
                YEAR,
                "Истёк срок действия карты"
        );
    }

    @Test
    void shouldNotPayWithExpiredMonth() {
        YearMonth now = YearMonth.now();

        assumeTrue(
                now.getMonthValue() > 1,
                "В январе нет истёкшего месяца текущего года"
        );

        PaymentPage page = openPaymentForm();

        fillForm(
                page,
                DataHelper.APPROVED_CARD,
                DataHelper.expiredMonth(),
                DataHelper.currentYear(),
                "IVAN IVANOV",
                "123"
        ).submit();

        page.checkFieldError(
                MONTH,
                "Неверно указан срок действия карты"
        );
    }

    @Test
    void shouldNotPayWithNumericOwner() {
        PaymentPage page = openPaymentForm();

        page.fillForm(
                DataHelper.cardWithNumericOwner()
        ).submit();

        page.checkFieldError(OWNER);
    }

    @Test
    void shouldNotPayWithShortCvc() {
        PaymentPage page = openPaymentForm();

        fillForm(
                page,
                DataHelper.APPROVED_CARD,
                DataHelper.validMonth(),
                DataHelper.validYear(),
                "IVAN IVANOV",
                "12"
        ).submit();

        page.checkInvalidFormat(CVC);
    }
}
