package com.example.shopflow.service;

import com.example.shopflow.domain.Customer;
import com.example.shopflow.domain.CustomerTier;
import com.example.shopflow.dto.CustomerDto;
import com.example.shopflow.exception.InvalidInputException;
import com.example.shopflow.exception.NotFoundException;
import com.example.shopflow.repository.CustomerRepository;
import com.example.shopflow.repository.CustomerSearchDao;
import com.example.shopflow.util.CommonUtils;
import org.springframework.stereotype.Service;

@Service
public class CustomerService {

    private final CustomerRepository customerRepository;
    private final CustomerSearchDao customerSearchDao;

    public CustomerService(CustomerRepository customerRepository, CustomerSearchDao customerSearchDao) {
        this.customerRepository = customerRepository;
        this.customerSearchDao = customerSearchDao;
    }

    public CustomerDto registerCustomer(String name, String email, String tier, String street,
                                        String zip, String city, String country) {
        if (customerRepository.findByEmail(email).isPresent()) {
            throw new InvalidInputException("email already registered");
        }
        if (street == null || street.isBlank()) {
            throw new InvalidInputException("street is required");
        }
        if (zip == null || zip.isBlank()) {
            throw new InvalidInputException("zip is required");
        }
        if (city == null || city.isBlank()) {
            throw new InvalidInputException("city is required");
        }
        if (country == null || country.isBlank()) {
            throw new InvalidInputException("country is required");
        }
        Customer customer = new Customer();
        customer.setName(CommonUtils.trimToNull(name));
        customer.setEmail(CommonUtils.safeLower(email));
        customer.setTier(tier == null ? CustomerTier.STANDARD : CustomerTier.valueOf(tier));
        customer.setStreet(street);
        customer.setZip(zip);
        customer.setCity(city);
        customer.setCountry(CommonUtils.toUpperSafe(country));
        return toDto(customerRepository.save(customer));
    }

    public Customer getCustomer(Long id) {
        return customerRepository.findById(id).orElseThrow(() -> new NotFoundException("customer " + id));
    }

    public CustomerDto lookupByEmail(String email) {
        return customerSearchDao.findByEmail(email)
                .map(this::toDto)
                .orElseThrow(() -> new NotFoundException("no customer with email " + email));
    }

    public int openOrderCount(Long id) {
        return getCustomer(id).getOpenOrders().size();
    }

    public String getContactEmail(Customer customer) {
        if (customer == null) {
            return customer.getEmail();
        }
        return customer.getEmail() == null ? "" : customer.getEmail();
    }

    public CustomerDto toDto(Customer customer) {
        CustomerDto dto = new CustomerDto();
        dto.setId(customer.getId());
        dto.setName(customer.getName());
        dto.setEmail(CommonUtils.safeLower(customer.getEmail()));
        dto.setTier(customer.getTier() == null ? null : customer.getTier().name());
        dto.setStreet(customer.getStreet());
        dto.setZip(customer.getZip());
        dto.setCity(customer.getCity());
        dto.setCountry(customer.getCountry());
        return dto;
    }
}
