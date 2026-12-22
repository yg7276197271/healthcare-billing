package com.healthcare.billing.domain.calc;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;
import org.junit.jupiter.params.provider.ValueSource;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class FeeScheduleTest {

    private final FeeSchedule schedule = TestFees.standard();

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
    void picksFeeFromSpecialtyAndExperienceBand(String specialty, int years, String expected) {
        assertThat(schedule.feeFor(specialty, years)).isEqualByComparingTo(expected);
    }

    @Test
    void everySpecialtyHasThreeBands() {
        for (String specialty : schedule.specialties()) {
            assertThat(schedule.feeFor(specialty, 5)).isPositive();
            assertThat(schedule.feeFor(specialty, 25)).isPositive();
            assertThat(schedule.feeFor(specialty, 35)).isPositive();
        }
    }

    @Test
    void failsClearlyWhenSpecialtyHasNoFee() {
        assertThatThrownBy(() -> schedule.feeFor("ASTROLOGY", 10))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("ASTROLOGY");
    }

    @Test
    void acceptsASpecialtyItHasNeverHeardOf() {
        FeeSchedule dermatology = new FeeSchedule(Map.of("DERMATOLOGY", TestFees.amounts("600", "850", "1100")));

        assertThat(dermatology.feeFor("DERMATOLOGY", 25)).isEqualByComparingTo("850");
    }

    @ParameterizedTest
    @ValueSource(strings = {"600,850", "600,850,1100,1300", "600,0,1100", "600,-1,1100"})
    void refusesARowThatIsNotThreePositiveFees(String row) {
        Map<String, List<BigDecimal>> fees = Map.of("DERMATOLOGY", TestFees.amounts(row.split(",")));

        assertThatThrownBy(() -> new FeeSchedule(fees))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("DERMATOLOGY");
    }

    @Test
    void refusesAnEmptyTable() {
        assertThatThrownBy(() -> new FeeSchedule(Map.of())).isInstanceOf(IllegalArgumentException.class);
    }

    @Test
    void feesAreReturnedWithTwoDecimals() {
        BigDecimal fee = schedule.feeFor("ORTHO", 5);

        assertThat(fee.scale()).isEqualTo(2);
    }
}
