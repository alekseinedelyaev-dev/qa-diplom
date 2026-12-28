
package ru.netology.data;

import java.time.YearMonth;

public final class DataHelper {

    private static final String APPROVED_CARD = "4444444444444441";
    private static final String DECLINED_CARD = "4444444444444442";
    private static final String SHORT_CARD = "444444444444444";

    private static final String VALID_OWNER = "IVAN IVANOV";
    private static final String NUMERIC_OWNER = "123456";

    private static final String VALID_CVC = "123";
    private static final String SHORT_CVC = "12";

    private static final String EMPTY = "";
    private static final String ONE_DIGIT_MONTH = "1";
    private static final String ZERO_MONTH = "00";
    private static final String INVALID_MONTH = "13";
    private static final String LAST_MONTH = "12";

    private DataHelper() {
    }

    public static String validMonth() {
        return String.format("%02d", YearMonth.now().getMonthValue());
    }

    public static String validYear() {
        return String.format("%02d", (YearMonth.now().getYear() + 1) % 100);
    }

    public static String currentYear() {
        return String.format("%02d", YearMonth.now().getYear() % 100);
    }

    public static String expiredYear() {
        return String.format("%02d", (YearMonth.now().getYear() - 1) % 100);
    }

    public static String expiredMonth() {
        return String.format("%02d", YearMonth.now().minusMonths(1).getMonthValue());
    }

    public static boolean hasExpiredMonthInCurrentYear() {
        return YearMonth.now().getMonthValue() > 1;
    }

    public static Card validCard() {
        return card(APPROVED_CARD, validMonth(), validYear(), VALID_OWNER, VALID_CVC);
    }

    public static Card declinedCard() {
        return card(DECLINED_CARD, validMonth(), validYear(), VALID_OWNER, VALID_CVC);
    }

    public static Card cardWithEmptyNumber() {
        return card(EMPTY, validMonth(), validYear(), VALID_OWNER, VALID_CVC);
    }

    public static Card cardWithEmptyMonth() {
        return card(APPROVED_CARD, EMPTY, validYear(), VALID_OWNER, VALID_CVC);
    }

    public static Card cardWithEmptyYear() {
        return card(APPROVED_CARD, validMonth(), EMPTY, VALID_OWNER, VALID_CVC);
    }

    public static Card cardWithEmptyOwner() {
        return card(APPROVED_CARD, validMonth(), validYear(), EMPTY, VALID_CVC);
    }

    public static Card cardWithEmptyCvc() {
        return card(APPROVED_CARD, validMonth(), validYear(), VALID_OWNER, EMPTY);
    }

    public static Card cardWithShortNumber() {
        return card(SHORT_CARD, validMonth(), validYear(), VALID_OWNER, VALID_CVC);
    }

    public static Card cardWithOneDigitMonth() {
        return card(APPROVED_CARD, ONE_DIGIT_MONTH, validYear(), VALID_OWNER, VALID_CVC);
    }

    public static Card cardWithZeroMonth() {
        return card(APPROVED_CARD, ZERO_MONTH, validYear(), VALID_OWNER, VALID_CVC);
    }

    public static Card cardWithMonthThirteen() {
        return card(APPROVED_CARD, INVALID_MONTH, validYear(), VALID_OWNER, VALID_CVC);
    }

    public static Card cardWithExpiredYear() {
        return card(APPROVED_CARD, LAST_MONTH, expiredYear(), VALID_OWNER, VALID_CVC);
    }

    public static Card cardWithExpiredMonth() {
        return card(APPROVED_CARD, expiredMonth(), currentYear(), VALID_OWNER, VALID_CVC);
    }

    public static Card cardWithNumericOwner() {
        return card(APPROVED_CARD, validMonth(), validYear(), NUMERIC_OWNER, VALID_CVC);
    }

    public static Card cardWithShortCvc() {
        return card(APPROVED_CARD, validMonth(), validYear(), VALID_OWNER, SHORT_CVC);
    }

    public static Card card(
            String number,
            String month,
            String year,
            String owner,
            String cvc
    ) {
        return new Card(number, month, year, owner, cvc);
    }

    public static final class Card {

        public final String number;
        public final String month;
        public final String year;
        public final String owner;
        public final String cvc;

        private Card(
                String number,
                String month,
                String year,
                String owner,
                String cvc
        ) {
            this.number = number;
            this.month = month;
            this.year = year;
            this.owner = owner;
            this.cvc = cvc;
        }
    }
}
