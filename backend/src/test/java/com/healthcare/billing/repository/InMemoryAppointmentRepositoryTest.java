package com.healthcare.billing.repository;

import com.healthcare.billing.domain.model.Appointment;
import com.healthcare.billing.domain.model.AppointmentStatus;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.Instant;

import static org.assertj.core.api.Assertions.assertThat;

class InMemoryAppointmentRepositoryTest {

    private final InMemoryAppointmentRepository repository = new InMemoryAppointmentRepository();

    @Test
    void countsOnlyCompleteAppointmentsOfThatPatient() {
        repository.save(appointment("a1", "M1", AppointmentStatus.COMPLETE));
        repository.save(appointment("a2", "M1", AppointmentStatus.COMPLETE));
        repository.save(appointment("a3", "M1", AppointmentStatus.SCHEDULED));
        repository.save(appointment("a4", "M1", AppointmentStatus.CANCELLED));
        repository.save(appointment("a5", "M2", AppointmentStatus.COMPLETE));

        assertThat(repository.countComplete("M1")).isEqualTo(2);
        assertThat(repository.countComplete("M2")).isEqualTo(1);
    }

    @Test
    void unknownPatientHasZeroVisits() {
        assertThat(repository.countComplete("NOBODY")).isZero();
    }

    @Test
    void savingTheSameAppointmentTwiceCountsItOnce() {
        repository.save(appointment("a1", "M1", AppointmentStatus.COMPLETE));
        repository.save(appointment("a1", "M1", AppointmentStatus.COMPLETE));

        assertThat(repository.countComplete("M1")).isEqualTo(1);
    }

    @Test
    void aStatusChangeIsReflectedInTheCount() {
        repository.save(appointment("a1", "M1", AppointmentStatus.COMPLETE));
        repository.save(appointment("a1", "M1", AppointmentStatus.CANCELLED));

        assertThat(repository.countComplete("M1")).isZero();
    }

    @Test
    void countsStayPerPatientWithManyPatients() {
        for (int i = 0; i < 500; i++) {
            repository.save(appointment("other-" + i, "OTHER-" + i, AppointmentStatus.COMPLETE));
        }
        repository.save(appointment("a1", "M1", AppointmentStatus.COMPLETE));
        repository.save(appointment("a2", "M1", AppointmentStatus.COMPLETE));

        assertThat(repository.countComplete("M1")).isEqualTo(2);
        assertThat(repository.countComplete("OTHER-7")).isEqualTo(1);
    }

    private Appointment appointment(String id, String patientKey, AppointmentStatus status) {
        return new Appointment(id, patientKey, "1234567893", status, Instant.now(), BigDecimal.TEN);
    }
}
