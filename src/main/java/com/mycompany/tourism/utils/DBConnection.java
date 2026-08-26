package com.mycompany.tourism.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DBConnection {

    private static final Logger LOGGER =
            Logger.getLogger(DBConnection.class.getName());

    // Initialize PostgreSQL JDBC Driver
    static {
        try {
            Class.forName("org.postgresql.Driver");

            LOGGER.info(
                    "PostgreSQL JDBC Driver initialized successfully."
            );

        } catch (ClassNotFoundException e) {

            LOGGER.log(
                    Level.SEVERE,
                    "PostgreSQL JDBC Driver not found in classpath!",
                    e
            );
        }
    }


    /**
     * Creates PostgreSQL database connection.
     *
     * Render:
     * DATABASE_URL
     *
     * Local:
     * DB_HOST
     * DB_PORT
     * DB_NAME
     * DB_USER
     * DB_PASSWORD
     */
    public static Connection getConnection() throws SQLException {

        // =========================================================
        // 1. RENDER POSTGRESQL CONNECTION
        // =========================================================

        String databaseUrl = getEnv("DATABASE_URL");

        if (databaseUrl != null && !databaseUrl.trim().isEmpty()) {

            databaseUrl = databaseUrl.trim();

            /*
             * Render URL format:
             *
             * postgresql://username:password@host/database
             *
             * Convert it to:
             *
             * jdbc:postgresql://host:5432/database
             */

            String url = databaseUrl
                    .replaceFirst("^postgresql://", "")
                    .replaceFirst("^postgres://", "");

            int atIndex = url.lastIndexOf("@");
            int slashIndex = url.indexOf("/", atIndex);

            if (atIndex == -1 || slashIndex == -1) {

                throw new SQLException(
                        "Invalid DATABASE_URL format."
                );
            }

            String credentials = url.substring(
                    0,
                    atIndex
            );

            String host = url.substring(
                    atIndex + 1,
                    slashIndex
            );

            String database = url.substring(
                    slashIndex + 1
            );

            int colonIndex = credentials.indexOf(":");

            if (colonIndex == -1) {

                throw new SQLException(
                        "Invalid DATABASE_URL credentials format."
                );
            }

            String username = credentials.substring(
                    0,
                    colonIndex
            );

            String password = credentials.substring(
                    colonIndex + 1
            );

            /*
             * If Render URL already contains a port,
             * don't add another one.
             */
            String jdbcUrl;

            if (host.contains(":")) {

                jdbcUrl =
                        "jdbc:postgresql://"
                                + host
                                + "/"
                                + database;

            } else {

                jdbcUrl =
                        "jdbc:postgresql://"
                                + host
                                + ":5432/"
                                + database;
            }

            LOGGER.info(
                    "Connecting to PostgreSQL database: "
                            + database
            );

            return DriverManager.getConnection(
                    jdbcUrl,
                    username,
                    password
            );
        }


        // =========================================================
        // 2. LOCAL POSTGRESQL CONNECTION
        // =========================================================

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

        LOGGER.info(
                "Connecting to local PostgreSQL database: "
                        + database
        );

        return DriverManager.getConnection(
                jdbcUrl,
                username,
                password
        );
    }


    /**
     * Existing project compatibility method.
     * Called by AppContextListener.
     */
    public static void initWebApp(String applicationName) {

        System.out.println(
                "Initializing web application: "
                        + applicationName
        );

        try {

            Class.forName(
                    "org.postgresql.Driver"
            );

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


    /**
     * Reads environment variable first,
     * then Java system property.
     */
    private static String getEnv(String key) {

        String value = System.getenv(key);

        if (value != null && !value.trim().isEmpty()) {
            return value.trim();
        }

        return System.getProperty(key);
    }


    /**
     * Gets environment variable or default value.
     */
    private static String getEnvOrDefault(
            String key,
            String defaultValue) {

        String value = getEnv(key);

        if (value == null || value.trim().isEmpty()) {
            return defaultValue;
        }

        return value;
    }


    /**
     * Test database connection.
     */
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
                            "Database: "
                                    + conn.getCatalog()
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