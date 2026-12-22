package com.healthcare.billing.config;

import com.healthcare.billing.domain.calc.BillCalculator;
import com.healthcare.billing.domain.calc.CoveragePolicy;
import com.healthcare.billing.domain.calc.DiscountPolicy;
import com.healthcare.billing.domain.calc.FeeSchedule;
import com.healthcare.billing.domain.calc.PercentageCoveragePolicy;
import com.healthcare.billing.domain.calc.TaxPolicy;
import com.healthcare.billing.domain.validation.BillingRequestValidator;
import org.springframework.boot.context.properties.EnableConfigurationProperties;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

import java.math.BigDecimal;
import java.time.Clock;

/**
 * The domain classes know nothing about Spring, so this is where they get wired together
 * and where the business numbers (12% GST, 90% insurance, 10% max discount) live.
 * The fee table is the exception: it is read from application.properties.
 */
@Configuration
@EnableConfigurationProperties(BillingProperties.class)
public class BillingConfig {

    @Bean
    public Clock clock() {
        return Clock.systemDefaultZone();
    }

    @Bean
    public FeeSchedule feeSchedule(BillingProperties properties) {
        return new FeeSchedule(properties.fees());
    }

    @Bean
    public DiscountPolicy discountPolicy() {
        return new DiscountPolicy(10);
    }

    @Bean
    public TaxPolicy taxPolicy() {
        return new TaxPolicy(new BigDecimal("12"));
    }

    @Bean
    public CoveragePolicy coveragePolicy() {
        return new PercentageCoveragePolicy(new BigDecimal("90"));
    }

    @Bean
    public BillCalculator billCalculator(FeeSchedule feeSchedule,
                                         DiscountPolicy discountPolicy,
                                         TaxPolicy taxPolicy,
                                         CoveragePolicy coveragePolicy) {
        return new BillCalculator(feeSchedule, discountPolicy, taxPolicy, coveragePolicy);
    }

    @Bean
    public BillingRequestValidator billingRequestValidator(FeeSchedule feeSchedule) {
        return new BillingRequestValidator(feeSchedule);
    }
}
