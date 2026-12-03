package com.example.shopflow.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.shopflow.dto.PaymentDto;
import java.math.BigDecimal;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class PaymentServiceTest {

    @Autowired
    private PaymentService paymentService;

    @Test
    void chargeCapturesPayment() {
        PaymentDto payment = paymentService.charge(1L, new BigDecimal("34.99"), "CARD");
        assertThat(payment.getId()).isNotNull();
        assertThat(payment.getStatus()).isEqualTo("CAPTURED");
        assertThat(payment.getReference()).isNotBlank();
    }
}
