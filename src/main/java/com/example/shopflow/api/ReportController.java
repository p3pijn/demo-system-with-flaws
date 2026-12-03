package com.example.shopflow.api;

import com.example.shopflow.reporting.CsvWriter;
import com.example.shopflow.reporting.InvoiceReportService;
import com.example.shopflow.reporting.OrderReportService;
import com.example.shopflow.util.DateUtils;
import java.io.IOException;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiConstants.API_PREFIX + "/reports")
public class ReportController {

    private final OrderReportService orderReports;
    private final InvoiceReportService invoiceReports;

    public ReportController(OrderReportService orderReports, InvoiceReportService invoiceReports) {
        this.orderReports = orderReports;
        this.invoiceReports = invoiceReports;
    }

    @GetMapping(value = "/orders.csv", produces = "text/csv")
    public String orders(@RequestParam(required = false) String from, @RequestParam(required = false) String to) {
        LocalDate start = DateUtils.parseOrDefault(from, LocalDate.now().minusDays(30));
        return orderReports.exportOrders(start, DateUtils.parseOrDefault(to, LocalDate.now()));
    }

    @GetMapping(value = "/invoices.csv", produces = "text/csv")
    public String invoices(@RequestParam(required = false) String from, @RequestParam(required = false) String to) {
        LocalDate start = DateUtils.parseOrDefault(from, LocalDate.now().minusDays(30));
        return invoiceReports.exportInvoices(start, DateUtils.parseOrDefault(to, LocalDate.now()));
    }

    @PostMapping("/render")
    public String render(@RequestBody String template) {
        return orderReports.renderTemplate(template);
    }

    @GetMapping("/pdf")
    public int pdf(@RequestParam String file) throws IOException, InterruptedException {
        return orderReports.convertToPdf(file);
    }

    @PostMapping("/parse")
    public List<String> parse(@RequestBody String line) {
        return CsvWriter.parseLine(line, ',');
    }
}
