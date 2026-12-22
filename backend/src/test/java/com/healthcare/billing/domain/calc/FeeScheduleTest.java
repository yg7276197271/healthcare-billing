package com.healthcare.billing.domain.calc;

import com.healthcare.billing.domain.model.Specialty;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import java.math.BigDecimal;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FeeScheduleTest {

    private final FeeSchedule schedule = FeeSchedule.standard();

    @ParameterizedTest(name = "{0} with {1} years -> {2}")
    @CsvSource({
            "ORTHO,   0,  800.00",
            "ORTHO,   19, 800.00",
            "ORTHO,   20, 1000.00",
            "ORTHO,   29, 1000.00",
            "ORTHO,   30, 1500.00",
            "ORTHO,   45, 1500.00",
            "CARDIO,  19, 1000.00",
            "CARDIO,  20, 1500.00",
            "CARDIO,  29, 1500.00",
            "CARDIO,  30, 2000.00"
    })
    void picksFeeFromSpecialtyAndExperienceBand(Specialty specialty, int years, String expected) {
        assertThat(schedule.feeFor(specialty, years)).isEqualByComparingTo(expected);
    }

    @Test
    void everySpecialtyHasThreeBands() {
        for (Specialty specialty : Specialty.values()) {
            assertThat(schedule.feeFor(specialty, 5)).isPositive();
            assertThat(schedule.feeFor(specialty, 25)).isPositive();
            assertThat(schedule.feeFor(specialty, 35)).isPositive();
        }
    }

    @Test
    void failsClearlyWhenSpecialtyHasNoFee() {
        FeeSchedule empty = new FeeSchedule(Map.of());

        assertThatThrownBy(() -> empty.feeFor(Specialty.ORTHO, 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ORTHO");
    }

    @Test
    void feesAreReturnedWithTwoDecimals() {
        BigDecimal fee = schedule.feeFor(Specialty.ORTHO, 5);

        assertThat(fee.scale()).isEqualTo(2);
    }
}
