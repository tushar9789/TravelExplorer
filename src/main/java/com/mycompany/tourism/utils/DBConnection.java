package com.mycompany.tourism.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DBConnection {

    private static final Logger LOGGER =
            Logger.getLogger(DBConnection.class.getName());

    static {
        try {
            Class.forName("org.postgresql.Driver");
        } catch (ClassNotFoundException e) {
            LOGGER.log(
                    Level.SEVERE,
                    "PostgreSQL JDBC Driver not found in classpath!",
                    e
            );
        }
    }

    public static Connection getConnection() throws SQLException {

        String databaseUrl = getEnv("DATABASE_URL");

        if (databaseUrl != null && !databaseUrl.trim().isEmpty()) {

            if (databaseUrl.startsWith("postgres://")) {
                databaseUrl = databaseUrl.replaceFirst(
                        "^postgres://",
                        "jdbc:postgresql://"
                );
            } else if (databaseUrl.startsWith("postgresql://")) {
                databaseUrl = databaseUrl.replaceFirst(
                        "^postgresql://",
                        "jdbc:postgresql://"
                );
            }

            String username = getEnv("DB_USER");
            String password = getEnv("DB_PASSWORD");

            if (username != null && password != null) {
                return DriverManager.getConnection(
                        databaseUrl,
                        username,
                        password
                );
            }

            return DriverManager.getConnection(databaseUrl);
        }

        String host = getEnvOrDefault(
                "DB_HOST",
                "localhost"
        );

        String port = getEnvOrDefault(
                "DB_PORT",
                "5432"
        );

        String database = getEnvOrDefault(
                "DB_NAME",
                "tour_db"
        );

        String username = getEnvOrDefault(
                "DB_USER",
                "postgres"
        );

        String password = getEnvOrDefault(
                "DB_PASSWORD",
                ""
        );

        String jdbcUrl =
                "jdbc:postgresql://"
                        + host
                        + ":"
                        + port
                        + "/"
                        + database;

        return DriverManager.getConnection(
                jdbcUrl,
                username,
                password
        );
    }


    /*
     * Existing project compatibility method.
     *
     * AppContextListener.java calls this method
     * when the web application starts.
     */
    public static void initWebApp(String applicationName) {

        System.out.println(
                "Initializing web application: "
                        + applicationName
        );

        try {
            Class.forName("org.postgresql.Driver");

            System.out.println(
                    "PostgreSQL JDBC Driver initialized successfully."
            );

        } catch (ClassNotFoundException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "Unable to initialize PostgreSQL JDBC Driver.",
                    e
            );
        }
    }


    private static String getEnv(String key) {

        String value = System.getenv(key);

        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }

        return System.getProperty(key);
    }


    private static String getEnvOrDefault(
            String key,
            String defaultValue) {

        String value = getEnv(key);

        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }

        return value;
    }


    public static void main(String[] args) {

        try {

            System.out.println(
                    "Attempting PostgreSQL database connection..."
            );

            try (Connection conn = getConnection()) {

                if (conn != null && !conn.isClosed()) {

                    System.out.println(
                            "✅ PostgreSQL Database Connected Successfully!"
                    );

                    System.out.println(
                            "Database: " + conn.getCatalog()
                    );
                }
            }

        } catch (SQLException e) {

            System.err.println(
                    "❌ PostgreSQL Database Connection Failed!"
            );

            e.printStackTrace();
        }
    }
}