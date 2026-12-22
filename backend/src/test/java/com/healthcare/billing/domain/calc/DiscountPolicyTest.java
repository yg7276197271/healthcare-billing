package com.healthcare.billing.domain.calc;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class DiscountPolicyTest {

    private final DiscountPolicy policy = new DiscountPolicy(10);

    @ParameterizedTest(name = "{0} earlier visits -> {1}%")
    @CsvSource({
            "0,  0",
            "1,  1",
            "3,  3",
            "9,  9",
            "10, 10",
            "11, 10",
            "14, 10",
            "100, 10"
    })
    void discountEqualsVisitCountUpToTheCap(int visits, int expectedPercent) {
        assertThat(policy.percentFor(visits)).isEqualTo(expectedPercent);
    }

    @Test
    void rejectsNegativeVisitCount() {
        assertThatThrownBy(() -> policy.percentFor(-1))
                .isInstanceOf(IllegalArgumentException.class);
    }
}
