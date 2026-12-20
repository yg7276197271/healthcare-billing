package com.yogesh.billing.service;

import com.yogesh.billing.domain.calc.BillCalculator;
import com.yogesh.billing.domain.model.Appointment;
import com.yogesh.billing.domain.model.AppointmentStatus;
import com.yogesh.billing.domain.model.Bill;
import com.yogesh.billing.domain.model.Doctor;
import com.yogesh.billing.domain.model.Insurance;
import com.yogesh.billing.domain.model.Patient;
import com.yogesh.billing.domain.validation.BillingRequestValidator;
import com.yogesh.billing.repository.AppointmentRepository;
import org.springframework.stereotype.Service;

import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.util.UUID;

@Service
public class BillingService {

    private final AppointmentRepository appointmentRepository;
    private final BillCalculator billCalculator;
    private final BillingRequestValidator validator;
    private final Clock clock;

    public BillingService(AppointmentRepository appointmentRepository,
                          BillCalculator billCalculator,
                          BillingRequestValidator validator,
                          Clock clock) {
        this.appointmentRepository = appointmentRepository;
        this.billCalculator = billCalculator;
        this.validator = validator;
        this.clock = clock;
    }

    /** Works out the bill without saving anything. */
    public BillingResult preview(Patient patient, Insurance insurance, Doctor doctor) {
        return calculate(patient, insurance, doctor);
    }

    /** Works out the bill and records the consultation as COMPLETE (counts towards future discounts). */
    public BillingResult completeBilling(Patient patient, Insurance insurance, Doctor doctor) {
        BillingResult result = calculate(patient, insurance, doctor);

        Appointment appointment = new Appointment(
                UUID.randomUUID().toString(),
                patientKey(insurance),
                doctor.npi(),
                AppointmentStatus.COMPLETE,
                Instant.now(clock),
                result.bill().totalAmount());
        appointmentRepository.save(appointment);

        return result.withAppointmentId(appointment.id());
    }

    private BillingResult calculate(Patient patient, Insurance insurance, Doctor doctor) {
        LocalDate today = LocalDate.now(clock);
        validator.validate(patient, insurance, doctor, today);

        int experienceYears = doctor.experienceYearsOn(today);
        int priorVisits = appointmentRepository.countComplete(patientKey(insurance));

        Bill bill = billCalculator.calculate(doctor.specialty(), experienceYears, priorVisits);

        return new BillingResult(bill, patient.ageOn(today), experienceYears, priorVisits, null);
    }

    // The brief has no patient id, so the insurance member id identifies the patient.
    private String patientKey(Insurance insurance) {
        return insurance.memberId().toUpperCase();
    }
}
