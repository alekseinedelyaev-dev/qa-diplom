
package ru.netology.data;

import java.time.YearMonth;

public final class DataHelper {

    public static final String APPROVED_CARD = "4444444444444441";
    public static final String DECLINED_CARD = "4444444444444442";

    private static final String VALID_OWNER = "IVAN IVANOV";
    private static final String VALID_CVC = "123";

    private DataHelper() {
    }

    public static String validMonth() {
        return String.format("%02d", YearMonth.now().getMonthValue());
    }

    public static String validYear() {
        return String.format("%02d",
                (YearMonth.now().getYear() + 1) % 100);
    }

    public static String currentYear() {
        return String.format("%02d",
                YearMonth.now().getYear() % 100);
    }

    public static String expiredYear() {
        return String.format("%02d",
                (YearMonth.now().getYear() - 1) % 100);
    }

    public static String expiredMonth() {
        return String.format("%02d",
                YearMonth.now().minusMonths(1).getMonthValue());
    }

    public static Card validCard() {
        return card(
                APPROVED_CARD,
                validMonth(),
                validYear(),
                VALID_OWNER,
                VALID_CVC
        );
    }

    public static Card declinedCard() {
        return card(
                DECLINED_CARD,
                validMonth(),
                validYear(),
                VALID_OWNER,
                VALID_CVC
        );
    }

    public static Card cardWithZeroMonth() {
        return card(
                APPROVED_CARD,
                "00",
                validYear(),
                VALID_OWNER,
                VALID_CVC
        );
    }

    public static Card cardWithNumericOwner() {
        return card(
                APPROVED_CARD,
                validMonth(),
                validYear(),
                "123456",
                VALID_CVC
        );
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
