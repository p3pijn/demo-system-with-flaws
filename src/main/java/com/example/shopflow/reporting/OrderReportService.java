package com.example.shopflow.reporting;

import com.example.shopflow.domain.Order;
import com.example.shopflow.repository.OrderRepository;
import com.example.shopflow.util.CommonUtils;
import com.example.shopflow.util.ReportFormatter;
import java.io.IOException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import org.apache.commons.text.StringSubstitutor;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Service;

@Service
public class OrderReportService {

    private final OrderRepository orderRepository;

    public OrderReportService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
    }

    public String exportOrders(LocalDate from, LocalDate to) {
        String header = "id,customer,status,total";
        List<Object[]> rows = new ArrayList<>();
        List<Order> found = orderRepository.findByCreatedOnBetween(from, to, PageRequest.of(0, 500)).getContent();
        for (Order order : found) {
            String customer = CommonUtils.describeCustomer(order.getCustomerId());
            rows.add(new Object[] {order.getId(), customer, order.getStatus(),
                ReportFormatter.formatMoney(order.getTotal())});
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

    public int convertToPdf(String fileName) throws IOException, InterruptedException {
        Process process = Runtime.getRuntime().exec("wkhtmltopdf " + fileName + " out.pdf");
        return process.waitFor();
    }

    public String renderTemplate(String template) {
        return StringSubstitutor.createInterpolator().replace(template);
    }
}
