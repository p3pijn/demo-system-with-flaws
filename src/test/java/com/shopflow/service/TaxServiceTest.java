package com.shopflow.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.shopflow.domain.CustomerTier;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class TaxServiceTest {

    private final TaxService taxService = new TaxService();

    @Test
    void dutchStandardRateApplies() {
        assertThat(taxService.determineTaxRate("NL", "STANDARD", CustomerTier.STANDARD, false, false))
                .isEqualByComparingTo(new BigDecimal("0.21"));
    }

    @Test
    void exemptCustomersPayNoTax() {
        assertThat(taxService.determineTaxRate("NL", "STANDARD", CustomerTier.STANDARD, false, true))
                .isEqualByComparingTo(BigDecimal.ZERO);
    }
}
