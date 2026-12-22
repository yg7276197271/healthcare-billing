package com.healthcare.billing.domain.calc;

import java.math.BigDecimal;

/**
 * Decides how a total is split between the insurer and the patient.
 * An interface because this is the rule most likely to differ per insurance plan.
 */
public interface CoveragePolicy {

    Split split(BigDecimal total);

    record Split(BigDecimal insuranceAmount, BigDecimal copayAmount) {
    }
}
