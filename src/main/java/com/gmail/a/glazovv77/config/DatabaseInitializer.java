package com.gmail.a.glazovv77.config;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;

public class DatabaseInitializer {

    public static void initialize() {

        try (Connection connection = ConnectionManager.get();
             Statement statement = connection.createStatement()) {

            if (databaseAlreadyCreated(connection)) {
                return;
            }

            executeSqlFile("scripts/schema.sql", statement);
            executeSqlFile("scripts/data.sql", statement);

        } catch (SQLException | IOException e) {
            throw new RuntimeException(e);
        }
    }

    private static void executeSqlFile(String fileName, Statement statement)
            throws IOException, SQLException {

        try (InputStream inputStream = DatabaseInitializer.class
                .getClassLoader().getResourceAsStream(fileName)) {

            if (inputStream == null) {
                throw new RuntimeException(fileName + " not found");
            }

            String sql = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);

            for (String query : sql.split(";")) {

                if (!query.isBlank()) {
                    statement.execute(query);
                }
            }
        }
    }

    private static boolean databaseAlreadyCreated(Connection connection) {

        try (Statement statement = connection.createStatement()) {
            statement.execute("SELECT 1 FROM currencies LIMIT 1");

            return true;

        } catch (SQLException e) {
            return false;
        }
    }
}
