package com.healthcare.billing.domain.calc;

/**
 * Loyalty discount: n% for n earlier COMPLETE appointments, capped at a maximum (10%).
 */
public class DiscountPolicy {

    private final int maxPercent;

    public DiscountPolicy(int maxPercent) {
        this.maxPercent = maxPercent;
    }

    public int percentFor(int priorCompletedVisits) {
        if (priorCompletedVisits < 0) {
            throw new IllegalArgumentException("Visit count cannot be negative");
        }
        return Math.min(priorCompletedVisits, maxPercent);
    }
}
