package com.flightmonitor.database;

import com.flightmonitor.config.AppConfig;
import com.flightmonitor.exception.DatabaseException;

import java.io.IOException;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

/**
 * Owns the single JDBC connection URL and is responsible for:
 * 1) handing out {@link Connection} instances to DAOs,
 * 2) initializing the schema on first run.
 *
 * DAOs never build their own JDBC URL - they always go through this class,
 * which is what lets database.url live in config.properties instead of being
 * scattered across the codebase.
 */
public final class DatabaseManager {

    private static final String JDBC_URL = AppConfig.get("database.url");

    private DatabaseManager() {
        // static utility class - no instances
    }

    /** Opens a new connection. Caller is responsible for closing it (try-with-resources). */
    public static Connection getConnection() throws DatabaseException {
        try {
            Connection conn = DriverManager.getConnection(JDBC_URL);
            // Foreign keys are off by default in SQLite; must enable per-connection.
            try (Statement st = conn.createStatement()) {
                st.execute("PRAGMA foreign_keys = ON");
            }
            return conn;
        } catch (SQLException e) {
            throw new DatabaseException("Could not connect to database at " + JDBC_URL, e);
        }
    }

    /**
     * Runs schema.sql against the database. Safe to call on every startup since
     * the schema uses CREATE TABLE IF NOT EXISTS.
     */
    public static void initializeSchema() throws DatabaseException {
        String schemaSql = readSchemaFile();
        try (Connection conn = getConnection(); Statement st = conn.createStatement()) {
            for (String statement : schemaSql.split(";")) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    st.execute(trimmed);
                }
            }
        } catch (SQLException e) {
            throw new DatabaseException("Failed to initialize database schema", e);
        }
    }

    private static String readSchemaFile() throws DatabaseException {
        try (InputStream in = DatabaseManager.class.getClassLoader()
                .getResourceAsStream("database/schema.sql")) {
            if (in == null) {
                throw new DatabaseException("schema.sql not found on classpath");
            }
            return new String(in.readAllBytes(), StandardCharsets.UTF_8);
        } catch (IOException e) {
            throw new DatabaseException("Failed to read schema.sql", e);
        }
    }
}
