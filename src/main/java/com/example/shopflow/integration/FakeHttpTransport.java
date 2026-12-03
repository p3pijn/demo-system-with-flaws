package com.example.shopflow.integration;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import org.springframework.stereotype.Component;

@Component
public class FakeHttpTransport {

    private int calls;

    public String post(String url, String body) throws IOException {
        calls++;
        if (url.contains("unreachable")) {
            throw new IOException("connection refused: " + url);
        }
        int size = body.getBytes(StandardCharsets.UTF_8).length;
        return "{\"status\":\"OK\",\"ref\":\"R" + calls + "\",\"bytes\":" + size + "}";
    }
}
