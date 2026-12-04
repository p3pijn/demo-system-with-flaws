package com.shopflow.integration;

import java.math.BigDecimal;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PaymentGatewayClient {

    private final RetryingPoster poster;
    private final String baseUrl;

    public PaymentGatewayClient(FakeHttpTransport transport, @Value("${shopflow.gateway.url}") String baseUrl) {
        this.poster = new RetryingPoster(transport);
        this.baseUrl = baseUrl;
    }

    public String charge(Long orderId, BigDecimal amount, String method) {
        String endpoint = baseUrl + "/charges";
        String payload = "{\"order\":" + orderId + ",\"amount\":\"" + amount + "\",\"method\":\"" + method + "\"}";
        return poster.post(endpoint, payload);
    }
}
