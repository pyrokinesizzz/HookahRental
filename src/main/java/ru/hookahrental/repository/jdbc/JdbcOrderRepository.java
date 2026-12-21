package ru.hookahrental.repository.jdbc;

import ru.hookahrental.domain.*;
import ru.hookahrental.repository.OrderRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcOrderRepository implements OrderRepository {

    @Override
    public Order save(Order order) {
        JdbcTransactionManager transactionManager =
                new JdbcTransactionManager();

        return transactionManager.execute(connection ->
                save(connection, order)
        );
    }

    public Order save(Connection connection, Order order)
            throws SQLException {

        String orderSql = """
                INSERT INTO orders (
                    id, customer_id, hookah_id, city, street,
                    house, apartment, start_date, end_date, status
                )
                VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET customer_id = EXCLUDED.customer_id,
                    hookah_id = EXCLUDED.hookah_id,
                    city = EXCLUDED.city,
                    street = EXCLUDED.street,
                    house = EXCLUDED.house,
                    apartment = EXCLUDED.apartment,
                    start_date = EXCLUDED.start_date,
                    end_date = EXCLUDED.end_date,
                    status = EXCLUDED.status
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(orderSql)) {

            statement.setObject(1, order.getId());
            statement.setObject(2, order.getCustomer().getId());
            statement.setObject(3, order.getHookah().getId());
            statement.setString(4, order.getAddress().getCity());
            statement.setString(5, order.getAddress().getStreet());
            statement.setString(6, order.getAddress().getHouse());
            statement.setString(7, order.getAddress().getApartment());
            statement.setTimestamp(8,
                    Timestamp.valueOf(order.getStartDate()));
            statement.setTimestamp(9,
                    Timestamp.valueOf(order.getEndDate()));
            statement.setString(10, order.getStatus().name());

            statement.executeUpdate();
        }

        deleteOrderRelations(connection, order.getId());
        saveOrderTobaccos(connection, order);
        saveOrderServices(connection, order);

        return order;
    }

    private void deleteOrderRelations(
            Connection connection,
            UUID orderId) throws SQLException {

        String tobaccoSql =
                "DELETE FROM order_tobaccos WHERE order_id = ?";

        String serviceSql =
                "DELETE FROM order_additional_services WHERE order_id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(tobaccoSql)) {

            statement.setObject(1, orderId);
            statement.executeUpdate();
        }

        try (PreparedStatement statement =
                     connection.prepareStatement(serviceSql)) {

            statement.setObject(1, orderId);
            statement.executeUpdate();
        }
    }

    private void saveOrderTobaccos(
            Connection connection,
            Order order) throws SQLException {

        String sql = """
                INSERT INTO order_tobaccos (order_id, tobacco_id)
                VALUES (?, ?)
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (Tobacco tobacco : order.getTobaccos()) {
                statement.setObject(1, order.getId());
                statement.setObject(2, tobacco.getId());
                statement.addBatch();
            }

            statement.executeBatch();
        }
    }

    private void saveOrderServices(
            Connection connection,
            Order order) throws SQLException {

        String sql = """
                INSERT INTO order_additional_services (order_id, service_id)
                VALUES (?, ?)
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            for (AdditionalService service : order.getAdditionalServices()) {
                statement.setObject(1, order.getId());
                statement.setObject(2, service.getId());
                statement.addBatch();
            }

            statement.executeBatch();
        }
    }

    @Override
    public Optional<Order> findById(UUID id) {
        String sql = "SELECT * FROM orders WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapOrder(connection, resultSet));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска заказа", e);
        }

        return Optional.empty();
    }

    // Поиск заказа с блокировкой строки до завершения транзакции.
    public Optional<Order> findByIdForUpdate(
            Connection connection,
            UUID id) throws SQLException {

        String sql = """
                SELECT *
                FROM orders
                WHERE id = ?
                FOR UPDATE
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapOrder(connection, resultSet));
                }
            }
        }

        return Optional.empty();
    }

    @Override
    public List<Order> findAll() {
        String sql = "SELECT * FROM orders";
        List<Order> orders = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                orders.add(mapOrder(connection, resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения заказов", e);
        }

        return orders;
    }

    @Override
    public List<Order> findByCustomerId(UUID customerId) {
        String sql = "SELECT * FROM orders WHERE customer_id = ?";
        List<Order> orders = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, customerId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    orders.add(mapOrder(connection, resultSet));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Ошибка поиска заказов клиента", e);
        }

        return orders;
    }

    @Override
    public void deleteById(UUID id) {
        String sql = "DELETE FROM orders WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления заказа", e);
        }
    }

    private Order mapOrder(
            Connection connection,
            ResultSet resultSet) throws SQLException {

        UUID orderId = resultSet.getObject("id", UUID.class);
        UUID customerId = resultSet.getObject("customer_id", UUID.class);
        UUID hookahId = resultSet.getObject("hookah_id", UUID.class);

        Customer customer = findCustomer(connection, customerId);
        Hookah hookah = findHookah(connection, hookahId);

        List<Tobacco> tobaccos =
                findOrderTobaccos(connection, orderId);

        List<AdditionalService> services =
                findOrderServices(connection, orderId);

        Address address = new Address(
                resultSet.getString("city"),
                resultSet.getString("street"),
                resultSet.getString("house"),
                resultSet.getString("apartment")
        );

        return new Order(
                orderId,
                customer,
                hookah,
                tobaccos,
                address,
                services,
                resultSet.getTimestamp("start_date").toLocalDateTime(),
                resultSet.getTimestamp("end_date").toLocalDateTime(),
                OrderStatus.valueOf(resultSet.getString("status"))
        );
    }

    private Customer findCustomer(
            Connection connection,
            UUID id) throws SQLException {

        String sql = "SELECT * FROM customers WHERE id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Клиент не найден: " + id);
                }

                return new Customer(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getString("name"),
                        resultSet.getString("phone")
                );
            }
        }
    }

    private Hookah findHookah(
            Connection connection,
            UUID id) throws SQLException {

        String sql = "SELECT * FROM hookahs WHERE id = ?";

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (!resultSet.next()) {
                    throw new SQLException("Кальян не найден: " + id);
                }

                return new Hookah(
                        resultSet.getObject("id", UUID.class),
                        resultSet.getString("name"),
                        resultSet.getString("description"),
                        resultSet.getBigDecimal("rental_price"),
                        resultSet.getBoolean("available")
                );
            }
        }
    }

    private List<Tobacco> findOrderTobaccos(
            Connection connection,
            UUID orderId) throws SQLException {

        String sql = """
                SELECT t.*
                FROM tobaccos t
                JOIN order_tobaccos ot ON t.id = ot.tobacco_id
                WHERE ot.order_id = ?
                """;

        List<Tobacco> tobaccos = new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setObject(1, orderId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    tobaccos.add(new Tobacco(
                            resultSet.getObject("id", UUID.class),
                            resultSet.getString("brand"),
                            resultSet.getString("flavor"),
                            resultSet.getInt("weight"),
                            resultSet.getBigDecimal("price")
                    ));
                }
            }
        }

        return tobaccos;
    }

    private List<AdditionalService> findOrderServices(
            Connection connection,
            UUID orderId) throws SQLException {

        String sql = """
                SELECT s.*
                FROM additional_services s
                JOIN order_additional_services os ON s.id = os.service_id
                WHERE os.order_id = ?
                """;

        List<AdditionalService> services = new ArrayList<>();

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setObject(1, orderId);

            try (ResultSet resultSet = statement.executeQuery()) {
                while (resultSet.next()) {
                    services.add(new AdditionalService(
                            resultSet.getObject("id", UUID.class),
                            resultSet.getString("name"),
                            resultSet.getString("description"),
                            resultSet.getBigDecimal("price")
                    ));
                }
            }
        }

        return services;
    }
}
