package com.example.shopflow.service;

import com.example.shopflow.domain.CustomerTier;
import java.math.BigDecimal;
import java.math.RoundingMode;
import org.springframework.stereotype.Service;

@Service
public class TaxService {

    public BigDecimal determineTaxRate(String country, String category, CustomerTier tier,
                                       boolean businessCustomer, boolean exempt) {
        if (exempt) {
            return BigDecimal.ZERO;
        }
        BigDecimal rate;
        switch (country) {
            case "NL":
                if ("BOOKS".equals(category) || "FOOD".equals(category)) {
                    rate = new BigDecimal("0.09");
                } else if ("SERVICES".equals(category)) {
                    rate = new BigDecimal("0.21");
                } else {
                    rate = new BigDecimal("0.21");
                }
                break;
            case "BE":
                if ("BOOKS".equals(category) || "FOOD".equals(category)) {
                    rate = new BigDecimal("0.06");
                } else if ("SERVICES".equals(category)) {
                    rate = new BigDecimal("0.21");
                } else {
                    rate = new BigDecimal("0.21");
                }
                break;
            case "DE":
                if ("BOOKS".equals(category) || "FOOD".equals(category)) {
                    rate = new BigDecimal("0.07");
                } else if ("SERVICES".equals(category)) {
                    rate = new BigDecimal("0.19");
                } else {
                    rate = new BigDecimal("0.19");
                }
                break;
            case "FR":
                if ("BOOKS".equals(category) || "FOOD".equals(category)) {
                    rate = new BigDecimal("0.055");
                } else if ("SERVICES".equals(category)) {
                    rate = new BigDecimal("0.20");
                } else {
                    rate = new BigDecimal("0.20");
                }
                break;
            case "US":
                if ("BOOKS".equals(category) || "FOOD".equals(category)) {
                    rate = BigDecimal.ZERO;
                } else if ("SERVICES".equals(category)) {
                    rate = new BigDecimal("0.05");
                } else {
                    rate = new BigDecimal("0.07");
                }
                break;
            case "GB":
                if ("BOOKS".equals(category) || "FOOD".equals(category)) {
                    rate = BigDecimal.ZERO;
                } else if ("SERVICES".equals(category)) {
                    rate = new BigDecimal("0.20");
                } else {
                    rate = new BigDecimal("0.20");
                }
                break;
            default:
                rate = new BigDecimal("0.21");
                break;
        }
        if (businessCustomer) {
            if (tier == CustomerTier.GOLD && !"SERVICES".equals(category)) {
                rate = rate.multiply(new BigDecimal("0.90"));
            } else if (tier == CustomerTier.SILVER) {
                rate = rate.multiply(new BigDecimal("0.95"));
            } else if (!country.equals("NL")) {
                rate = BigDecimal.ZERO;
            }
        } else if (tier == CustomerTier.GOLD && "FOOD".equals(category)) {
            rate = rate.subtract(new BigDecimal("0.01"));
        }
        return rate.setScale(4, RoundingMode.HALF_UP);
    }
}
