package com.yogesh.billing.domain.calc;

import com.yogesh.billing.domain.model.Specialty;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.Map;

/**
 * Consultation fee by specialty and years of experience.
 * Bands: under 20 years, 20 to 29 years, 30 years and above.
 * Adding a specialty is just a new row in standard().
 */
public class FeeSchedule {

    private static final int MID_BAND_STARTS_AT = 20;
    private static final int TOP_BAND_STARTS_AT = 30;

    private final Map<Specialty, BigDecimal[]> fees;

    public FeeSchedule(Map<Specialty, BigDecimal[]> fees) {
        this.fees = new EnumMap<>(Specialty.class);
        this.fees.putAll(fees);
    }

    public static FeeSchedule standard() {
        Map<Specialty, BigDecimal[]> fees = new EnumMap<>(Specialty.class);
        fees.put(Specialty.ORTHO, row("800", "1000", "1500"));
        fees.put(Specialty.CARDIO, row("1000", "1500", "2000"));
        // not in the brief, assumed
        fees.put(Specialty.NEURO, row("900", "1200", "1700"));
        fees.put(Specialty.PEDIATRICS, row("500", "700", "900"));
        return new FeeSchedule(fees);
    }

    public BigDecimal feeFor(Specialty specialty, int experienceYears) {
        BigDecimal[] row = fees.get(specialty);
        if (row == null) {
            throw new IllegalArgumentException("No fee configured for specialty " + specialty);
        }
        return row[bandFor(experienceYears)];
    }

    public Map<Specialty, BigDecimal[]> all() {
        return Map.copyOf(fees);
    }

    private int bandFor(int experienceYears) {
        if (experienceYears >= TOP_BAND_STARTS_AT) {
            return 2;
        }
        if (experienceYears >= MID_BAND_STARTS_AT) {
            return 1;
        }
        return 0;
    }

    private static BigDecimal[] row(String low, String mid, String top) {
        return new BigDecimal[]{Money.of(low), Money.of(mid), Money.of(top)};
    }
}
