
package com.cafegaming.backend.service;

import java.util.List;

import org.springframework.stereotype.Service;

import com.cafegaming.backend.model.Customer;
import com.cafegaming.backend.repository.CustomerRepository;

@Service
public class CustomerService {

    private final CustomerRepository repository;

    public CustomerService(CustomerRepository repository) {
        this.repository = repository;
    }

    public List<Customer> getAllCustomers() {
        return repository.findAll();
    }

    public Customer getCustomerById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new IllegalArgumentException(
                        "Customer not found."));
    }

    public int addCustomer(Customer customer) {
        validate(customer);
        return repository.save(customer);
    }

    public int updateCustomer(Long id, Customer customer) {
        getCustomerById(id);
        validate(customer);
        return repository.update(id, customer);
    }

    public int deleteCustomer(Long id) {
        getCustomerById(id);
        return repository.deleteById(id);
    }

    private void validate(Customer customer) {
        if (customer == null ||
                customer.getCustomerName() == null ||
                customer.getCustomerName().isBlank() ||
                customer.getCustomerPhone() == null ||
                customer.getCustomerPhone().isBlank()) {
            throw new IllegalArgumentException(
                    "Customer name and phone are required.");
        }

        if (customer.getCustomerEmail() != null &&
                !customer.getCustomerEmail().isBlank() &&
                !customer.getCustomerEmail().matches(
                        "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+$")) {
            throw new IllegalArgumentException(
                    "Invalid customer email.");
        }
    }
}
