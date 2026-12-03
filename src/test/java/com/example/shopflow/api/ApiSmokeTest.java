package com.example.shopflow.api;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.test.web.servlet.MockMvc;

@SpringBootTest(properties = "spring.datasource.url=jdbc:h2:mem:smoke;DB_CLOSE_DELAY=-1")
@AutoConfigureMockMvc
class ApiSmokeTest {

    @Autowired
    private MockMvc mvc;

    @Test
    void productSearchEndpointAnswers() throws Exception {
        mvc.perform(get("/api/products").param("q", "Widget")).andExpect(status().isOk());
    }

    @Test
    void customerLookupEndpointAnswers() throws Exception {
        mvc.perform(get("/api/customers/lookup").param("email", "ann@example.com")).andExpect(status().isOk());
    }

    @Test
    void adminLoginEndpointAnswers() throws Exception {
        mvc.perform(post("/api/admin/login").param("user", "admin").param("password", "admin123"))
                .andExpect(status().isOk());
    }
}
