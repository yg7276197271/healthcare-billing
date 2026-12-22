package com.healthcare.billing.domain.validation;

import com.healthcare.billing.domain.calc.FeeSchedule;
import com.healthcare.billing.domain.model.Doctor;
import com.healthcare.billing.domain.model.Insurance;
import com.healthcare.billing.domain.model.Patient;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/**
 * All input rules live here, in one place. The UI repeats only the cheap ones for quick feedback;
 * this is the source of truth.
 */
public class BillingRequestValidator {

    private static final int MAX_NAME_LENGTH = 50;
    private static final int MAX_PATIENT_AGE = 120;

    private final FeeSchedule feeSchedule;

    public BillingRequestValidator(FeeSchedule feeSchedule) {
        this.feeSchedule = feeSchedule;
    }

    public void validate(Patient patient, Insurance insurance, Doctor doctor, LocalDate today) {
        List<FieldError> errors = new ArrayList<>();

        checkName(errors, "patient.firstName", patient.firstName());
        checkName(errors, "patient.lastName", patient.lastName());
        checkDateOfBirth(errors, patient.dob(), today);

        checkPattern(errors, "insurance.bin", insurance.bin(), "\\d{6}", "must be exactly 6 digits");
        checkPattern(errors, "insurance.pcn", insurance.pcn(), "[A-Za-z0-9]{1,10}", "must be 1 to 10 letters or digits");
        checkPattern(errors, "insurance.memberId", insurance.memberId(), "[A-Za-z0-9]{1,20}", "must be 1 to 20 letters or digits");

        checkName(errors, "doctor.firstName", doctor.firstName());
        checkName(errors, "doctor.lastName", doctor.lastName());
        if (!NpiValidator.isValid(doctor.npi())) {
            errors.add(new FieldError("doctor.npi", "must be a valid 10-digit NPI"));
        }
        checkSpecialty(errors, doctor.specialty());
        checkPracticeStartDate(errors, doctor.practiceStartDate(), today);

        if (!errors.isEmpty()) {
            throw new ValidationException(errors);
        }
    }

    private void checkName(List<FieldError> errors, String field, String value) {
        if (value == null || value.isBlank()) {
            errors.add(new FieldError(field, "is required"));
        } else if (value.length() > MAX_NAME_LENGTH) {
            errors.add(new FieldError(field, "must be at most " + MAX_NAME_LENGTH + " characters"));
        }
    }

    private void checkPattern(List<FieldError> errors, String field, String value, String regex, String message) {
        if (value == null || !value.matches(regex)) {
            errors.add(new FieldError(field, message));
        }
    }

    // a specialty is valid when it has a fee configured
    private void checkSpecialty(List<FieldError> errors, String specialty) {
        if (specialty == null || specialty.isBlank()) {
            errors.add(new FieldError("doctor.specialty", "is required"));
        } else if (!feeSchedule.supports(specialty)) {
            errors.add(new FieldError("doctor.specialty",
                    "must be one of " + String.join(", ", feeSchedule.specialties())));
        }
    }

    private void checkDateOfBirth(List<FieldError> errors, LocalDate dob, LocalDate today) {
        if (dob == null) {
            errors.add(new FieldError("patient.dob", "is required"));
        } else if (dob.isAfter(today)) {
            errors.add(new FieldError("patient.dob", "cannot be in the future"));
        } else if (dob.isBefore(today.minusYears(MAX_PATIENT_AGE))) {
            errors.add(new FieldError("patient.dob", "is more than " + MAX_PATIENT_AGE + " years ago"));
        }
    }

    private void checkPracticeStartDate(List<FieldError> errors, LocalDate start, LocalDate today) {
        if (start == null) {
            errors.add(new FieldError("doctor.practiceStartDate", "is required"));
        } else if (start.isAfter(today)) {
            errors.add(new FieldError("doctor.practiceStartDate", "cannot be in the future"));
        }
    }
}
