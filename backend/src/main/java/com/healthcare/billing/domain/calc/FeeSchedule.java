package com.healthcare.billing.domain.calc;

import java.math.BigDecimal;
import java.util.EnumMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Consultation fee by specialty and experience band.
 * The specialties and fees are configuration (application.properties), not code.
 */
public class FeeSchedule {

    private final Map<String, Map<ExperienceBand, BigDecimal>> fees = new LinkedHashMap<>();

    /** @param feesBySpecialty one fee per experience band, in the order the bands are declared */
    public FeeSchedule(Map<String, List<BigDecimal>> feesBySpecialty) {
        if (feesBySpecialty == null || feesBySpecialty.isEmpty()) {
            throw new IllegalArgumentException("No specialty fees are configured");
        }
        feesBySpecialty.forEach((specialty, amounts) -> fees.put(specialty, row(specialty, amounts)));
    }

    public List<String> specialties() {
        return List.copyOf(fees.keySet());
    }

    public boolean supports(String specialty) {
        return fees.containsKey(specialty);
    }

    public BigDecimal feeFor(String specialty, int experienceYears) {
        return feeFor(specialty, ExperienceBand.forYears(experienceYears));
    }

    public BigDecimal feeFor(String specialty, ExperienceBand band) {
        Map<ExperienceBand, BigDecimal> row = fees.get(specialty);
        if (row == null) {
            throw new IllegalArgumentException("No fee configured for specialty " + specialty);
        }
        return row.get(band);
    }

    // A bad row stops the application at startup rather than producing a wrong bill later.
    private static Map<ExperienceBand, BigDecimal> row(String specialty, List<BigDecimal> amounts) {
        ExperienceBand[] bands = ExperienceBand.values();
        if (amounts.size() != bands.length || amounts.stream().anyMatch(amount -> amount.signum() <= 0)) {
            throw new IllegalArgumentException(
                    specialty + " needs " + bands.length + " positive fees, got " + amounts);
        }
        Map<ExperienceBand, BigDecimal> row = new EnumMap<>(ExperienceBand.class);
        for (ExperienceBand band : bands) {
            row.put(band, Money.round(amounts.get(band.ordinal())));
        }
        return row;
    }
}
