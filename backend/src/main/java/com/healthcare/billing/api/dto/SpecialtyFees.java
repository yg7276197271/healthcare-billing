package com.healthcare.billing.api.dto;

import java.math.BigDecimal;

public record SpecialtyFees(String specialty,
                            BigDecimal under20Years,
                            BigDecimal from20To29Years,
                            BigDecimal from30Years) {
}
