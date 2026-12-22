package com.healthcare.billing.api.dto;

import com.healthcare.billing.domain.model.Specialty;
import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

/**
 * JSON shape of a billing request. Dates are ISO (yyyy-MM-dd) on the wire;
 * the UI converts to and from MM/DD/YYYY. Detailed rules are checked in the domain validator.
 */
public record BillRequest(@NotNull @Valid PatientDto patient,
                          @NotNull @Valid InsuranceDto insurance,
                          @NotNull @Valid DoctorDto doctor) {

    public record PatientDto(String firstName, String lastName, LocalDate dob) {
    }

    public record InsuranceDto(String bin, String pcn, String memberId) {
    }

    public record DoctorDto(String firstName,
                            String lastName,
                            String npi,
                            Specialty specialty,
                            LocalDate practiceStartDate) {
    }
}
