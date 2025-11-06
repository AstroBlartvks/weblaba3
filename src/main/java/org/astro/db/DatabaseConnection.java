package org.astro.db;

import jakarta.annotation.PostConstruct;
import jakarta.annotation.PreDestroy;
import jakarta.enterprise.context.ApplicationScoped;
import jakarta.inject.Named;

import java.io.Serializable;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

@Named
@ApplicationScoped
public class DatabaseConnection implements Serializable {
    private static final String DB_URL = "jdbc:postgresql://localhost:5432/postgres";
    private static final String DB_USER = "postgres";
    private static final String DB_PASSWORD = "postgres";

    @PostConstruct
    public void init() {
        try {
            Class.forName("org.postgresql.Driver");
            System.out.println("PostgreSQL Driver loaded successfully");
            try (Connection conn = getConnection()) {
                System.out.println("Database connection test successful to: " + DB_URL);
            } catch (SQLException e) {
                System.err.println("Database connection test failed: " + e.getMessage());
            }
        } catch (ClassNotFoundException e) {
            throw new RuntimeException("PostgreSQL Driver not found", e);
        }
    }

    public Connection getConnection() throws SQLException {
        return DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);
    }

    @PreDestroy
    public void destroy() {
        System.out.println("DatabaseConnection destroyed");
    }
}
