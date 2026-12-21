package ru.hookahrental.service;

import ru.hookahrental.domain.Customer;
import ru.hookahrental.exception.ResourceNotFoundException;
import ru.hookahrental.repository.CustomerRepository;

import java.util.List;
import java.util.UUID;

public class CustomerService {

    private final CustomerRepository customerRepository;

    public CustomerService(CustomerRepository customerRepository) {
        if (customerRepository == null) {
            throw new IllegalArgumentException(
                    "Репозиторий не может быть null");
        }

        this.customerRepository = customerRepository;
    }

    public Customer createCustomer(String name, String phone) {
        Customer customer = new Customer(name, phone);
        return customerRepository.save(customer);
    }

    public Customer findCustomerById(UUID id) {
        return customerRepository.findById(id)
                .orElseThrow(() ->
                        new ResourceNotFoundException(
                                "Клиент не найден"));
    }

    public List<Customer> getAllCustomers() {
        return customerRepository.findAll();
    }

    public void deleteCustomer(UUID id) {
        customerRepository.deleteById(id);
    }
}