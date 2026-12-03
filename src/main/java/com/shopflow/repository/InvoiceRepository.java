package com.shopflow.repository;

import com.shopflow.domain.Invoice;
import java.time.LocalDate;
import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;

public interface InvoiceRepository extends JpaRepository<Invoice, Long> {

    Page<Invoice> findByIssuedOnBetween(LocalDate from, LocalDate to, Pageable pageable);

    List<Invoice> findByOrderId(Long orderId);
}
