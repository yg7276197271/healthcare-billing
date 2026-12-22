package com.healthcare.billing.domain.model;

import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;

class PatientAndDoctorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    @Test
    void ageIsCompletedYears() {
        Patient birthdayToday = new Patient("Ann", "Lee", LocalDate.of(2000, 6, 15));
        Patient birthdayTomorrow = new Patient("Ann", "Lee", LocalDate.of(2000, 6, 16));

        assertThat(birthdayToday.ageOn(TODAY)).isEqualTo(26);
        assertThat(birthdayTomorrow.ageOn(TODAY)).isEqualTo(25);
    }

    @Test
    void leapDayBirthdayDoesNotBreakAge() {
        Patient patient = new Patient("Ann", "Lee", LocalDate.of(2000, 2, 29));

        assertThat(patient.ageOn(LocalDate.of(2026, 2, 28))).isEqualTo(25);
        assertThat(patient.ageOn(LocalDate.of(2026, 3, 1))).isEqualTo(26);
    }

    @Test
    void experienceCountsCompletedYears() {
        Doctor anniversaryToday = doctorStartedOn(LocalDate.of(2006, 6, 15));
        Doctor anniversaryTomorrow = doctorStartedOn(LocalDate.of(2006, 6, 16));

        assertThat(anniversaryToday.experienceYearsOn(TODAY)).isEqualTo(20);
        assertThat(anniversaryTomorrow.experienceYearsOn(TODAY)).isEqualTo(19);
    }

    @Test
    void newDoctorHasZeroYears() {
        assertThat(doctorStartedOn(LocalDate.of(2026, 1, 10)).experienceYearsOn(TODAY)).isZero();
    }

    private Doctor doctorStartedOn(LocalDate start) {
        return new Doctor("Raj", "Rao", "1234567893", Specialty.ORTHO, start);
    }
}
