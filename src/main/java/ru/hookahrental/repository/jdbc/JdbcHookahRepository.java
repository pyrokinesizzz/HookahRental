package ru.hookahrental.repository.jdbc;

import ru.hookahrental.domain.Hookah;
import ru.hookahrental.repository.HookahRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcHookahRepository implements HookahRepository {

    @Override
    public Hookah save(Hookah hookah) {
        String sql = """
                INSERT INTO hookahs (
                    id, name, description, rental_price, available
                )
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET name = EXCLUDED.name,
                    description = EXCLUDED.description,
                    rental_price = EXCLUDED.rental_price,
                    available = EXCLUDED.available
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, hookah.getId());
            statement.setString(2, hookah.getName());
            statement.setString(3, hookah.getDescription());
            statement.setBigDecimal(4, hookah.getRentalPrice());
            statement.setBoolean(5, hookah.isAvailable());

            statement.executeUpdate();
            return hookah;

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка сохранения кальяна", e);
        }
    }

    @Override
    public Optional<Hookah> findById(UUID id) {
        String sql = "SELECT * FROM hookahs WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapHookah(resultSet));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска кальяна", e);
        }

        return Optional.empty();
    }

    @Override
    public List<Hookah> findAll() {
        return findByQuery("SELECT * FROM hookahs");
    }

    @Override
    public List<Hookah> findAvailable() {
        return findByQuery(
                "SELECT * FROM hookahs WHERE available = TRUE");
    }

    private List<Hookah> findByQuery(String sql) {
        List<Hookah> hookahs = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                hookahs.add(mapHookah(resultSet));
            }

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения кальянов", e);
        }

        return hookahs;
    }

    @Override
    public boolean reserve(UUID id) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            return reserve(connection, id);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Ошибка резервирования кальяна", e);
        }
    }

    public boolean reserve(Connection connection, UUID id)
            throws SQLException {

        String sql = """
                UPDATE hookahs
                SET available = FALSE
                WHERE id = ? AND available = TRUE
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setObject(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public void release(UUID id) {
        try (Connection connection = DatabaseConnection.getConnection()) {
            release(connection, id);

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Ошибка освобождения кальяна", e);
        }
    }

    public boolean release(Connection connection, UUID id)
            throws SQLException {

        String sql = """
                UPDATE hookahs
                SET available = TRUE
                WHERE id = ? AND available = FALSE
                """;

        try (PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setObject(1, id);
            return statement.executeUpdate() == 1;
        }
    }

    @Override
    public void deleteById(UUID id) {
        String sql = "DELETE FROM hookahs WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления кальяна", e);
        }
    }

    private Hookah mapHookah(ResultSet resultSet) throws SQLException {
        return new Hookah(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("name"),
                resultSet.getString("description"),
                resultSet.getBigDecimal("rental_price"),
                resultSet.getBoolean("available")
        );
    }
}
