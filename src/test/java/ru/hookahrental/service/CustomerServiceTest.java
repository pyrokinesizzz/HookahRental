package ru.hookahrental.service;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.hookahrental.domain.Customer;
import ru.hookahrental.repository.memory.InMemoryCustomerRepository;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        InMemoryCustomerRepository customerRepository =
                new InMemoryCustomerRepository();

        customerService = new CustomerService(customerRepository);
    }

    @Test
    void createCustomerShouldSaveCustomer() {
        Customer customer = customerService.createCustomer(
                "Иван Иванов",
                "+79991234567"
        );

        assertNotNull(customer);
        assertEquals("Иван Иванов", customer.getName());
        assertEquals("+79991234567", customer.getPhone());
    }

    @Test
    void findCustomerByIdShouldReturnCustomer() {
        Customer created = customerService.createCustomer(
                "Иван Иванов",
                "+79991234567"
        );

        Customer found = customerService.findCustomerById(
                created.getId()
        );

        assertEquals(created.getId(), found.getId());
        assertEquals(created.getName(), found.getName());
    }

    @Test
    void findCustomerByIdShouldThrowExceptionWhenCustomerNotFound() {
        UUID unknownId = UUID.randomUUID();

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.findCustomerById(unknownId)
        );
    }

    @Test
    void getAllCustomersShouldReturnAllCustomers() {
        customerService.createCustomer("Иван Иванов", "+79991234567");
        customerService.createCustomer("Пётр Петров", "+79997654321");

        List<Customer> customers = customerService.getAllCustomers();

        assertEquals(2, customers.size());
    }

    @Test
    void getAllCustomersShouldReturnEmptyListWhenNoCustomersExist() {
        List<Customer> customers = customerService.getAllCustomers();

        assertNotNull(customers);
        assertTrue(customers.isEmpty());
    }

    @Test
    void deleteCustomerShouldRemoveCustomer() {
        Customer customer = customerService.createCustomer(
                "Иван Иванов",
                "+79991234567"
        );

        customerService.deleteCustomer(customer.getId());

        assertThrows(
                IllegalArgumentException.class,
                () -> customerService.findCustomerById(customer.getId())
        );
    }
}
