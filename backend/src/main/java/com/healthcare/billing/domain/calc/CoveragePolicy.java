package com.healthcare.billing.domain.calc;

import java.math.BigDecimal;

public interface CoveragePolicy {

    Split split(BigDecimal total);

    record Split(BigDecimal insuranceAmount, BigDecimal copayAmount) {
    }
}
