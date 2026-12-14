
package ru.hookahrental.repository.jdbc;

import java.io.BufferedReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {
        String resource = "/db/schema.sql";

        try (InputStream input = DatabaseInitializer.class
                .getResourceAsStream(resource)) {

            if (input == null) {
                throw new IllegalStateException(
                        "Файл schema.sql не найден"
                );
            }

            String sql;

            try (BufferedReader reader = new BufferedReader(
                    new InputStreamReader(input, StandardCharsets.UTF_8))) {

                sql = reader.lines()
                        .filter(line -> !line.trim().startsWith("--"))
                        .reduce("", (a, b) -> a + "\n" + b);
            }

            try (Connection connection = DatabaseConnection.getConnection();
                 Statement statement = connection.createStatement()) {

                for (String command : sql.split(";")) {
                    if (!command.isBlank()) {
                        statement.execute(command);
                    }
                }
            }

        } catch (Exception e) {
            throw new RuntimeException(
                    "Ошибка инициализации базы данных", e
            );
        }
    }
}
