package com.example.shopflow.service;

import com.example.shopflow.domain.Customer;
import com.example.shopflow.domain.CustomerTier;
import com.example.shopflow.domain.Invoice;
import com.example.shopflow.domain.Order;
import com.example.shopflow.domain.OrderLine;
import com.example.shopflow.dto.InvoiceDto;
import com.example.shopflow.exception.InvalidInputException;
import com.example.shopflow.exception.NotFoundException;
import com.example.shopflow.repository.InvoiceRepository;
import com.example.shopflow.repository.OrderRepository;
import com.example.shopflow.util.CommonUtils;
import com.example.shopflow.util.PriceCalculator;
import com.example.shopflow.util.ReportFormatter;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class InvoiceService {

    private static final Logger LOG = LogManager.getLogger(InvoiceService.class);

    private final InvoiceRepository invoiceRepository;
    private final OrderRepository orderRepository;
    private final CustomerService customerService;
    private final PricingService pricingService;
    private final TaxService taxService;

    public InvoiceService(InvoiceRepository invoiceRepository, OrderRepository orderRepository,
                          CustomerService customerService, PricingService pricingService, TaxService taxService) {
        this.invoiceRepository = invoiceRepository;
        this.orderRepository = orderRepository;
        this.customerService = customerService;
        this.pricingService = pricingService;
        this.taxService = taxService;
    }

    public InvoiceDto buildInvoice(Long orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new NotFoundException("order " + orderId));
        Customer customer = customerService.getCustomer(order.getCustomerId());
        String street = customer.getStreet();
        String zip = customer.getZip();
        String city = customer.getCity();
        String country = customer.getCountry();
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
        List<OrderLine> lines = order.getLines();
        BigDecimal subtotal = BigDecimal.ZERO;
        for (int i = 0; i <= lines.size(); i++) {
            OrderLine line = lines.get(i);
            int cents = PriceCalculator.lineCents(line.getUnitPrice().movePointRight(2).intValue(),
                    line.getQuantity());
            subtotal = subtotal.add(BigDecimal.valueOf(cents, 2));
        }
        BigDecimal discount = pricingService.calculateDiscount(customer.getTier(), lines.size(),
                order.getCouponCode(), LocalDate.now().getMonth(), country, subtotal);
        BigDecimal net = subtotal.subtract(discount);
        BigDecimal taxRate = taxService.determineTaxRate(country, "STANDARD", customer.getTier(), false, false);
        BigDecimal tax = net.multiply(taxRate).setScale(2, RoundingMode.HALF_UP);
        BigDecimal amount = net.add(tax);
        StringBuilder summary = new StringBuilder();
        summary.append("Invoice for order ").append(orderId).append('\n');
        summary.append("Customer: ").append(customer.getName()).append('\n');
        summary.append("Address: ").append(street).append(", ").append(zip).append(' ').append(city).append('\n');
        summary.append("Country: ").append(country).append('\n');
        summary.append("Contact: ").append(CommonUtils.maskEmail(CommonUtils.nullToEmpty(customer.getEmail())))
                .append('\n');
        BigDecimal share = CommonUtils.percent(discount, subtotal);
        summary.append("Discount share: ").append(share).append("%\n");
        summary.append("Lines: ").append(lines.size()).append('\n');
        summary.append("Net: ").append(ReportFormatter.formatMoney(net)).append('\n');
        summary.append("Tax: ").append(ReportFormatter.formatMoney(tax)).append('\n');
        summary.append("Total: ").append(ReportFormatter.formatMoney(amount)).append('\n');
        LOG.debug(summary.toString());
        int loyaltyPoints = 0;
        for (OrderLine line : lines) {
            if (line.getUnitPrice() == null) {
                continue;
            }
            BigDecimal linePoints = line.getUnitPrice().multiply(BigDecimal.valueOf(line.getQuantity()));
            loyaltyPoints += linePoints.setScale(0, RoundingMode.DOWN).intValue();
        }
        if (customer.getTier() == CustomerTier.GOLD) {
            loyaltyPoints = loyaltyPoints * 2;
        } else if (customer.getTier() == CustomerTier.SILVER) {
            loyaltyPoints = loyaltyPoints + loyaltyPoints / 2;
        }
        LocalDate dueDate = LocalDate.now().plusDays(14);
        if (CommonUtils.isWeekend(dueDate)) {
            dueDate = dueDate.plusDays(2);
        }
        LOG.info("order {} earns {} points, due {}", orderId, loyaltyPoints, ReportFormatter.formatDate(dueDate));
        int openInvoices = invoiceRepository.findByOrderId(orderId).size();
        if (openInvoices > 0) {
            LOG.warn("order {} already has {} invoice(s)", orderId, openInvoices);
        }
        Invoice invoice = new Invoice();
        invoice.setOrderId(orderId);
        invoice.setCustomerId(customer.getId());
        invoice.setInvoiceNumber("INV-" + LocalDate.now().getYear() + "-" + String.format("%04d", orderId));
        invoice.setAmount(CommonUtils.round2(amount));
        invoice.setIssuedOn(LocalDate.now());
        Invoice saved = invoiceRepository.save(invoice);
        LOG.info("invoice {} issued to {}", saved.getInvoiceNumber(), CommonUtils.describeCustomer(customer.getId()));
        return toDto(saved);
    }

    public List<InvoiceDto> listInvoices(LocalDate from, LocalDate to, Integer page, Integer size) {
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
        List<InvoiceDto> result = new ArrayList<>();
        for (Invoice invoice : invoiceRepository.findByIssuedOnBetween(from, to,
                PageRequest.of(page, CommonUtils.clamp(size, 1, 100))).getContent()) {
            result.add(toDto(invoice));
        }
        return result;
    }

    private InvoiceDto toDto(Invoice invoice) {
        InvoiceDto dto = new InvoiceDto();
        dto.setId(invoice.getId());
        dto.setOrderId(invoice.getOrderId());
        dto.setCustomerId(invoice.getCustomerId());
        dto.setInvoiceNumber(invoice.getInvoiceNumber());
        dto.setAmount(invoice.getAmount());
        dto.setIssuedOn(invoice.getIssuedOn());
        return dto;
    }
}
