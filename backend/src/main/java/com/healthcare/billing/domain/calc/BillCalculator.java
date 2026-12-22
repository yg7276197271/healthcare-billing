package com.healthcare.billing.domain.calc;

import com.healthcare.billing.domain.model.Bill;
import com.healthcare.billing.domain.model.Specialty;

import java.math.BigDecimal;

/**
 * Puts the billing rules in order:
 * fee -> discount -> tax on the discounted fee -> total -> insurance / co-pay.
 * Pure logic: no database, no clock, no framework.
 */
public class BillCalculator {

    private final FeeSchedule feeSchedule;
    private final DiscountPolicy discountPolicy;
    private final TaxPolicy taxPolicy;
    private final CoveragePolicy coveragePolicy;

    public BillCalculator(FeeSchedule feeSchedule,
                          DiscountPolicy discountPolicy,
                          TaxPolicy taxPolicy,
                          CoveragePolicy coveragePolicy) {
        this.feeSchedule = feeSchedule;
        this.discountPolicy = discountPolicy;
        this.taxPolicy = taxPolicy;
        this.coveragePolicy = coveragePolicy;
    }

    public Bill calculate(Specialty specialty, int doctorExperienceYears, int priorCompletedVisits) {
        BigDecimal fee = feeSchedule.feeFor(specialty, doctorExperienceYears);

        int discountPercent = discountPolicy.percentFor(priorCompletedVisits);
        BigDecimal discount = Money.percentOf(fee, BigDecimal.valueOf(discountPercent));
        BigDecimal taxable = fee.subtract(discount);

        BigDecimal gst = taxPolicy.taxOn(taxable);
        BigDecimal total = taxable.add(gst);

        CoveragePolicy.Split split = coveragePolicy.split(total);

        return new Bill(fee, discountPercent, discount, taxable,
                taxPolicy.ratePercent(), gst, total,
                split.insuranceAmount(), split.copayAmount());
    }
}
