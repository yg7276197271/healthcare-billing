package com.healthcare.billing.domain.validation;

import com.healthcare.billing.domain.model.Doctor;
import com.healthcare.billing.domain.model.Insurance;
import com.healthcare.billing.domain.model.Patient;
import com.healthcare.billing.domain.model.Specialty;
import org.junit.jupiter.api.Test;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BillingRequestValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    private final BillingRequestValidator validator = new BillingRequestValidator();

    private final Patient patient = new Patient("Ann", "Lee", LocalDate.of(1985, 4, 12));
    private final Insurance insurance = new Insurance("610014", "MEDDPROD", "M123456");
    private final Doctor doctor = new Doctor("Raj", "Rao", "1234567893", Specialty.ORTHO, LocalDate.of(2001, 6, 1));

    @Test
    void acceptsAValidRequest() {
        assertThatCode(() -> validator.validate(patient, insurance, doctor, TODAY)).doesNotThrowAnyException();
    }

    @Test
    void rejectsBadNpiAndBinTogetherAndReportsBothFields() {
        Insurance badInsurance = new Insurance("12345", "MEDDPROD", "M123456");
        Doctor badDoctor = new Doctor("Raj", "Rao", "1234567890", Specialty.ORTHO, LocalDate.of(2001, 6, 1));

        assertThatThrownBy(() -> validator.validate(patient, badInsurance, badDoctor, TODAY))
                .isInstanceOfSatisfying(ValidationException.class, e ->
                        assertThat(e.errors()).extracting(FieldError::field)
                                .containsExactlyInAnyOrder("insurance.bin", "doctor.npi"));
    }

    @Test
    void rejectsFutureDobAndFuturePracticeStart() {
        Patient unborn = new Patient("Ann", "Lee", TODAY.plusDays(1));
        Doctor future = new Doctor("Raj", "Rao", "1234567893", Specialty.ORTHO, TODAY.plusDays(1));

        assertThatThrownBy(() -> validator.validate(unborn, insurance, future, TODAY))
                .isInstanceOfSatisfying(ValidationException.class, e ->
                        assertThat(e.errors()).extracting(FieldError::field)
                                .containsExactlyInAnyOrder("patient.dob", "doctor.practiceStartDate"));
    }

    @Test
    void rejectsBlankNamesAndMissingFields() {
        Patient blank = new Patient(" ", null, null);

        assertThatThrownBy(() -> validator.validate(blank, insurance, doctor, TODAY))
                .isInstanceOfSatisfying(ValidationException.class, e ->
                        assertThat(e.errors()).extracting(FieldError::field)
                                .containsExactlyInAnyOrder("patient.firstName", "patient.lastName", "patient.dob"));
    }

    @Test
    void rejectsDobOlderThan120Years() {
        Patient tooOld = new Patient("Ann", "Lee", TODAY.minusYears(121));

        assertThatThrownBy(() -> validator.validate(tooOld, insurance, doctor, TODAY))
                .isInstanceOf(ValidationException.class);
    }

    @Test
    void rejectsMissingSpecialty() {
        Doctor noSpecialty = new Doctor("Raj", "Rao", "1234567893", null, LocalDate.of(2001, 6, 1));

        assertThatThrownBy(() -> validator.validate(patient, insurance, noSpecialty, TODAY))
                .isInstanceOfSatisfying(ValidationException.class, e ->
                        assertThat(e.errors()).extracting(FieldError::field).containsExactly("doctor.specialty"));
    }
}
