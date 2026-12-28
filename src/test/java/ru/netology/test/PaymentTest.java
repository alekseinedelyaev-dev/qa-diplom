
package ru.netology.test;

import org.junit.jupiter.api.Test;
import ru.netology.data.DataHelper;
import ru.netology.data.DatabaseHelper;
import ru.netology.page.PaymentPage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static ru.netology.page.PaymentPage.Field.*;

public class PaymentTest {

    private PaymentPage openPaymentForm() {
        return new PaymentPage(false);
    }

    @Test
    void shouldSuccessfullyPayForTour() {
        PaymentPage page = openPaymentForm();
        String previousId = DatabaseHelper.getLatestPaymentId();

        page.fillForm(DataHelper.validCard()).submit();
        page.checkSuccess();

        String paymentId = DatabaseHelper.waitForNewPaymentId(previousId);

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

        String paymentId = DatabaseHelper.waitForNewPaymentId(previousId);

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

        page.fillForm(DataHelper.cardWithEmptyNumber()).submit();

        page.checkInvalidFormat(CARD_NUMBER);
    }

    @Test
    void shouldNotPayWithEmptyMonth() {
        PaymentPage page = openPaymentForm();

        page.fillForm(DataHelper.cardWithEmptyMonth()).submit();

        page.checkInvalidFormat(MONTH);
    }

    @Test
    void shouldNotPayWithEmptyYear() {
        PaymentPage page = openPaymentForm();

        page.fillForm(DataHelper.cardWithEmptyYear()).submit();

        page.checkInvalidFormat(YEAR);
    }

    @Test
    void shouldNotPayWithEmptyOwner() {
        PaymentPage page = openPaymentForm();

        page.fillForm(DataHelper.cardWithEmptyOwner()).submit();

        page.checkRequired(OWNER);
    }

    @Test
    void shouldNotPayWithEmptyCvc() {
        PaymentPage page = openPaymentForm();

        page.fillForm(DataHelper.cardWithEmptyCvc()).submit();

        page.checkRequired(CVC);
    }

    @Test
    void shouldNotPayWithShortCardNumber() {
        PaymentPage page = openPaymentForm();

        page.fillForm(DataHelper.cardWithShortNumber()).submit();

        page.checkInvalidFormat(CARD_NUMBER);
    }

    @Test
    void shouldNotPayWithOneDigitMonth() {
        PaymentPage page = openPaymentForm();

        page.fillForm(DataHelper.cardWithOneDigitMonth()).submit();

        page.checkInvalidFormat(MONTH);
    }

    @Test
    void shouldNotPayWithZeroMonth() {
        PaymentPage page = openPaymentForm();

        page.fillForm(DataHelper.cardWithZeroMonth()).submit();

        page.checkInvalidCardExpiration(MONTH);
    }

    @Test
    void shouldNotPayWithMonthThirteen() {
        PaymentPage page = openPaymentForm();

        page.fillForm(DataHelper.cardWithMonthThirteen()).submit();

        page.checkInvalidCardExpiration(MONTH);
    }

    @Test
    void shouldNotPayWithExpiredYear() {
        PaymentPage page = openPaymentForm();

        page.fillForm(DataHelper.cardWithExpiredYear()).submit();

        page.checkFieldError(YEAR, "Истёк срок действия карты");
    }

    @Test
    void shouldNotPayWithExpiredMonth() {
        PaymentPage page = openPaymentForm();

        assumeTrue(
                DataHelper.hasExpiredMonthInCurrentYear(),
                "В январе нет истёкшего месяца текущего года"
        );

        page.fillForm(DataHelper.cardWithExpiredMonth()).submit();

        page.checkFieldError(
                MONTH,
                "Неверно указан срок действия карты"
        );
    }

    @Test
    void shouldNotPayWithNumericOwner() {
        PaymentPage page = openPaymentForm();

        page.fillForm(DataHelper.cardWithNumericOwner()).submit();

        page.checkFieldError(OWNER);
    }

    @Test
    void shouldNotPayWithShortCvc() {
        PaymentPage page = openPaymentForm();

        page.fillForm(DataHelper.cardWithShortCvc()).submit();

        page.checkInvalidFormat(CVC);
    }
}
