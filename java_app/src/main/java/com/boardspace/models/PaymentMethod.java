
package com.boardspace.models;

public enum PaymentMethod {

    CASH("cash", "Наличные"),

    CARD("card", "Банковская карта"),

    SBP("sbp", "Система быстрых платежей");

    private final String code;

    private final String title;

    PaymentMethod(
            String code,
            String title
    ) {

        this.code = code;

        this.title = title;
    }

    public String getCode() {

        return code;
    }

    public String getTitle() {

        return title;
    }

    public static PaymentMethod fromCode(
            String code
    ) {

        for (PaymentMethod method : values()) {

            if (method.code.equals(code)) {

                return method;
            }
        }

        throw new IllegalArgumentException(
                "Неизвестный способ оплаты: " + code
        );
    }

    @Override
    public String toString() {

        return title;
    }
}
