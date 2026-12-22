package com.healthcare.billing.domain.model;

import java.math.BigDecimal;

public record Bill(BigDecimal consultationFee,
                   int discountPercent,
                   BigDecimal discountAmount,
                   BigDecimal taxableAmount,
                   BigDecimal gstPercent,
                   BigDecimal gstAmount,
                   BigDecimal totalAmount,
                   BigDecimal insuranceAmount,
                   BigDecimal copayAmount) {
}
