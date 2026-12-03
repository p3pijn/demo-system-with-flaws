package com.example.shopflow.service;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.shopflow.dto.CustomerDto;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CustomerServiceTest {

    @Autowired
    private CustomerService customerService;

    @Test
    void registerCustomerThenLookupByEmail() {
        CustomerDto registered = customerService.registerCustomer("Dan Visser", "dan@example.com", "SILVER",
                "Dam 1", "1012JS", "Amsterdam", "NL");
        assertThat(registered.getId()).isNotNull();
        assertThat(customerService.lookupByEmail("dan@example.com").getId()).isEqualTo(registered.getId());
    }
}
