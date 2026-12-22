package com.healthcare.billing.domain.validation;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.NullAndEmptySource;
import org.junit.jupiter.params.provider.ValueSource;

import static org.assertj.core.api.Assertions.assertThat;

class NpiValidatorTest {

    @Test
    void acceptsTheStandardExampleNpi() {
        assertThat(NpiValidator.isValid("1234567893")).isTrue();
    }

    @Test
    void rejectsWrongCheckDigit() {
        assertThat(NpiValidator.isValid("1234567890")).isFalse();
    }

    @ParameterizedTest
    @NullAndEmptySource
    @ValueSource(strings = {"123456789", "12345678931", "12345abcde", "123 456 789"})
    void rejectsWrongLengthOrNonDigits(String npi) {
        assertThat(NpiValidator.isValid(npi)).isFalse();
    }
}
