package com.healthcare.billing.domain.calc;

import java.math.BigDecimal;

public class PercentageCoveragePolicy implements CoveragePolicy {

    private final BigDecimal insurancePercent;

    public PercentageCoveragePolicy(BigDecimal insurancePercent) {
        this.insurancePercent = insurancePercent;
    }

    @Override
    public Split split(BigDecimal total) {
        BigDecimal insurance = Money.percentOf(total, insurancePercent);
        BigDecimal copay = total.subtract(insurance);
        return new Split(insurance, copay);
    }
}
