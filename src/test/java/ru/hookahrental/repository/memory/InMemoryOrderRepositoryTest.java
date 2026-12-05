package ru.hookahrental.repository.memory;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import ru.hookahrental.domain.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

class InMemoryOrderRepositoryTest {

    private InMemoryOrderRepository repository;
    private Customer customer;
    private Hookah hookah;
    private Address address;

    @BeforeEach
    void setUp() {
        repository = new InMemoryOrderRepository();

        customer = new Customer("Иван", "89991234567");
        hookah = new Hookah(
                "Alpha",
                "Кальян для аренды",
                new BigDecimal("1500")
        );
        address = new Address(
                "Москва",
                "Ленина",
                "10",
                "5"
        );
    }

    private Order createOrder(Customer customer) {
        return new Order(
                customer,
                hookah,
                List.of(),
                address,
                List.of(),
                LocalDateTime.of(2026, 12, 10, 12, 0),
                LocalDateTime.of(2026, 12, 11, 12, 0)
        );
    }

    @Test
    void saveShouldStoreOrderAndReturnIt() {
        Order order = createOrder(customer);

        Order saved = repository.save(order);

        assertSame(order, saved);
        assertTrue(repository.findById(order.getId()).isPresent());
    }

    @Test
    void findByIdShouldReturnEmptyWhenOrderDoesNotExist() {
        assertTrue(repository.findById(UUID.randomUUID()).isEmpty());
    }

    @Test
    void findAllShouldReturnAllOrders() {
        Order first = createOrder(customer);
        Order second = createOrder(customer);

        repository.save(first);
        repository.save(second);

        assertEquals(2, repository.findAll().size());
        assertTrue(repository.findAll().contains(first));
        assertTrue(repository.findAll().contains(second));
    }

    @Test
    void findAllShouldReturnEmptyListWhenRepositoryIsEmpty() {
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void findByCustomerIdShouldReturnOnlyCustomerOrders() {
        Customer anotherCustomer =
                new Customer("Пётр", "89997654321");

        Order first = createOrder(customer);
        Order second = createOrder(customer);
        Order third = createOrder(anotherCustomer);

        repository.save(first);
        repository.save(second);
        repository.save(third);

        List<Order> result =
                repository.findByCustomerId(customer.getId());

        assertEquals(2, result.size());
        assertTrue(result.contains(first));
        assertTrue(result.contains(second));
        assertFalse(result.contains(third));
    }

    @Test
    void deleteByIdShouldRemoveOrder() {
        Order order = createOrder(customer);
        repository.save(order);

        repository.deleteById(order.getId());

        assertTrue(repository.findById(order.getId()).isEmpty());
    }

    @Test
    void saveShouldThrowExceptionWhenOrderIsNull() {
        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(null)
        );
    }
}
