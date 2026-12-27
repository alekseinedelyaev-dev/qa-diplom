
package ru.netology.test;

import org.junit.jupiter.api.Test;
import ru.netology.data.DatabaseHelper;
import ru.netology.data.DataHelper;
import ru.netology.page.PaymentPage;

import java.time.YearMonth;

import static org.junit.jupiter.api.Assertions.*;
import static org.junit.jupiter.api.Assumptions.assumeTrue;
import static ru.netology.page.PaymentPage.Field.*;

public class CreditTest {

    private PaymentPage openCreditForm() {
        return new PaymentPage(true);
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
    void shouldApproveCreditWithApprovedCard() {
        PaymentPage page = openCreditForm();
        String previousId = DatabaseHelper.getLatestCreditId();

        page.fillForm(DataHelper.validCard()).submit();
        page.checkSuccess();

        String creditId =
                DatabaseHelper.waitForNewCreditId(previousId);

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

        String creditId =
                DatabaseHelper.waitForNewCreditId(previousId);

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
    void shouldNotSubmitCreditWithEmptyMonth() {
        PaymentPage page = openCreditForm();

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
    void shouldNotSubmitCreditWithEmptyYear() {
        PaymentPage page = openCreditForm();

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
    void shouldNotSubmitCreditWithEmptyOwner() {
        PaymentPage page = openCreditForm();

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
    void shouldNotSubmitCreditWithEmptyCvc() {
        PaymentPage page = openCreditForm();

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
    void shouldNotSubmitCreditWithShortCardNumber() {
        PaymentPage page = openCreditForm();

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
    void shouldNotSubmitCreditWithOneDigitMonth() {
        PaymentPage page = openCreditForm();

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
    void shouldNotSubmitCreditWithZeroMonth() {
        PaymentPage page = openCreditForm();

        page.fillForm(
                DataHelper.cardWithZeroMonth()
        ).submit();

        page.checkInvalidCardExpiration(MONTH);
    }

    @Test
    void shouldNotSubmitCreditWithMonthThirteen() {
        PaymentPage page = openCreditForm();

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
    void shouldNotSubmitCreditWithExpiredYear() {
        PaymentPage page = openCreditForm();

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
    void shouldNotSubmitCreditWithExpiredMonth() {
        YearMonth now = YearMonth.now();

        assumeTrue(
                now.getMonthValue() > 1,
                "В январе нет истёкшего месяца текущего года"
        );

        PaymentPage page = openCreditForm();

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
    void shouldNotSubmitCreditWithNumericOwner() {
        PaymentPage page = openCreditForm();

        page.fillForm(
                DataHelper.cardWithNumericOwner()
        ).submit();

        page.checkFieldError(OWNER);
    }

    @Test
    void shouldNotSubmitCreditWithShortCvc() {
        PaymentPage page = openCreditForm();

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
