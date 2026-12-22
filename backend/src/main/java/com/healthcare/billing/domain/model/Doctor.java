package com.healthcare.billing.domain.model;

import java.time.LocalDate;
import java.time.Period;

public record Doctor(String firstName,
                     String lastName,
                     String npi,
                     Specialty specialty,
                     LocalDate practiceStartDate) {

    // Completed years of practice. 20 years exactly counts as 20.
    public int experienceYearsOn(LocalDate today) {
        return Period.between(practiceStartDate, today).getYears();
    }
}
