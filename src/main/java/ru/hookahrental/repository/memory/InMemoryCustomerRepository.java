package ru.hookahrental.repository.memory;

import ru.hookahrental.domain.Customer;
import ru.hookahrental.repository.CustomerRepository;

import java.util.*;

public class InMemoryCustomerRepository implements CustomerRepository {

    private final Map<UUID, Customer> customers = new HashMap<>();

    @Override
    public Customer save(Customer customer) {
        if (customer == null) {
            throw new IllegalArgumentException("Клиент не может быть null");
        }

        customers.put(customer.getId(), customer);
        return customer;
    }

    @Override
    public Optional<Customer> findById(UUID id) {
        return Optional.ofNullable(customers.get(id));
    }

    @Override
    public List<Customer> findAll() {
        return new ArrayList<>(customers.values());
    }

    @Override
    public void deleteById(UUID id) {
        customers.remove(id);
    }
}
