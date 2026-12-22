package com.healthcare.billing.repository;

import com.healthcare.billing.domain.model.Appointment;

public interface AppointmentRepository {

    Appointment save(Appointment appointment);

    int countComplete(String patientKey);
}
