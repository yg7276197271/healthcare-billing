package com.healthcare.billing.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;

/** The billing.* lines of application.properties. */
@ConfigurationProperties("billing")
public record BillingProperties(Map<String, List<BigDecimal>> fees) {
}
