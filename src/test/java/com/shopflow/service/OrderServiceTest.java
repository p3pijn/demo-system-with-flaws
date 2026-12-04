package com.shopflow.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.shopflow.config.SalesSummaryService;
import com.shopflow.dto.OrderDto;
import com.shopflow.dto.OrderRequest;
import com.shopflow.domain.OrderStatus;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.HashMap;
import java.util.Map;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class OrderServiceTest {

    @Autowired
    private OrderService orderService;

    @Autowired
    private SalesSummaryService salesSummaryService;

    @Test
    void createOrderPricesLines() {
        Map<Long, Integer> items = new HashMap<>();
        items.put(1L, 2);
        items.put(3L, 1);
        OrderRequest request = new OrderRequest();
        request.setCustomerId(1L);
        request.setItems(items);
        OrderDto created = orderService.create(request);
        assertThat(created.getId()).isNotNull();
        assertThat(created.getLineCount()).isEqualTo(2);
        assertThat(created.getTotal()).isPositive();
    }

    @Test
    void payMovesNewOrderToPaid() {
        Map<Long, Integer> items = new HashMap<>();
        items.put(2L, 1);
        OrderRequest request = new OrderRequest();
        request.setCustomerId(3L);
        request.setItems(items);
        OrderDto created = orderService.create(request);
        assertThat(orderService.pay(created.getId()).getStatus()).isEqualTo(OrderStatus.PAID.name());
    }

    @Test
    void markCompletedRecordsSaleInSummary() {
        Map<Long, Integer> items = new HashMap<>();
        items.put(2L, 1);
        OrderRequest request = new OrderRequest();
        request.setCustomerId(3L);
        request.setItems(items);
        OrderDto created = orderService.create(request);
        OrderDto completed = orderService.markCompleted(created.getId());
        assertThat(completed.getStatus()).isEqualTo(OrderStatus.DELIVERED.name());
        assertThat(salesSummaryService.getSummary())
                .containsKey(LocalDate.now(ZoneId.of("Europe/Amsterdam")));
    }

    @Test
    void listUsesExplicitRange() {
        assertThat(orderService.list(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), 0, 10))
                .hasSizeGreaterThanOrEqualTo(2);
    }

    @Test
    void listFallsBackToDefaults() {
        assertThat(orderService.list(null, null, null, null)).isNotNull();
    }
}
