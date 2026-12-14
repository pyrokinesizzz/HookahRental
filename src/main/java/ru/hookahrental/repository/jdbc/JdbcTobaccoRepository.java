package ru.hookahrental.repository.jdbc;

import ru.hookahrental.domain.Tobacco;
import ru.hookahrental.repository.TobaccoRepository;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public class JdbcTobaccoRepository implements TobaccoRepository {

    @Override
    public Tobacco save(Tobacco tobacco) {
        String sql = """
                INSERT INTO tobaccos (id, brand, flavor, weight, price)
                VALUES (?, ?, ?, ?, ?)
                ON CONFLICT (id) DO UPDATE
                SET brand = EXCLUDED.brand,
                    flavor = EXCLUDED.flavor,
                    weight = EXCLUDED.weight,
                    price = EXCLUDED.price
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, tobacco.getId());
            statement.setString(2, tobacco.getBrand());
            statement.setString(3, tobacco.getFlavor());
            statement.setInt(4, tobacco.getWeight());
            statement.setBigDecimal(5, tobacco.getPrice());

            statement.executeUpdate();
            return tobacco;
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка сохранения табака", e);
        }
    }

    @Override
    public Optional<Tobacco> findById(UUID id) {
        String sql = "SELECT * FROM tobaccos WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapTobacco(resultSet));
                }
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка поиска табака", e);
        }

        return Optional.empty();
    }

    @Override
    public List<Tobacco> findAll() {
        String sql = "SELECT * FROM tobaccos";
        List<Tobacco> tobaccos = new ArrayList<>();

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql);
             ResultSet resultSet = statement.executeQuery()) {

            while (resultSet.next()) {
                tobaccos.add(mapTobacco(resultSet));
            }
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка получения табаков", e);
        }

        return tobaccos;
    }

    @Override
    public void deleteById(UUID id) {
        String sql = "DELETE FROM tobaccos WHERE id = ?";

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);
            statement.executeUpdate();
        } catch (SQLException e) {
            throw new RuntimeException("Ошибка удаления табака", e);
        }
    }

    private Tobacco mapTobacco(ResultSet resultSet) throws SQLException {
        return new Tobacco(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("brand"),
                resultSet.getString("flavor"),
                resultSet.getInt("weight"),
                resultSet.getBigDecimal("price")
        );
    }
}
