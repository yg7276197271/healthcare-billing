package com.healthcare.billing.domain.calc;

import org.junit.jupiter.api.Test;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class TaxPolicyTest {

    private final TaxPolicy gst = new TaxPolicy(new BigDecimal("12"));

    @Test
    void chargesTwelvePercent() {
        assertThat(gst.taxOn(Money.of("1000")).toPlainString()).isEqualTo("120.00");
    }

    @Test
    void roundsToTheNearestCent() {
        // 12% of 33.33 = 3.9996 -> 4.00
        assertThat(gst.taxOn(Money.of("33.33")).toPlainString()).isEqualTo("4.00");
    }

    @Test
    void noTaxOnZero() {
        assertThat(gst.taxOn(Money.of("0")).toPlainString()).isEqualTo("0.00");
    }
}
