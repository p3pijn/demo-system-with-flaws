package com.example.shopflow.util;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.shopflow.domain.Order;
import com.example.shopflow.domain.OrderLine;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class PriceCalculatorTest {

    @Test
    void computeMultipliesUnitPriceByQuantity() {
        BigDecimal total = PriceCalculator.compute(new BigDecimal("12.50"), 2, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, "EUR", true);
        assertThat(total).isEqualByComparingTo("25.00");
    }

    @Test
    void orderTotalSumsLines() {
        Order order = new Order();
        order.addLine(line(new BigDecimal("12.50"), 2));
        order.addLine(line(new BigDecimal("9.99"), 1));
        order.recalculate();
        assertThat(order.getTotal()).isEqualByComparingTo("34.99");
    }

    private OrderLine line(BigDecimal unitPrice, int quantity) {
        OrderLine line = new OrderLine();
        line.setUnitPrice(unitPrice);
        line.setQuantity(quantity);
        return line;
    }
}
