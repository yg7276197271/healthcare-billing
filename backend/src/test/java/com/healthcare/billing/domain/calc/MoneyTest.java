package com.healthcare.billing.domain.calc;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class MoneyTest {

    @Test
    void roundsHalfUpToTwoDecimals() {
        assertThat(Money.round(new BigDecimal("1.005")).toPlainString()).isEqualTo("1.01");
        assertThat(Money.round(new BigDecimal("1.004")).toPlainString()).isEqualTo("1.00");
    }

    @Test
    void percentOfKeepsTwoDecimals() {
        BigDecimal result = Money.percentOf(new BigDecimal("970.00"), new BigDecimal("12"));

        assertThat(result.toPlainString()).isEqualTo("116.40");
    }
}
