package com.healthcare.billing.repository;

import com.healthcare.billing.domain.model.Appointment;

/**
 * What the billing service needs from storage. The service only knows this interface,
 * so the in-memory version can be replaced by a database one without touching it.
 */
public interface AppointmentRepository {

    Appointment save(Appointment appointment);

    int countComplete(String patientKey);
}
