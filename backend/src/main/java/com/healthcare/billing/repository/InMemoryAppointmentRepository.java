package com.healthcare.billing.repository;

import com.healthcare.billing.domain.model.Appointment;
import com.healthcare.billing.domain.model.AppointmentStatus;
import org.springframework.stereotype.Repository;

import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

@Repository
public class InMemoryAppointmentRepository implements AppointmentRepository {

    private final Map<String, Map<String, Appointment>> byPatient = new ConcurrentHashMap<>();

    @Override
    public Appointment save(Appointment appointment) {
        byPatient.computeIfAbsent(appointment.patientKey(), key -> new ConcurrentHashMap<>())
                .put(appointment.id(), appointment);
        return appointment;
    }

    @Override
    public int countComplete(String patientKey) {
        Map<String, Appointment> visits = byPatient.getOrDefault(patientKey, Map.of());
        return (int) visits.values().stream()
                .filter(a -> a.status() == AppointmentStatus.COMPLETE)
                .count();
    }
}
