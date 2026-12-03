package com.shopflow.config;

import static org.assertj.core.api.Assertions.assertThat;

import com.shopflow.domain.Order;
import com.shopflow.service.TaxService;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.ZoneId;
import org.junit.jupiter.api.Test;

class SalesSummaryServiceTest {

    @Test
    void sumsNetRevenueOfSalesOnSameDay() {
        SalesSummaryService service = new SalesSummaryService(new TaxService());
        service.recordSale(orderWithTotal("121.00"));
        service.recordSale(orderWithTotal("242.00"));
        assertThat(service.getSummary())
                .containsEntry(LocalDate.now(ZoneId.of("Europe/Amsterdam")), new BigDecimal("300.00"));
    }

    private Order orderWithTotal(String total) {
        Order order = new Order();
        order.setTotal(new BigDecimal(total));
        return order;
    }
}
