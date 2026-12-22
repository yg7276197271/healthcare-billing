package com.healthcare.billing.domain.calc;

import java.math.BigDecimal;
import java.math.RoundingMode;

/**
 * Small helper so all money maths rounds the same way: 2 decimals, HALF_UP.
 * We use BigDecimal because double can't represent values like 0.1 exactly.
 */
public final class Money {

    private static final int SCALE = 2;
    private static final RoundingMode ROUNDING = RoundingMode.HALF_UP;
    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    private Money() {
    }

    public static BigDecimal of(String value) {
        return round(new BigDecimal(value));
    }

    public static BigDecimal round(BigDecimal value) {
        return value.setScale(SCALE, ROUNDING);
    }

    public static BigDecimal percentOf(BigDecimal amount, BigDecimal percent) {
        return round(amount.multiply(percent).divide(HUNDRED));
    }
}
