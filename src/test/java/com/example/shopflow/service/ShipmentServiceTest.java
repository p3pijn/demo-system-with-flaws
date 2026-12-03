package com.example.shopflow.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.shopflow.dto.ShipmentDto;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class ShipmentServiceTest {

    @Autowired
    private ShipmentService shipmentService;

    @Test
    void createShipmentBooksLabelAndCosts() {
        ShipmentDto shipment = shipmentService.createShipment(1L, "Main Street 1", "1000AA", "Amsterdam",
                "NL", new BigDecimal("2.5"), true);
        assertThat(shipment.getId()).isNotNull();
        assertThat(shipment.getCost()).isPositive();
        assertThat(shipment.getTrackingCode()).contains("\"status\":\"OK\"");
    }

    @Test
    void shippingCostForLightParcel() {
        BigDecimal cost = shipmentService.calculateShippingCost(BigDecimal.ONE, "NL", false, false, BigDecimal.TEN);
        assertThat(cost).isPositive();
    }
}
