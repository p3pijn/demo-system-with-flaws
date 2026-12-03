package com.example.shopflow.reporting;

import static com.example.shopflow.TestSupport.commandAvailable;
import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assumptions.assumeTrue;

import java.time.LocalDate;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

@SpringBootTest
class OrderReportServiceTest {

    @Autowired
    private OrderReportService orderReportService;

    @Test
    void exportOrdersWritesHeaderAndRows() {
        String csv = orderReportService.exportOrders(LocalDate.of(2026, 1, 1), LocalDate.of(2026, 12, 31));
        assertThat(csv).startsWith("id,customer,status,total\n");
        assertThat(csv).contains("Ann Jansen");
    }

    @Test
    void renderTemplateLeavesPlainTextUnchanged() {
        assertThat(orderReportService.renderTemplate("Total: 42")).isEqualTo("Total: 42");
    }

    @Test
    void convertToPdfRunsConverter() throws Exception {
        assumeTrue(commandAvailable("wkhtmltopdf"), "wkhtmltopdf is not installed");
        assertThat(orderReportService.convertToPdf("summary.html")).isGreaterThanOrEqualTo(0);
    }
}
