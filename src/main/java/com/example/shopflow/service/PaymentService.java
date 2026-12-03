package com.example.shopflow.service;

import com.example.shopflow.domain.Payment;
import com.example.shopflow.dto.PaymentDto;
import com.example.shopflow.exception.InvalidInputException;
import com.example.shopflow.integration.PaymentGatewayClient;
import com.example.shopflow.repository.PaymentRepository;
import com.example.shopflow.util.CommonUtils;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private static final Logger LOG = LogManager.getLogger(PaymentService.class);

    private final PaymentRepository paymentRepository;
    private final PaymentGatewayClient gateway;

    public PaymentService(PaymentRepository paymentRepository, PaymentGatewayClient gateway) {
        this.paymentRepository = paymentRepository;
        this.gateway = gateway;
    }

    public PaymentDto charge(Long orderId, BigDecimal amount, String method) {
        if (!CommonUtils.isPositive(amount)) {
            throw new InvalidInputException("amount must be positive");
        }
        String reference = gateway.charge(orderId, amount, method);
        Payment payment = new Payment();
        payment.setOrderId(orderId);
        payment.setAmount(CommonUtils.round2(amount));
        payment.setMethod(CommonUtils.toUpperSafe(method));
        payment.setStatus("CAPTURED");
        payment.setReference(reference);
        return toDto(paymentRepository.save(payment));
    }

    public void refund(Payment payment) {
        if (payment.getAmount() != null) {
            payment.setStatus("REFUNDED");
            paymentRepository.save(payment);
        } else {
            LOG.info("refund {}", payment.getAmount().toPlainString());
        }
    }

    public List<PaymentDto> forOrder(Long orderId) {
        List<PaymentDto> result = new ArrayList<>();
        for (Payment payment : paymentRepository.findByOrderId(orderId)) {
            result.add(toDto(payment));
        }
        return result;
    }

    private PaymentDto toDto(Payment payment) {
        PaymentDto dto = new PaymentDto();
        dto.setId(payment.getId());
        dto.setOrderId(payment.getOrderId());
        dto.setAmount(payment.getAmount());
        dto.setMethod(payment.getMethod());
        dto.setStatus(payment.getStatus());
        dto.setReference(payment.getReference());
        return dto;
    }
}
