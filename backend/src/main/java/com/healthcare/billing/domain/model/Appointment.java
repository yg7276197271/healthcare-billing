package com.healthcare.billing.domain.model;

import java.math.BigDecimal;
import java.time.Instant;

public record Appointment(String id,
                          String patientKey,
                          String doctorNpi,
                          AppointmentStatus status,
                          Instant billedAt,
                          BigDecimal total) {
}
