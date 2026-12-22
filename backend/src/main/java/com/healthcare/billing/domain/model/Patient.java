package com.healthcare.billing.domain.model;

import java.time.LocalDate;
import java.time.Period;

public record Patient(String firstName, String lastName, LocalDate dob) {

    public int ageOn(LocalDate today) {
        return Period.between(dob, today).getYears();
    }
}
