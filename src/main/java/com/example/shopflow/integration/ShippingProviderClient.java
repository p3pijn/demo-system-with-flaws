package com.example.shopflow.integration;

import com.example.shopflow.api.ApiConstants;
import com.example.shopflow.api.ApiError;
import com.example.shopflow.exception.IntegrationException;
import java.io.IOException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ShippingProviderClient {

    private static final Logger LOG = LogManager.getLogger(ShippingProviderClient.class);
    private static final int MAX_ATTEMPTS = 3;

    private final FakeHttpTransport transport;
    private final String baseUrl;

    public ShippingProviderClient(FakeHttpTransport transport, @Value("${shopflow.shipping.url}") String baseUrl) {
        this.transport = transport;
        this.baseUrl = baseUrl;
    }

    public String createLabel(Long shipmentId, String country) {
        String endpoint = baseUrl + ApiConstants.SHIPPING_PATH;
        String payload = "{\"shipment\":" + shipmentId + ",\"country\":\"" + country + "\"}";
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
        if (response.contains(ApiConstants.ERROR_MARKER)) {
            ApiError error = errorFor(response);
            throw new IntegrationException(error.getCode() + ": " + error.getMessage());
        }
        return response;
    }

    public ApiError errorFor(String reason) {
        return new ApiError(ApiConstants.SHIPPING_ERROR, reason);
    }
}
