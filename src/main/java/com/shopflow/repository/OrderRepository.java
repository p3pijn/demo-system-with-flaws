package com.shopflow.repository;

import com.shopflow.domain.Order;
import com.shopflow.domain.OrderStatus;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface OrderRepository extends JpaRepository<Order, Long> {

    List<Order> findByCustomerIdAndStatus(Long customerId, OrderStatus status);

    Page<Order> findByCreatedOnBetween(LocalDate from, LocalDate to, Pageable pageable);
}
