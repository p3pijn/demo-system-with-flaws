package com.example.shopflow.api;

import com.example.shopflow.domain.Customer;
import com.example.shopflow.dto.CustomerDto;
import com.example.shopflow.service.CustomerService;
import com.example.shopflow.util.CommonUtils;
import java.util.Collections;
import java.util.Map;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping(ApiConstants.API_PREFIX + "/customers")
public class CustomerController {

    private final CustomerService customerService;

    public CustomerController(CustomerService customerService) {
        this.customerService = customerService;
    }

    @PostMapping
    public CustomerDto register(@RequestBody CustomerDto dto) {
        return customerService.registerCustomer(CommonUtils.trimToNull(dto.getName()), dto.getEmail(), dto.getTier(),
                dto.getStreet(), dto.getZip(), dto.getCity(), dto.getCountry());
    }

    @GetMapping("/lookup")
    public CustomerDto lookup(@RequestParam String email) {
        return customerService.lookupByEmail(email);
    }

    @GetMapping("/{id}/contact")
    public Map<String, String> contact(@PathVariable Long id) {
        Customer customer = customerService.getCustomer(id);
        return Collections.singletonMap("email", customerService.getContactEmail(customer));
    }

    @GetMapping("/{id}/open-orders")
    public Map<String, Integer> openOrders(@PathVariable Long id) {
        return Collections.singletonMap("count", customerService.openOrderCount(id));
    }
}
