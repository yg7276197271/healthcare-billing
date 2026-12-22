package com.healthcare.billing.service;

import com.healthcare.billing.domain.model.Bill;

/**
 * What the service hands back: the bill plus the facts that were used to work it out.
 * appointmentId is only set when billing was completed (null for a preview).
 */
public record BillingResult(Bill bill,
                            int patientAge,
                            int doctorExperienceYears,
                            int priorCompletedVisits,
                            String appointmentId) {

    public BillingResult withAppointmentId(String id) {
        return new BillingResult(bill, patientAge, doctorExperienceYears, priorCompletedVisits, id);
    }
}
