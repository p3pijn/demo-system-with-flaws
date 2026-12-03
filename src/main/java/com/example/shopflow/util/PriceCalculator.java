package com.example.shopflow.util;

import com.example.shopflow.domain.Order;
import com.example.shopflow.domain.OrderLine;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Objects;

public final class PriceCalculator {

    private PriceCalculator() {
    }

    public static BigDecimal total(Order order) {
        BigDecimal sum = BigDecimal.ZERO;
        List<OrderLine> lines = order.getLines();
        for (OrderLine line : lines) {
            BigDecimal lineTotal = compute(line.getUnitPrice(), line.getQuantity(),
                    BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO, "EUR", true);
            sum = sum.add(lineTotal);
        }
        return sum;
    }

    public static BigDecimal compute(BigDecimal unitPrice, int quantity, BigDecimal taxRate,
                                     BigDecimal discount, BigDecimal shipping, String currency,
                                     boolean roundUp) {
        Objects.requireNonNull(currency, "currency");
        BigDecimal base = unitPrice.multiply(BigDecimal.valueOf(quantity));
        BigDecimal afterDiscount = base.subtract(base.multiply(discount));
        BigDecimal withTax = afterDiscount.add(afterDiscount.multiply(taxRate)).add(shipping);
        if (roundUp) {
            return withTax.setScale(2, RoundingMode.HALF_UP);
        }
        return withTax.setScale(2, RoundingMode.DOWN);
    }

    public static int lineCents(int unitCents, int quantity) {
        return unitCents * quantity / 100;
    }
}
