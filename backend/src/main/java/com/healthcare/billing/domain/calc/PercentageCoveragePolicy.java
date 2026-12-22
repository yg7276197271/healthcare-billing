package com.healthcare.billing.domain.calc;

import java.math.BigDecimal;

/**
 * Insurance pays a fixed percentage (90% in this assignment), the patient pays the rest.
 */
public class PercentageCoveragePolicy implements CoveragePolicy {

    private final BigDecimal insurancePercent;

    public PercentageCoveragePolicy(BigDecimal insurancePercent) {
        this.insurancePercent = insurancePercent;
    }

    @Override
    public Split split(BigDecimal total) {
        BigDecimal insurance = Money.percentOf(total, insurancePercent);
        // Copay is the remainder, so the two parts always add up to the total.
        BigDecimal copay = total.subtract(insurance);
        return new Split(insurance, copay);
    }
}
