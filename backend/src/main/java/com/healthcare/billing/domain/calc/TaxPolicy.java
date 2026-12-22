package com.healthcare.billing.domain.calc;

import java.math.BigDecimal;

/**
 * Flat tax (GST) applied on the amount it is given.
 */
public class TaxPolicy {

    private final BigDecimal ratePercent;

    public TaxPolicy(BigDecimal ratePercent) {
        this.ratePercent = ratePercent;
    }

    public BigDecimal taxOn(BigDecimal amount) {
        return Money.percentOf(amount, ratePercent);
    }

    public BigDecimal ratePercent() {
        return ratePercent;
    }
}
