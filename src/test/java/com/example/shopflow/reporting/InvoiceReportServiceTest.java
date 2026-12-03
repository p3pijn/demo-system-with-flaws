package com.example.shopflow.reporting;

import static org.assertj.core.api.Assertions.assertThat;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class InvoiceReportServiceTest {

    @Autowired
    private InvoiceReportService invoiceReportService;

    @Test
    void exportInvoicesIncludesSeededInvoice() {
        String csv = invoiceReportService.exportInvoices(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertThat(csv).startsWith("invoice,order,amount,issued\n");
        assertThat(csv).contains("INV-2026-0001");
    }
}
