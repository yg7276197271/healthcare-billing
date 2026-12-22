package com.healthcare.billing.api.dto;

import java.math.BigDecimal;

/** One row of the fee table, used to fill the specialty dropdown. */
public record SpecialtyFees(String specialty,
                            BigDecimal under20Years,
                            BigDecimal from20To29Years,
                            BigDecimal from30Years) {
}
