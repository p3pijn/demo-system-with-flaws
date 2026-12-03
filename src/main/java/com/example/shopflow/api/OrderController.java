package com.example.shopflow.api;

import com.example.shopflow.dto.OrderDto;
import com.example.shopflow.dto.OrderRequest;
import com.example.shopflow.dto.PaymentDto;
import com.example.shopflow.dto.ShipmentDto;
import com.example.shopflow.service.OrderService;
import com.example.shopflow.service.PaymentService;
import com.example.shopflow.service.ShipmentService;
import com.example.shopflow.util.DateUtils;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiConstants.API_PREFIX + "/orders")
public class OrderController {

    private final OrderService orderService;
    private final ShipmentService shipmentService;
    private final PaymentService paymentService;

    public OrderController(OrderService orderService, ShipmentService shipmentService,
                           PaymentService paymentService) {
        this.orderService = orderService;
        this.shipmentService = shipmentService;
        this.paymentService = paymentService;
    }

    @PostMapping
    public OrderDto create(@RequestBody OrderRequest request) {
        return orderService.create(request);
    }

    @GetMapping
    public List<OrderDto> list(@RequestParam(required = false) String from,
                               @RequestParam(required = false) String to,
                               @RequestParam(required = false) Integer page,
                               @RequestParam(required = false) Integer size) {
        LocalDate start = DateUtils.parseOrDefault(from, null);
        LocalDate end = DateUtils.parseOrDefault(to, null);
        return orderService.list(start, end, page, size);
    }

    @GetMapping("/{id}")
    public OrderDto get(@PathVariable Long id) {
        return orderService.get(id);
    }

    @PostMapping("/{id}/pay")
    public OrderDto pay(@PathVariable Long id) {
        return orderService.pay(id);
    }

    @PostMapping("/{id}/shipments")
    public ShipmentDto ship(@PathVariable Long id, @RequestBody ShipmentDto body) {
        return shipmentService.createShipment(id, body.getStreet(), body.getZip(), body.getCity(),
                body.getCountry(), body.getWeightKg(), body.isExpress());
    }

    @PostMapping("/{id}/payments")
    public PaymentDto charge(@PathVariable Long id, @RequestParam BigDecimal amount, @RequestParam String method) {
        return paymentService.charge(id, amount, method);
    }
}
