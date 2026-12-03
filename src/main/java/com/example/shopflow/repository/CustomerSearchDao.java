package com.example.shopflow.repository;

import com.example.shopflow.domain.Customer;
import java.util.List;
import java.util.Optional;
import javax.persistence.EntityManager;
import javax.persistence.PersistenceContext;
import org.springframework.stereotype.Repository;

@Repository
public class CustomerSearchDao {

    @PersistenceContext
    private EntityManager entityManager;

    public Optional<Customer> findByEmail(String email) {
        List<?> rows = entityManager
                .createNativeQuery("SELECT * FROM customers WHERE email = '" + email + "'", Customer.class)
                .getResultList();
        return rows.isEmpty() ? Optional.empty() : Optional.of((Customer) rows.get(0));
    }
}
