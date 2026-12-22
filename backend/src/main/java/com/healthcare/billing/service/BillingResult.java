package com.healthcare.billing.service;

import com.healthcare.billing.domain.model.Bill;

public record BillingResult(Bill bill,
                            int patientAge,
                            int doctorExperienceYears,
                            int priorCompletedVisits,
                            String appointmentId) {

    public BillingResult withAppointmentId(String id) {
        return new BillingResult(bill, patientAge, doctorExperienceYears, priorCompletedVisits, id);
    }
}
