package com.healthcare.billing.domain.validation;

import com.healthcare.billing.domain.model.Doctor;
import com.healthcare.billing.domain.model.Insurance;
import com.healthcare.billing.domain.model.Patient;
import com.healthcare.billing.domain.calc.TestFees;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.ValueSource;

import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatCode;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

class BillingRequestValidatorTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 6, 15);

    private final BillingRequestValidator validator = new BillingRequestValidator(TestFees.standard());

    private final Patient patient = new Patient("Ann", "Lee", LocalDate.of(1985, 4, 12));
    private final Insurance insurance = new Insurance("610014", "MEDDPROD", "M123456");
    private final Doctor doctor = new Doctor("Raj", "Rao", "1234567893", "ORTHO", LocalDate.of(2001, 6, 1));

    @Test
    void acceptsAValidRequest() {
        assertThatCode(() -> validator.validate(patient, insurance, doctor, TODAY)).doesNotThrowAnyException();
    }

    @Test
    void rejectsBadNpiAndBinTogetherAndReportsBothFields() {
        Insurance badInsurance = new Insurance("12345", "MEDDPROD", "M123456");
        Doctor badDoctor = new Doctor("Raj", "Rao", "12345", "ORTHO", LocalDate.of(2001, 6, 1));

        assertThatThrownBy(() -> validator.validate(patient, badInsurance, badDoctor, TODAY))
                .isInstanceOfSatisfying(ValidationException.class, e ->
                        assertThat(e.errors()).extracting(FieldError::field)
                                .containsExactlyInAnyOrder("insurance.bin", "doctor.npi"));
    }

    @Test
    void rejectsFutureDobAndFuturePracticeStart() {
        Patient unborn = new Patient("Ann", "Lee", TODAY.plusDays(1));
        Doctor future = new Doctor("Raj", "Rao", "1234567893", "ORTHO", TODAY.plusDays(1));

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

    @Test
    void rejectsANameLongerThan50Characters() {
        Patient longName = new Patient("A".repeat(51), "Lee", LocalDate.of(1985, 4, 12));

        assertOnlyFieldRejected(longName, insurance, "patient.firstName");
    }

    @ParameterizedTest
    @ValueSource(strings = {"ABC-1", "ABCDEFGHIJK"})
    void rejectsAPcnThatIsNotOneToTenLettersOrDigits(String pcn) {
        assertOnlyFieldRejected(patient, new Insurance("610014", pcn, "M123456"), "insurance.pcn");
    }

    @ParameterizedTest
    @ValueSource(strings = {"M 12", "M12345678901234567890"})
    void rejectsAMemberIdThatIsNotOneToTwentyLettersOrDigits(String memberId) {
        assertOnlyFieldRejected(patient, new Insurance("610014", "MEDDPROD", memberId), "insurance.memberId");
    }

    private void assertOnlyFieldRejected(Patient p, Insurance i, String field) {
        assertThatThrownBy(() -> validator.validate(p, i, doctor, TODAY))
                .isInstanceOfSatisfying(ValidationException.class, e ->
                        assertThat(e.errors()).extracting(FieldError::field).containsExactly(field));
    }
}
