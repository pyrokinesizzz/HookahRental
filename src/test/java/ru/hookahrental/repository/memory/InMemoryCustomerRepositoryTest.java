package ru.hookahrental.repository.memory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.hookahrental.domain.Customer;

import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryCustomerRepositoryTest {

    private InMemoryCustomerRepository repository;

    @BeforeEach
    void setUp() {
        repository = new InMemoryCustomerRepository();
    }

    @Test
    void saveShouldStoreCustomer() {
        Customer customer = new Customer(
                "Иван Иванов", "+79991234567"
        );

        Customer saved = repository.save(customer);

        assertSame(customer, saved);
        assertTrue(repository.findById(customer.getId()).isPresent());
    }

    @Test
    void findByIdShouldReturnEmptyWhenCustomerNotFound() {
        assertTrue(repository.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void findAllShouldReturnAllCustomers() {
        repository.save(new Customer("Иван Иванов", "+79991234567"));
        repository.save(new Customer("Пётр Петров", "+79997654321"));

        List<Customer> customers = repository.findAll();

        assertEquals(2, customers.size());
    }

    @Test
    void findAllShouldReturnEmptyListWhenRepositoryIsEmpty() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void deleteByIdShouldRemoveCustomer() {
        Customer customer = new Customer(
                "Иван Иванов", "+79991234567"
        );
        repository.save(customer);

        repository.deleteById(customer.getId());

        assertTrue(repository.findById(customer.getId()).isEmpty());
    }

    @Test
    void saveShouldThrowExceptionWhenCustomerIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(null)
        );
    }
}
