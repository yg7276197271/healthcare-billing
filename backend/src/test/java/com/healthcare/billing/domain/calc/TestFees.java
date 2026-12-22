package com.healthcare.billing.domain.calc;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/** The fee table from the brief, for tests that run without Spring. */
public final class TestFees {

    private TestFees() {
    }

    public static FeeSchedule standard() {
        Map<String, List<BigDecimal>> fees = new LinkedHashMap<>();
        fees.put("ORTHO", amounts("800", "1000", "1500"));
        fees.put("CARDIO", amounts("1000", "1500", "2000"));
        fees.put("NEURO", amounts("900", "1200", "1700"));
        fees.put("PEDIATRICS", amounts("500", "700", "900"));
        return new FeeSchedule(fees);
    }

    public static List<BigDecimal> amounts(String... values) {
        return Arrays.stream(values).map(BigDecimal::new).toList();
    }
}
