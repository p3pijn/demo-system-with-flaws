package com.shopflow.reporting;

import com.shopflow.domain.Invoice;
import com.shopflow.repository.InvoiceRepository;
import com.shopflow.util.ReportFormatter;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class InvoiceReportService {

    private final InvoiceRepository invoiceRepository;

    public InvoiceReportService(InvoiceRepository invoiceRepository) {
        this.invoiceRepository = invoiceRepository;
    }

    public String exportInvoices(LocalDate from, LocalDate to) {
        String header = "invoice,order,amount,issued";
        List<Object[]> rows = new ArrayList<>();
        List<Invoice> found = invoiceRepository.findByIssuedOnBetween(from, to, PageRequest.of(0, 500)).getContent();
        for (Invoice invoice : found) {
            rows.add(new Object[] {invoice.getInvoiceNumber(), invoice.getOrderId(),
                ReportFormatter.formatMoney(invoice.getAmount()), ReportFormatter.formatDate(invoice.getIssuedOn())});
        }
        return CsvWriter.write(header, rows);
    }
}
