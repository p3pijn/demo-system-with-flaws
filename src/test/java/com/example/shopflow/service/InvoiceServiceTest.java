package com.example.shopflow.service;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class InvoiceServiceTest {

    @Autowired
    private InvoiceService invoiceService;

    @Test
    void listInvoicesReturnsSeededInvoice() {
        assertThat(invoiceService.listInvoices(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31), 0, 10))
                .hasSizeGreaterThanOrEqualTo(1);
    }
}
