package com.healthcare.billing.domain.calc;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;

import static org.assertj.core.api.Assertions.assertThat;

class PercentageCoveragePolicyTest {

    private final CoveragePolicy policy = new PercentageCoveragePolicy(new BigDecimal("90"));

    @Test
    void insurancePaysNinetyPercentPatientPaysTen() {
        CoveragePolicy.Split split = policy.split(Money.of("1086.40"));

        assertThat(split.insuranceAmount().toPlainString()).isEqualTo("977.76");
        assertThat(split.copayAmount().toPlainString()).isEqualTo("108.64");
    }

    @Test
    void roundsInsuranceHalfUpAndCopayTakesTheRemainder() {
        // 90% of 10.05 = 9.045 -> 9.05, so copay must be 1.00
        CoveragePolicy.Split split = policy.split(Money.of("10.05"));

        assertThat(split.insuranceAmount().toPlainString()).isEqualTo("9.05");
        assertThat(split.copayAmount().toPlainString()).isEqualTo("1.00");
    }

    @ParameterizedTest
    @ValueSource(strings = {"0.01", "0.05", "10.05", "33.33", "999.99", "1086.40", "2240.00"})
    void partsAlwaysAddUpToTheTotal(String totalText) {
        BigDecimal total = Money.of(totalText);

        CoveragePolicy.Split split = policy.split(total);

        assertThat(split.insuranceAmount().add(split.copayAmount())).isEqualByComparingTo(total);
    }
}
