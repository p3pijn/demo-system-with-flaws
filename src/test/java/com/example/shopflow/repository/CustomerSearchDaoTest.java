package com.example.shopflow.repository;

import static org.assertj.core.api.Assertions.assertThat;

import com.example.shopflow.domain.Customer;
import java.util.Optional;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class CustomerSearchDaoTest {

    @Autowired
    private CustomerSearchDao customerSearchDao;

    @Test
    void findByEmailReturnsCustomer() {
        Optional<Customer> found = customerSearchDao.findByEmail("ann@example.com");
        assertThat(found).isPresent();
        assertThat(found.get().getName()).isEqualTo("Ann Jansen");
    }
}
