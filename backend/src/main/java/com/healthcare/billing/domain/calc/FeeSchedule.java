package com.healthcare.billing.domain.calc;

import com.healthcare.billing.domain.model.Specialty;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

/**
 * Consultation fee by specialty and experience band.
 * Adding a specialty means a new enum constant and a new row in standard().
 */
public class FeeSchedule {

    private final Map<Specialty, Map<ExperienceBand, BigDecimal>> fees;

    public FeeSchedule(Map<Specialty, Map<ExperienceBand, BigDecimal>> fees) {
        this.fees = new EnumMap<>(Specialty.class);
        this.fees.putAll(fees);
    }

    public static FeeSchedule standard() {
        Map<Specialty, Map<ExperienceBand, BigDecimal>> fees = new EnumMap<>(Specialty.class);
        fees.put(Specialty.ORTHO, row("800", "1000", "1500"));
        fees.put(Specialty.CARDIO, row("1000", "1500", "2000"));
        // not in the brief, assumed
        fees.put(Specialty.NEURO, row("900", "1200", "1700"));
        fees.put(Specialty.PEDIATRICS, row("500", "700", "900"));
        return new FeeSchedule(fees);
    }

    public BigDecimal feeFor(Specialty specialty, int experienceYears) {
        return feeFor(specialty, ExperienceBand.forYears(experienceYears));
    }

    public BigDecimal feeFor(Specialty specialty, ExperienceBand band) {
        Map<ExperienceBand, BigDecimal> row = fees.get(specialty);
        if (row == null) {
            throw new IllegalArgumentException("No fee configured for specialty " + specialty);
        }
        return row.get(band);
    }

    private static Map<ExperienceBand, BigDecimal> row(String under20, String from20To29, String from30) {
        return new EnumMap<>(Map.of(
                ExperienceBand.UNDER_20_YEARS, Money.of(under20),
                ExperienceBand.FROM_20_TO_29_YEARS, Money.of(from20To29),
                ExperienceBand.FROM_30_YEARS, Money.of(from30)));
    }
}
