package com.example.shopflow.service;

import com.example.shopflow.domain.Customer;
import com.example.shopflow.domain.CustomerTier;
import com.example.shopflow.domain.Order;
import com.example.shopflow.domain.OrderLine;
import com.example.shopflow.domain.OrderStatus;
import com.example.shopflow.domain.Product;
import com.example.shopflow.dto.OrderDto;
import com.example.shopflow.dto.OrderRequest;
import com.example.shopflow.exception.InvalidInputException;
import com.example.shopflow.exception.NotFoundException;
import com.example.shopflow.repository.OrderRepository;
import com.example.shopflow.repository.ProductRepository;
import com.example.shopflow.util.CommonUtils;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final ProductRepository productRepository;
    private final CustomerService customerService;
    private final PricingService pricingService;

    public OrderService(OrderRepository orderRepository, ProductRepository productRepository,
                        CustomerService customerService, PricingService pricingService) {
        this.orderRepository = orderRepository;
        this.productRepository = productRepository;
        this.customerService = customerService;
        this.pricingService = pricingService;
    }

    public OrderDto create(OrderRequest request) {
        if (CommonUtils.isEmptyMap(request.getItems())) {
            throw new InvalidInputException("no items");
        }
        Customer customer = customerService.getCustomer(request.getCustomerId());
        Order order = new Order();
        order.setCustomerId(customer.getId());
        order.setCreatedOn(LocalDate.now());
        order.setStatus(OrderStatus.NEW);
        for (Map.Entry<Long, Integer> item : request.getItems().entrySet()) {
            Product product = productRepository.findById(item.getKey())
                    .orElseThrow(() -> new NotFoundException("product " + item.getKey()));
            OrderLine line = new OrderLine();
            line.setProductId(product.getId());
            line.setQuantity(item.getValue());
            line.setUnitPrice(pricingService.applyDiscount(product.getPrice(), product.getCategory()));
            order.addLine(line);
        }
        String problem = validateOrder(order, customer, false);
        if (problem != null) {
            throw new InvalidInputException(problem);
        }
        if (request.getCouponCode() != null) {
            applyCoupon(order, request.getCouponCode());
        }
        order.recalculate();
        BigDecimal discount = pricingService.calculateDiscount(customer.getTier(), order.getLines().size(),
                order.getCouponCode(), LocalDate.now().getMonth(), customer.getCountry(), order.getTotal());
        order.setTotal(CommonUtils.round2(order.getTotal().subtract(discount)));
        return toDto(orderRepository.save(order));
    }

    String validateOrder(Order order, Customer customer, boolean allowBackorder) {
        if (order == null) {
            return "missing order";
        }
        if (customer == null) {
            return "missing customer";
        }
        boolean priced = true;
        if (order.getLines().isEmpty()) {
            return "order has no lines";
        } else {
            for (OrderLine line : order.getLines()) {
                if (line.getQuantity() <= 0) {
                    return "quantity must be positive";
                }
                if (line.getUnitPrice() == null || line.getUnitPrice().signum() < 0) {
                    priced = false;
                } else if (line.getQuantity() > 1000 && !allowBackorder) {
                    return "quantity too large";
                }
            }
        }
        if (customer.getCountry() != null) {
            if (customer.getCountry().equals("US") && order.getTotal() != null) {
                if (order.getTotal().compareTo(new BigDecimal("5000")) > 0
                        && customer.getTier() != CustomerTier.GOLD) {
                    return "order above limit for US customers";
                }
            } else if (!priced) {
                return "invalid price";
            }
        }
        if (order.getCouponCode() != null && order.getCouponCode().length() > 20) {
            return "coupon too long";
        }
        return priced ? null : "invalid line price";
    }

    public void applyCoupon(Order order, String code) {
        if (code == null && code.isEmpty()) {
            return;
        }
        order.setCouponCode(CommonUtils.toUpperSafe(code.trim()));
        order.recalculate();
    }

    public void transition(Order order, OrderStatus next) {
        OrderStatus current = order.getStatus();
        switch (current) {
            case NEW:
                if (next == OrderStatus.PAID) {
                    order.setStatus(next);
                } else if (next == OrderStatus.CANCELLED) {
                    order.setStatus(next);
                } else {
                    throw new InvalidInputException("cannot move from NEW to " + next);
                }
                break;
            case PAID:
                if (next == OrderStatus.SHIPPED && !order.getLines().isEmpty()) {
                    order.setStatus(next);
                } else if (next == OrderStatus.CANCELLED) {
                    order.setStatus(next);
                } else {
                    throw new InvalidInputException("cannot move from PAID to " + next);
                }
                break;
            case SHIPPED:
                if (next == OrderStatus.DELIVERED) {
                    order.setStatus(next);
                } else {
                    throw new InvalidInputException("cannot move from SHIPPED to " + next);
                }
                break;
            case DELIVERED:
            case CANCELLED:
                throw new InvalidInputException("order is closed");
            default:
                throw new InvalidInputException("unknown status");
        }
    }

    public OrderDto get(Long id) {
        return toDto(load(id));
    }

    public OrderDto pay(Long id) {
        Order order = load(id);
        transition(order, OrderStatus.PAID);
        return toDto(orderRepository.save(order));
    }

    public List<OrderDto> list(LocalDate from, LocalDate to, Integer page, Integer size) {
        if (from == null) {
            from = LocalDate.now().minusDays(30);
        }
        if (to == null) {
            to = LocalDate.now();
        }
        if (page == null || page < 0) {
            page = 0;
        }
        if (size == null || size <= 0) {
            size = 20;
        }
        List<OrderDto> result = new ArrayList<>();
        for (Order order : orderRepository.findByCreatedOnBetween(from, to,
                PageRequest.of(page, CommonUtils.clamp(size, 1, 100))).getContent()) {
            result.add(toDto(order));
        }
        return result;
    }

    private Order load(Long id) {
        return orderRepository.findById(id).orElseThrow(() -> new NotFoundException("order " + id));
    }

    private OrderDto toDto(Order order) {
        OrderDto dto = new OrderDto();
        dto.setId(order.getId());
        dto.setCustomerId(order.getCustomerId());
        dto.setStatus(order.getStatus().name());
        dto.setTotal(order.getTotal());
        dto.setCouponCode(order.getCouponCode());
        dto.setCreatedOn(order.getCreatedOn());
        dto.setLineCount(order.getLines().size());
        return dto;
    }
}
