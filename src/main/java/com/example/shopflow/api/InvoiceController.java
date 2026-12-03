package com.example.shopflow.api;

import com.example.shopflow.dto.InvoiceDto;
import com.example.shopflow.service.InvoiceService;
import com.example.shopflow.util.DateUtils;
import java.time.LocalDate;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiConstants.API_PREFIX + "/invoices")
public class InvoiceController {

    private final InvoiceService invoiceService;

    public InvoiceController(InvoiceService invoiceService) {
        this.invoiceService = invoiceService;
    }

    @GetMapping
    public List<InvoiceDto> list(@RequestParam(required = false) String from,
                                 @RequestParam(required = false) String to,
                                 @RequestParam(required = false) Integer page,
                                 @RequestParam(required = false) Integer size) {
        LocalDate start = DateUtils.parseOrDefault(from, null);
        LocalDate end = DateUtils.parseOrDefault(to, null);
        return invoiceService.listInvoices(start, end, page, size);
    }

    @PostMapping("/build/{orderId}")
    public InvoiceDto build(@PathVariable Long orderId) {
        return invoiceService.buildInvoice(orderId);
    }
}
