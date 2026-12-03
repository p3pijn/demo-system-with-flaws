package com.example.shopflow.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.shopflow.domain.CustomerTier;
import java.math.BigDecimal;
import java.time.Month;
import org.junit.jupiter.api.Test;

class PricingServiceTest {

    private final PricingService pricingService = new PricingService();

    @Test
    void clearanceItemsGetTwentyPercentOff() {
        assertThat(pricingService.applyDiscount(new BigDecimal("10.00"), "CLEARANCE"))
                .isEqualByComparingTo("8.00");
    }

    @Test
    void goldCustomerGetsTenPercentOnSubtotal() {
        assertThat(pricingService.calculateDiscount(CustomerTier.GOLD, 2, null, Month.MARCH, "NL",
                new BigDecimal("100.00"))).isEqualByComparingTo("10.00");
    }
}
