package com.example.shopflow.integration;

import com.example.shopflow.exception.IntegrationException;
import java.io.IOException;
import java.math.BigDecimal;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class PaymentGatewayClient {

    private static final Logger LOG = LogManager.getLogger(PaymentGatewayClient.class);
    private static final int MAX_ATTEMPTS = 3;

    private final FakeHttpTransport transport;
    private final String baseUrl;

    public PaymentGatewayClient(FakeHttpTransport transport, @Value("${shopflow.gateway.url}") String baseUrl) {
        this.transport = transport;
        this.baseUrl = baseUrl;
    }

    public String charge(Long orderId, BigDecimal amount, String method) {
        String endpoint = baseUrl + "/charges";
        String payload = "{\"order\":" + orderId + ",\"amount\":\"" + amount + "\",\"method\":\"" + method + "\"}";
        int attempt = 0;
        String response = null;
        while (response == null && attempt < MAX_ATTEMPTS) {
            attempt++;
            try {
                response = transport.post(endpoint, payload);
                if (response == null || !response.contains("OK")) {
                    throw new IOException("unexpected reply");
                }
            } catch (IOException ex) {
                LOG.warn("attempt {} failed: {}", attempt, ex.getMessage());
                if (attempt >= MAX_ATTEMPTS) {
                    throw new IntegrationException("remote call failed", ex);
                }
                try {
                    Thread.sleep(50L * attempt);
                } catch (InterruptedException interrupted) {
                    Thread.currentThread().interrupt();
                }
            }
        }
        return response;
    }
}
