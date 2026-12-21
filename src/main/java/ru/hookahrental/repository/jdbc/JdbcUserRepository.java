package ru.hookahrental.repository.jdbc;

import ru.hookahrental.domain.User;
import ru.hookahrental.repository.UserRepository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.Optional;
import java.util.UUID;

public class JdbcUserRepository implements UserRepository {

    @Override
    public User save(User user) {
        String sql = """
                INSERT INTO users (
                    id,
                    username,
                    password_hash,
                    role,
                    customer_id
                )
                VALUES (?, ?, ?, ?, ?)
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, user.getId());
            statement.setString(2, user.getUsername());
            statement.setString(3, user.getPasswordHash());
            statement.setString(4, user.getRole());
            statement.setObject(5, user.getCustomerId());

            statement.executeUpdate();

            return user;

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Ошибка при сохранении пользователя", e
            );
        }
    }

    @Override
    public Optional<User> findByUsername(String username) {
        String sql = """
                SELECT id, username, password_hash, role, customer_id
                FROM users
                WHERE username = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setString(1, username);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Ошибка при поиске пользователя по логину", e
            );
        }

        return Optional.empty();
    }

    @Override
    public Optional<User> findById(UUID id) {
        String sql = """
                SELECT id, username, password_hash, role, customer_id
                FROM users
                WHERE id = ?
                """;

        try (Connection connection = DatabaseConnection.getConnection();
             PreparedStatement statement = connection.prepareStatement(sql)) {

            statement.setObject(1, id);

            try (ResultSet resultSet = statement.executeQuery()) {
                if (resultSet.next()) {
                    return Optional.of(mapUser(resultSet));
                }
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Ошибка при поиске пользователя по ID", e
            );
        }

        return Optional.empty();
    }

    private User mapUser(ResultSet resultSet) throws SQLException {
        return new User(
                resultSet.getObject("id", UUID.class),
                resultSet.getString("username"),
                resultSet.getString("password_hash"),
                resultSet.getString("role"),
                resultSet.getObject("customer_id", UUID.class)
        );
    }
}
