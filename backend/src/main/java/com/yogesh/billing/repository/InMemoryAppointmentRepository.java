package com.yogesh.billing.repository;

import com.yogesh.billing.domain.model.Appointment;
import com.yogesh.billing.domain.model.AppointmentStatus;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryAppointmentRepository implements AppointmentRepository {

    private final Map<String, Appointment> appointments = new ConcurrentHashMap<>();

    @Override
    public Appointment save(Appointment appointment) {
        appointments.put(appointment.id(), appointment);
        return appointment;
    }

    @Override
    public int countComplete(String patientKey) {
        return (int) appointments.values().stream()
                .filter(a -> a.patientKey().equals(patientKey))
                .filter(a -> a.status() == AppointmentStatus.COMPLETE)
                .count();
    }
}
