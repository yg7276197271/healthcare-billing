package com.healthcare.billing.domain.model;

import java.time.LocalDate;
import java.time.Period;

public record Doctor(String firstName,
                     String lastName,
                     String npi,
                     String specialty,
                     LocalDate practiceStartDate) {

    public int experienceYearsOn(LocalDate today) {
        return Period.between(practiceStartDate, today).getYears();
    }
}
