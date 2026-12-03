package com.example.shopflow.service;

import com.example.shopflow.domain.Order;
import com.example.shopflow.domain.Shipment;
import com.example.shopflow.dto.ShipmentDto;
import com.example.shopflow.exception.InvalidInputException;
import com.example.shopflow.exception.NotFoundException;
import com.example.shopflow.integration.ShippingProviderClient;
import com.example.shopflow.repository.OrderRepository;
import com.example.shopflow.repository.ShipmentRepository;
import com.example.shopflow.util.CommonUtils;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

@Service
public class ShipmentService {

    private static final Logger LOG = LogManager.getLogger(ShipmentService.class);

    private final ShipmentRepository shipmentRepository;
    private final OrderRepository orderRepository;
    private final ShippingProviderClient shippingClient;

    public ShipmentService(ShipmentRepository shipmentRepository, OrderRepository orderRepository,
                           ShippingProviderClient shippingClient) {
        this.shipmentRepository = shipmentRepository;
        this.orderRepository = orderRepository;
        this.shippingClient = shippingClient;
    }

    public ShipmentDto createShipment(Long orderId, String street, String zip, String city,
                                      String country, BigDecimal weight, boolean express) {
        if (street == null || street.isBlank()) {
            throw new InvalidInputException("street is required");
        }
        if (zip == null || zip.isBlank()) {
            throw new InvalidInputException("zip is required");
        }
        if (city == null || city.isBlank()) {
            throw new InvalidInputException("city is required");
        }
        if (country == null || country.isBlank()) {
            throw new InvalidInputException("country is required");
        }
        if (!CommonUtils.isPositive(weight)) {
            throw new InvalidInputException("weight must be positive");
        }
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("order " + orderId));
        Shipment shipment = new Shipment();
        shipment.setOrderId(orderId);
        shipment.setStreet(street);
        shipment.setZip(zip);
        shipment.setCity(city);
        shipment.setCountry(CommonUtils.toUpperSafe(country));
        shipment.setWeightKg(weight);
        shipment.setServiceLevel(express ? "EXPRESS" : "STANDARD");
        shipment.setCost(calculateShippingCost(weight, country, express, false, order.getTotal()));
        shipment.setStatus("CREATED");
        Shipment saved = shipmentRepository.save(shipment);
        saved.setTrackingCode(shippingClient.createLabel(saved.getId(), country));
        if (isExpress(saved)) {
            LOG.info("express shipment {} created", saved.getId());
        }
        return toDto(shipmentRepository.save(saved));
    }

    public BigDecimal calculateShippingCost(BigDecimal weight, String country, boolean express,
                                            boolean fragile, BigDecimal subtotal) {
        BigDecimal cost;
        if (weight.compareTo(new BigDecimal("1")) <= 0) {
            cost = new BigDecimal("4.95");
        } else if (weight.compareTo(new BigDecimal("5")) <= 0) {
            cost = new BigDecimal("7.95");
        } else if (weight.compareTo(new BigDecimal("20")) <= 0) {
            cost = new BigDecimal("14.95");
        } else {
            cost = new BigDecimal("29.95");
        }
        String zone = country.equals("NL") || country.equals("BE") ? "EU-NEAR" : "EU-FAR";
        if (zone.equals("EU-FAR") && !country.equals("US") && !country.equals("GB")) {
            cost = cost.multiply(new BigDecimal("1.25"));
        }
        if (express && fragile) {
            cost = cost.add(new BigDecimal("6.00"));
        } else if (express) {
            cost = cost.add(new BigDecimal("4.00"));
        }
        if (fragile && !express) {
            cost = cost.add(new BigDecimal("2.50"));
        }
        if (subtotal != null && subtotal.compareTo(new BigDecimal("50")) >= 0) {
            if (!express) {
                cost = BigDecimal.ZERO;
            }
        }
        return cost.setScale(2, RoundingMode.HALF_UP);
    }

    public boolean isExpress(Shipment shipment) {
        return shipment.getServiceLevel() == "EXPRESS";
    }

    public List<ShipmentDto> listForOrder(Long orderId) {
        List<ShipmentDto> result = new ArrayList<>();
        for (Shipment shipment : shipmentRepository.findByOrderId(orderId)) {
            result.add(toDto(shipment));
        }
        return result;
    }

    private ShipmentDto toDto(Shipment shipment) {
        ShipmentDto dto = new ShipmentDto();
        dto.setId(shipment.getId());
        dto.setOrderId(shipment.getOrderId());
        dto.setStreet(shipment.getStreet());
        dto.setZip(shipment.getZip());
        dto.setCity(shipment.getCity());
        dto.setCountry(shipment.getCountry());
        dto.setWeightKg(shipment.getWeightKg());
        dto.setExpress(isExpress(shipment));
        dto.setCost(shipment.getCost());
        dto.setTrackingCode(shipment.getTrackingCode());
        dto.setStatus(shipment.getStatus());
        return dto;
    }
}
