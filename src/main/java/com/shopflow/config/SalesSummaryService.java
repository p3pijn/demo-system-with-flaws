package com.shopflow.config;

import com.shopflow.domain.CustomerTier;
import com.shopflow.domain.Order;
import com.shopflow.service.TaxService;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.Collections;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class SalesSummaryService {

    private static final String DEFAULT_COUNTRY = "NL";
    private static final String DEFAULT_CATEGORY = "GENERAL";
    private static final ZoneId BUSINESS_ZONE = ZoneId.of("Europe/Amsterdam");

    private final TaxService taxService;
    private final Map<LocalDate, BigDecimal> dailyRevenue = new ConcurrentHashMap<>();

    public SalesSummaryService(TaxService taxService) {
        this.taxService = taxService;
    }

    public void recordSale(Order order) {
        BigDecimal rate = taxService.determineTaxRate(DEFAULT_COUNTRY, DEFAULT_CATEGORY,
                CustomerTier.STANDARD, false, false);
        BigDecimal net = order.getTotal().divide(BigDecimal.ONE.add(rate), 2, RoundingMode.HALF_UP);
        dailyRevenue.merge(LocalDate.now(BUSINESS_ZONE), net, BigDecimal::add);
    }

    public Map<LocalDate, BigDecimal> getSummary() {
        return Collections.unmodifiableMap(new HashMap<>(dailyRevenue));
    }
}
