package com.shopflow.integration;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;

import com.shopflow.exception.IntegrationException;
import java.io.IOException;
import java.util.concurrent.atomic.AtomicInteger;
import org.junit.jupiter.api.Test;

class RetryingPosterTest {

    private static final String ENDPOINT = "http://gateway/charges";
    private static final String PAYLOAD = "{}";

    @Test
    void returnsReplyWhenFirstAttemptSucceeds() {
        String reply = new RetryingPoster(new FakeHttpTransport()).post(ENDPOINT, PAYLOAD);

        assertThat(reply).contains("\"status\":\"OK\"");
    }

    @Test
    void retriesAfterFailureAndReturnsLaterReply() {
        AtomicInteger calls = new AtomicInteger();
        FakeHttpTransport flaky = new FakeHttpTransport() {
            @Override
            public String post(String url, String body) throws IOException {
                if (calls.incrementAndGet() == 1) {
                    throw new IOException("temporary");
                }
                return "{\"status\":\"OK\"}";
            }
        };

        String reply = new RetryingPoster(flaky).post(ENDPOINT, PAYLOAD);

        assertThat(reply).isEqualTo("{\"status\":\"OK\"}");
        assertThat(calls).hasValue(2);
    }

    @Test
    void givesUpAfterThreeFailedAttempts() {
        AtomicInteger calls = new AtomicInteger();
        FakeHttpTransport failing = new FakeHttpTransport() {
            @Override
            public String post(String url, String body) throws IOException {
                calls.incrementAndGet();
                throw new IOException("down");
            }
        };

        assertThatThrownBy(() -> new RetryingPoster(failing).post(ENDPOINT, PAYLOAD))
                .isInstanceOf(IntegrationException.class)
                .hasMessage("remote call failed");
        assertThat(calls).hasValue(3);
    }
}
