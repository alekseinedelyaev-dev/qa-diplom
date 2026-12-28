
package ru.netology.test;

import org.junit.jupiter.api.Test;
import ru.netology.data.DataHelper;
import ru.netology.data.DatabaseHelper;
import ru.netology.page.PaymentPage;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotNull;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static ru.netology.page.PaymentPage.Field.*;

public class CreditTest {

    private PaymentPage openCreditForm() {
        return new PaymentPage(true);
    }

    @Test
    void shouldApproveCreditWithApprovedCard() {
        PaymentPage page = openCreditForm();
        String previousId = DatabaseHelper.getLatestCreditId();

        page.fillForm(DataHelper.validCard()).submit();
        page.checkSuccess();

        String creditId = DatabaseHelper.waitForNewCreditId(previousId);

        assertNotNull(
                creditId,
                "После отправки формы должна появиться кредитная заявка"
        );

        assertEquals(
                "APPROVED",
                DatabaseHelper.getCreditStatusById(creditId),
                "Одобренная заявка должна иметь статус APPROVED"
        );

        assertTrue(
                DatabaseHelper.hasOrderForCredit(creditId),
                "Для одобренной кредитной заявки должен существовать заказ"
        );
    }

    @Test
    void shouldDeclineCreditWithDeclinedCard() {
        PaymentPage page = openCreditForm();
        String previousId = DatabaseHelper.getLatestCreditId();

        page.fillForm(DataHelper.declinedCard()).submit();

        String creditId = DatabaseHelper.waitForNewCreditId(previousId);

        assertNotNull(
                creditId,
                "После отправки формы должна появиться кредитная заявка"
        );

        assertEquals(
                "DECLINED",
                DatabaseHelper.getCreditStatusById(creditId),
                "Отклонённая заявка должна иметь статус DECLINED"
        );

        page.checkDeclined();
    }

    @Test
    void shouldNotSubmitEmptyCreditForm() {
        PaymentPage page = openCreditForm();

        page.submit();

        page.checkInvalidFormat(CARD_NUMBER);
        page.checkInvalidFormat(MONTH);
        page.checkInvalidFormat(YEAR);
        page.checkRequired(OWNER);
        page.checkRequired(CVC);
    }

    @Test
    void shouldNotSubmitCreditWithEmptyCardNumber() {
        PaymentPage page = openCreditForm();

        page.fillForm(DataHelper.cardWithEmptyNumber()).submit();

        page.checkInvalidFormat(CARD_NUMBER);
    }

    @Test
    void shouldNotSubmitCreditWithEmptyMonth() {
        PaymentPage page = openCreditForm();

        page.fillForm(DataHelper.cardWithEmptyMonth()).submit();

        page.checkInvalidFormat(MONTH);
    }

    @Test
    void shouldNotSubmitCreditWithEmptyYear() {
        PaymentPage page = openCreditForm();

        page.fillForm(DataHelper.cardWithEmptyYear()).submit();

        page.checkInvalidFormat(YEAR);
    }

    @Test
    void shouldNotSubmitCreditWithEmptyOwner() {
        PaymentPage page = openCreditForm();

        page.fillForm(DataHelper.cardWithEmptyOwner()).submit();

        page.checkRequired(OWNER);
    }

    @Test
    void shouldNotSubmitCreditWithEmptyCvc() {
        PaymentPage page = openCreditForm();

        page.fillForm(DataHelper.cardWithEmptyCvc()).submit();

        page.checkRequired(CVC);
    }

    @Test
    void shouldNotSubmitCreditWithShortCardNumber() {
        PaymentPage page = openCreditForm();

        page.fillForm(DataHelper.cardWithShortNumber()).submit();

        page.checkInvalidFormat(CARD_NUMBER);
    }

    @Test
    void shouldNotSubmitCreditWithOneDigitMonth() {
        PaymentPage page = openCreditForm();

        page.fillForm(DataHelper.cardWithOneDigitMonth()).submit();

        page.checkInvalidFormat(MONTH);
    }

    @Test
    void shouldNotSubmitCreditWithZeroMonth() {
        PaymentPage page = openCreditForm();

        page.fillForm(DataHelper.cardWithZeroMonth()).submit();

        page.checkInvalidCardExpiration(MONTH);
    }

    @Test
    void shouldNotSubmitCreditWithMonthThirteen() {
        PaymentPage page = openCreditForm();

        page.fillForm(DataHelper.cardWithMonthThirteen()).submit();

        page.checkInvalidCardExpiration(MONTH);
    }

    @Test
    void shouldNotSubmitCreditWithExpiredYear() {
        PaymentPage page = openCreditForm();

        page.fillForm(DataHelper.cardWithExpiredYear()).submit();

        page.checkFieldError(YEAR, "Истёк срок действия карты");
    }

    @Test
    void shouldNotSubmitCreditWithExpiredMonth() {
        PaymentPage page = openCreditForm();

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
    void shouldNotSubmitCreditWithNumericOwner() {
        PaymentPage page = openCreditForm();

        page.fillForm(DataHelper.cardWithNumericOwner()).submit();

        page.checkFieldError(OWNER);
    }

    @Test
    void shouldNotSubmitCreditWithShortCvc() {
        PaymentPage page = openCreditForm();

        page.fillForm(DataHelper.cardWithShortCvc()).submit();

        page.checkInvalidFormat(CVC);
    }
}
