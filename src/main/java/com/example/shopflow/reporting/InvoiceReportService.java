package com.example.shopflow.reporting;

import com.example.shopflow.domain.Invoice;
import com.example.shopflow.repository.InvoiceRepository;
import com.example.shopflow.util.ReportFormatter;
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
        StringBuilder sb = new StringBuilder();
        sb.append(header).append('\n');
        for (Object[] row : rows) {
            for (int i = 0; i < row.length; i++) {
                String cell = row[i] == null ? "" : String.valueOf(row[i]);
                if (cell.contains(",") || cell.contains("\"")) {
                    cell = "\"" + cell.replace("\"", "\"\"") + "\"";
                }
                sb.append(cell);
                if (i < row.length - 1) {
                    sb.append(',');
                }
            }
            sb.append('\n');
        }
        return sb.toString();
    }
}
