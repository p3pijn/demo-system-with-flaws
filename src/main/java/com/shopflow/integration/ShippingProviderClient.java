package com.shopflow.integration;

import com.shopflow.api.ApiConstants;
import com.shopflow.api.ApiError;
import com.shopflow.exception.IntegrationException;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

@Component
public class ShippingProviderClient {

    private final FakeHttpTransport transport;
    private final String baseUrl;

    public ShippingProviderClient(FakeHttpTransport transport, @Value("${shopflow.shipping.url}") String baseUrl) {
        this.transport = transport;
        this.baseUrl = baseUrl;
    }

    public String createLabel(Long shipmentId, String country) {
        String endpoint = baseUrl + ApiConstants.SHIPPING_PATH;
        String payload = "{\"shipment\":" + shipmentId + ",\"country\":\"" + country + "\"}";
        String response = RetryingPoster.post(transport, endpoint, payload);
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
