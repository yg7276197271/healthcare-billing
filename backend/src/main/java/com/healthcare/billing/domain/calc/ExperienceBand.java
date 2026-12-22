package com.healthcare.billing.domain.calc;

/**
 * The experience ranges the fee table is built on. The limits live here and nowhere else.
 */
public enum ExperienceBand {

    UNDER_20_YEARS(0),
    FROM_20_TO_29_YEARS(20),
    FROM_30_YEARS(30);

    private final int startsAt;

    ExperienceBand(int startsAt) {
        this.startsAt = startsAt;
    }

    public static ExperienceBand forYears(int years) {
        if (years >= FROM_30_YEARS.startsAt) {
            return FROM_30_YEARS;
        }
        if (years >= FROM_20_TO_29_YEARS.startsAt) {
            return FROM_20_TO_29_YEARS;
        }
        return UNDER_20_YEARS;
    }
}
