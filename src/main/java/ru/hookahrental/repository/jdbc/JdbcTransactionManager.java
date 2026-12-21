package ru.hookahrental.repository.jdbc;

import java.sql.Connection;
import java.sql.SQLException;

public class JdbcTransactionManager {

    @FunctionalInterface
    public interface TransactionWork<T> {
        T execute(Connection connection) throws SQLException;
    }

    public <T> T execute(TransactionWork<T> work) {

        try (Connection connection = DatabaseConnection.getConnection()) {

            connection.setAutoCommit(false);

            try {
                T result = work.execute(connection);

                connection.commit();

                return result;

            } catch (Exception e) {

                try {
                    connection.rollback();
                } catch (SQLException rollbackError) {
                    e.addSuppressed(rollbackError);
                }

                if (e instanceof RuntimeException runtimeException) {
                    throw runtimeException;
                }

                throw new RuntimeException(
                        "Ошибка выполнения транзакции", e);
            }

        } catch (SQLException e) {
            throw new RuntimeException(
                    "Ошибка подключения к базе данных", e);
        }
    }
}
