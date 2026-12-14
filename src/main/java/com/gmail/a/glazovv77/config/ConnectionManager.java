package com.gmail.a.glazovv77.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.File;
import java.io.IOException;
import java.io.InputStream;
import java.sql.Connection;
import java.sql.SQLException;
import java.util.Properties;


public class ConnectionManager {

    private static final Properties PROPERTIES = new Properties();
    private static final HikariDataSource HIKARI_DATA_SOURCE;

    static {

        try (InputStream inputStream =
                     ConnectionManager.class
                             .getClassLoader()
                             .getResourceAsStream("application.properties")) {

            if (inputStream == null) {
                throw new RuntimeException("application.properties not found");
            }

            PROPERTIES.load(inputStream);

            String dbPath = PROPERTIES.getProperty("db.path");

            if (dbPath == null || dbPath.isBlank()) {
                throw new RuntimeException("db.path is not configured");
            }

            dbPath = System.getProperty("user.dir")
                    + File.separator
                    + dbPath;

            File dbFile = new File(dbPath);
            File parentDir = dbFile.getParentFile();

            if (parentDir != null && !parentDir.exists()
                    && !parentDir.mkdirs()) {
                throw new RuntimeException("Failed to create directory: " + parentDir);
            }

            String url = "jdbc:sqlite:" + dbPath;

            HikariConfig hikariConfig = new HikariConfig();

            hikariConfig.setJdbcUrl(url);
            hikariConfig.setDriverClassName("org.sqlite.JDBC");
            hikariConfig.setMaximumPoolSize(Integer.parseInt("db.pool.size"));

            HIKARI_DATA_SOURCE = new HikariDataSource(hikariConfig);

        } catch (IOException e) {
            throw new RuntimeException(e);
        }
    }

    public static HikariDataSource getHikariDataSource() {
        return HIKARI_DATA_SOURCE;
    }

    public static Connection get() throws SQLException {
        return HIKARI_DATA_SOURCE.getConnection();
    }
}
