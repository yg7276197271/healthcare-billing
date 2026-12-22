package com.healthcare.billing.api.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotNull;

import java.time.LocalDate;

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
                            String specialty,
                            LocalDate practiceStartDate) {
    }
}
