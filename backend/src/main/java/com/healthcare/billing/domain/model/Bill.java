package com.healthcare.billing.domain.model;

import java.math.BigDecimal;

/**
 * Result of a billing calculation. Every amount has 2 decimal places.
 * insuranceAmount + copayAmount always equals totalAmount.
 */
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
