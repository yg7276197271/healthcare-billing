package com.healthcare.billing.domain.calc;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.CsvSource;

import static org.assertj.core.api.Assertions.assertThat;

class ExperienceBandTest {

    @ParameterizedTest(name = "{0} years -> {1}")
    @CsvSource({
            "0,  UNDER_20_YEARS",
            "19, UNDER_20_YEARS",
            "20, FROM_20_TO_29_YEARS",
            "29, FROM_20_TO_29_YEARS",
            "30, FROM_30_YEARS"
    })
    void picksTheBandFromYearsOfExperience(int years, ExperienceBand expected) {
        assertThat(ExperienceBand.forYears(years)).isEqualTo(expected);
    }
}
