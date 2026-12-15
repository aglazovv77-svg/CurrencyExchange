package com.gmail.a.glazovv77.config;

import com.zaxxer.hikari.HikariConfig;
import com.zaxxer.hikari.HikariDataSource;

import java.io.File;
import java.sql.Connection;
import java.sql.SQLException;

public class ConnectionManager {

    private static final HikariDataSource HIKARI_DATA_SOURCE;
    private static final String DB_PATH_ENV = "DB_PATH";
    private static final String DB_POOL_SIZE_ENV = "DB_POOL_SIZE";

    static {

            String dbPath = System.getenv(DB_PATH_ENV);

            if (dbPath == null || dbPath.isBlank()) {
                throw new RuntimeException("DB_PATH is not configured");
            }

            String poolSize = System.getenv(DB_POOL_SIZE_ENV);

            if (poolSize == null || poolSize.isBlank()) {
                throw new RuntimeException("DB_POOL_SIZE is not configured");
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

            int maxPoolSize;

            try{
                maxPoolSize = Integer.parseInt(poolSize);
            } catch (NumberFormatException e) {
                throw new RuntimeException("DB_POOL_SIZE must be a valid integer", e);
            }

            hikariConfig.setMaximumPoolSize(maxPoolSize);

            HIKARI_DATA_SOURCE = new HikariDataSource(hikariConfig);
    }

    public static HikariDataSource getHikariDataSource() {
        return HIKARI_DATA_SOURCE;
    }

    public static Connection get() throws SQLException {
        return HIKARI_DATA_SOURCE.getConnection();
    }
}
