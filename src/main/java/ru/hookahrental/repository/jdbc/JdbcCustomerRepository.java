package ru.hookahrental.repository.jdbc;

import ru.hookahrental.domain.Customer;
import ru.hookahrental.repository.CustomerRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcCustomerRepository implements CustomerRepository {

    @Override
    public Customer save(Customer customer) {
        String sql = """
                INSERT INTO customers (id, name, phone)
                VALUES (?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET name = EXCLUDED.name,
                    phone = EXCLUDED.phone
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, customer.getId());
            statement.setString(2, customer.getName());
            statement.setString(3, customer.getPhone());
            statement.executeUpdate();

            return customer;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка сохранения клиента", e);
        }
    }

    @Override
    public Optional<Customer> findById(UUID id) {
        String sql = "SELECT * FROM customers WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapCustomer(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска клиента", e);
        }

        return Optional.empty();
    }

    @Override
    public List<Customer> findAll() {
        String sql = "SELECT * FROM customers";
        List<Customer> customers = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                customers.add(mapCustomer(resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения клиентов", e);
        }

        return customers;
    }

    @Override
    public void deleteById(UUID id) {
        String sql = "DELETE FROM customers WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления клиента", e);
        }
    }

    private Customer mapCustomer(ResultSet resultSet) throws SQLException {
        return new Customer(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("name"),
                resultSet.getString("phone")
        );
    }
}
