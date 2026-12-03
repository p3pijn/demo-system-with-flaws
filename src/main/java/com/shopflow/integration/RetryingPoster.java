package com.shopflow.integration;

import com.shopflow.exception.IntegrationException;
import java.io.IOException;
import org.apache.logging.log4j.LogManager;
import org.apache.logging.log4j.Logger;

final class RetryingPoster {

    private static final Logger LOG = LogManager.getLogger(RetryingPoster.class);
    private static final int MAX_ATTEMPTS = 3;
    private static final long BACKOFF_MILLIS = 50L;

    private RetryingPoster() {
    }

    static String post(FakeHttpTransport transport, String endpoint, String payload) {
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
                pause(attempt);
            }
        }
        return response;
    }

    private static void pause(int attempt) {
        try {
            Thread.sleep(BACKOFF_MILLIS * attempt);
        } catch (InterruptedException interrupted) {
            Thread.currentThread().interrupt();
        }
    }
}
