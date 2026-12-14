package ru.hookahrental.repository.jdbc;

import ru.hookahrental.domain.AdditionalService;
import ru.hookahrental.repository.AdditionalServiceRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcAdditionalServiceRepository implements AdditionalServiceRepository {

    @Override
    public AdditionalService save(AdditionalService service) {
        String sql = """
                INSERT INTO additional_services (id, name, description, price)
                VALUES (?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET name = EXCLUDED.name,
                    description = EXCLUDED.description,
                    price = EXCLUDED.price
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, service.getId());
            statement.setString(2, service.getName());
            statement.setString(3, service.getDescription());
            statement.setBigDecimal(4, service.getPrice());

            statement.executeUpdate();
            return service;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка сохранения дополнительной услуги", e);
        }
    }

    @Override
    public Optional<AdditionalService> findById(UUID id) {
        String sql = "SELECT * FROM additional_services WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapService(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска дополнительной услуги", e);
        }

        return Optional.empty();
    }

    @Override
    public List<AdditionalService> findAll() {
        String sql = "SELECT * FROM additional_services";
        List<AdditionalService> services = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                services.add(mapService(resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения дополнительных услуг", e);
        }

        return services;
    }

    @Override
    public void deleteById(UUID id) {
        String sql = "DELETE FROM additional_services WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления дополнительной услуги", e);
        }
    }

    private AdditionalService mapService(ResultSet resultSet) throws SQLException {
        return new AdditionalService(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("name"),
                resultSet.getString("description"),
                resultSet.getBigDecimal("price")
        );
    }
}
