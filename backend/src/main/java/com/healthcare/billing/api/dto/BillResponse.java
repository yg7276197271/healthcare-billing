package com.healthcare.billing.api.dto;

import com.healthcare.billing.domain.model.Bill;
import com.healthcare.billing.service.BillingResult;

import java.math.BigDecimal;

public record BillResponse(String appointmentId,
                           int patientAge,
                           int doctorExperienceYears,
                           int priorCompletedVisits,
                           BigDecimal consultationFee,
                           int discountPercent,
                           BigDecimal discountAmount,
                           BigDecimal taxableAmount,
                           BigDecimal gstPercent,
                           BigDecimal gstAmount,
                           BigDecimal totalAmount,
                           BigDecimal insuranceAmount,
                           BigDecimal copayAmount) {

    public static BillResponse from(BillingResult result) {
        Bill bill = result.bill();
        return new BillResponse(
                result.appointmentId(),
                result.patientAge(),
                result.doctorExperienceYears(),
                result.priorCompletedVisits(),
                bill.consultationFee(),
                bill.discountPercent(),
                bill.discountAmount(),
                bill.taxableAmount(),
                bill.gstPercent(),
                bill.gstAmount(),
                bill.totalAmount(),
                bill.insuranceAmount(),
                bill.copayAmount());
    }
}
