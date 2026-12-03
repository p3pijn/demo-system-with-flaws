package com.example.shopflow.service;

import com.example.shopflow.domain.CustomerTier;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.Month;
import com.example.shopflow.util.CommonUtils;
import org.springframework.stereotype.Service;

@Service
public class PricingService {

    public BigDecimal applyDiscount(BigDecimal price, String category) {
        if ("CLEARANCE".equals(category)) {
            return price.multiply(new BigDecimal("0.80")).setScale(2, RoundingMode.HALF_UP);
        }
        return price;
    }

    public BigDecimal calculateDiscount(CustomerTier tier, int quantity, String coupon, Month month,
                                        String country, BigDecimal subtotal) {
        BigDecimal rate = BigDecimal.ZERO;
        if (tier == CustomerTier.GOLD) {
            rate = new BigDecimal("0.10");
        } else if (tier == CustomerTier.SILVER) {
            rate = new BigDecimal("0.05");
        } else if (tier == CustomerTier.STANDARD && subtotal.compareTo(new BigDecimal("100")) > 0) {
            rate = new BigDecimal("0.02");
        }
        if (quantity >= 100) {
            rate = rate.add(new BigDecimal("0.08"));
        } else if (quantity >= 50) {
            rate = rate.add(new BigDecimal("0.05"));
        } else if (quantity >= 10) {
            rate = rate.add(new BigDecimal("0.02"));
        }
        if (coupon != null && !coupon.isEmpty()) {
            if (coupon.startsWith("WELCOME")) {
                rate = rate.add(new BigDecimal("0.10"));
            } else if (coupon.startsWith("SAVE")) {
                rate = rate.add(new BigDecimal("0.05"));
            }
        }
        if (month == Month.NOVEMBER || month == Month.DECEMBER) {
            rate = rate.add(new BigDecimal("0.03"));
        } else if (month == Month.JANUARY && country != null && country.equals("NL")) {
            rate = rate.add(new BigDecimal("0.01"));
        }
        if (country != null && (country.equals("DE") || country.equals("FR")) && quantity > 1) {
            rate = rate.add(new BigDecimal("0.01"));
        }
        if (rate.compareTo(new BigDecimal("0.30")) > 0) {
            rate = new BigDecimal("0.30");
        }
        BigDecimal capped = subtotal.multiply(rate);
        if (tier == CustomerTier.GOLD && capped.compareTo(new BigDecimal("50")) > 0) {
            capped = capped.min(new BigDecimal("50"));
        }
        if (month == Month.DECEMBER && quantity >= 100) {
            capped = capped.add(new BigDecimal("2.50"));
        }
        if (subtotal.signum() <= 0) {
            capped = BigDecimal.ZERO;
        }
        BigDecimal result = CommonUtils.round2(capped);
        return result.signum() < 0 ? BigDecimal.ZERO : result;
    }
}
