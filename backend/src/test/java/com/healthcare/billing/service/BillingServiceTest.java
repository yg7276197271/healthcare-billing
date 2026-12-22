package com.healthcare.billing.service;

import com.healthcare.billing.domain.calc.BillCalculator;
import com.healthcare.billing.domain.calc.DiscountPolicy;
import com.healthcare.billing.domain.calc.FeeSchedule;
import com.healthcare.billing.domain.calc.PercentageCoveragePolicy;
import com.healthcare.billing.domain.calc.TaxPolicy;
import com.healthcare.billing.domain.model.Appointment;
import com.healthcare.billing.domain.model.AppointmentStatus;
import com.healthcare.billing.domain.model.Doctor;
import com.healthcare.billing.domain.model.Insurance;
import com.healthcare.billing.domain.model.Patient;
import com.healthcare.billing.domain.model.Specialty;
import com.healthcare.billing.domain.validation.BillingRequestValidator;
import com.healthcare.billing.domain.validation.ValidationException;
import com.healthcare.billing.repository.AppointmentRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.time.Clock;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneOffset;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class BillingServiceTest {

    // "Today" is fixed so experience and age never change under the tests.
    private static final Clock CLOCK = Clock.fixed(Instant.parse("2026-06-15T10:00:00Z"), ZoneOffset.UTC);

    @Mock
    private AppointmentRepository repository;

    private BillingService service;

    private final Patient patient = new Patient("Ann", "Lee", LocalDate.of(1985, 4, 12));
    private final Insurance insurance = new Insurance("610014", "MEDDPROD", "m123456");
    // started 2001-06-01 -> 25 completed years on 2026-06-15
    private final Doctor ortho = new Doctor("Raj", "Rao", "1234567893", Specialty.ORTHO, LocalDate.of(2001, 6, 1));

    @BeforeEach
    void setUp() {
        BillCalculator calculator = new BillCalculator(
                FeeSchedule.standard(),
                new DiscountPolicy(10),
                new TaxPolicy(new BigDecimal("12")),
                new PercentageCoveragePolicy(new BigDecimal("90")));
        service = new BillingService(repository, calculator, new BillingRequestValidator(), CLOCK);
    }

    @Test
    void previewUsesPriorVisitsForTheDiscountAndSavesNothing() {
        when(repository.countComplete("M123456")).thenReturn(3);

        BillingResult result = service.preview(patient, insurance, ortho);

        assertThat(result.bill().discountPercent()).isEqualTo(3);
        assertThat(result.bill().totalAmount().toPlainString()).isEqualTo("1086.40");
        assertThat(result.bill().insuranceAmount().toPlainString()).isEqualTo("977.76");
        assertThat(result.bill().copayAmount().toPlainString()).isEqualTo("108.64");
        assertThat(result.priorCompletedVisits()).isEqualTo(3);
        assertThat(result.doctorExperienceYears()).isEqualTo(25);
        assertThat(result.patientAge()).isEqualTo(41);
        assertThat(result.appointmentId()).isNull();
        verify(repository, never()).save(any());
    }

    @Test
    void completeBillingSavesACompleteAppointment() {
        when(repository.countComplete("M123456")).thenReturn(0);

        BillingResult result = service.completeBilling(patient, insurance, ortho);

        ArgumentCaptor<Appointment> saved = ArgumentCaptor.forClass(Appointment.class);
        verify(repository).save(saved.capture());
        assertThat(saved.getValue().status()).isEqualTo(AppointmentStatus.COMPLETE);
        assertThat(saved.getValue().patientKey()).isEqualTo("M123456");
        assertThat(saved.getValue().doctorNpi()).isEqualTo("1234567893");
        assertThat(saved.getValue().total()).isEqualByComparingTo(result.bill().totalAmount());
        assertThat(result.appointmentId()).isEqualTo(saved.getValue().id());
    }

    @Test
    void discountStopsAtTenPercentEvenWithManyVisits() {
        when(repository.countComplete("M123456")).thenReturn(14);

        BillingResult result = service.preview(patient, insurance, ortho);

        assertThat(result.bill().discountPercent()).isEqualTo(10);
    }

    @Test
    void memberIdMatchesRegardlessOfCase() {
        // the fixture insurance has member id "m123456" in lower case
        when(repository.countComplete("M123456")).thenReturn(2);

        BillingResult result = service.preview(patient, insurance, ortho);

        assertThat(result.priorCompletedVisits()).isEqualTo(2);
    }

    @Test
    void invalidRequestIsRejectedBeforeAnyStorageCall() {
        Doctor badNpi = new Doctor("Raj", "Rao", "0000000000", Specialty.ORTHO, LocalDate.of(2001, 6, 1));

        assertThatThrownBy(() -> service.completeBilling(patient, insurance, badNpi))
                .isInstanceOf(ValidationException.class);

        verifyNoInteractions(repository);
    }
}
