package com.mycompany.tourism.utils;

import java.io.BufferedReader;
import java.io.File;
import java.io.FileReader;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.net.URI;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;
import java.util.logging.Level;
import java.util.logging.Logger;

public class DBConnection {

    private static final Logger LOGGER = Logger.getLogger(DBConnection.class.getName());
    private static final Map<String, String> CONFIG_VARS = new HashMap<>();

    static {
        // 1. Register Driver
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            LOGGER.log(Level.SEVERE, "MySQL JDBC Driver not found in classpath!", e);
        }

        // 2. Load configurations from classpath properties (packaged inside WAR/Tomcat)
        loadClasspathProperties();

        // 3. Load configurations from .env files
        loadDotEnv(null);
    }

    /**
     * Called by AppContextListener on webapp startup to pass ServletContext real path.
     */
    public static void initWebApp(String webAppRealPath) {
        if (webAppRealPath != null) {
            loadDotEnv(webAppRealPath);
        }
    }

    /**
     * Reads db.properties from classpath (WEB-INF/classes) so Tomcat always has defaults.
     */
    private static void loadClasspathProperties() {
        try (InputStream in = DBConnection.class.getClassLoader().getResourceAsStream("db.properties")) {
            if (in != null) {
                Properties props = new Properties();
                props.load(in);
                for (String name : props.stringPropertyNames()) {
                    String val = props.getProperty(name);
                    if (val != null && !val.trim().isEmpty()) {
                        CONFIG_VARS.put(name.trim(), val.trim());
                    }
                }
                LOGGER.info("📦 Loaded default database config from classpath db.properties");
            }
        } catch (Exception e) {
            LOGGER.warning("Could not read classpath db.properties: " + e.getMessage());
        }
    }

    /**
     * Reads .env file from candidate locations.
     */
    private static void loadDotEnv(String extraPath) {
        File[] candidatePaths = new File[] {
            extraPath != null ? new File(extraPath, ".env") : null,
            extraPath != null ? new File(extraPath, "WEB-INF/.env") : null,
            new File(".env"),
            new File("../.env"),
            new File("../../.env"),
            new File(System.getProperty("user.dir"), ".env")
        };

        for (File envFile : candidatePaths) {
            if (envFile != null && envFile.exists() && envFile.isFile()) {
                try (BufferedReader reader = new BufferedReader(new FileReader(envFile))) {
                    String line;
                    while ((line = reader.readLine()) != null) {
                        line = line.trim();
                        if (line.isEmpty() || line.startsWith("#") || line.startsWith(";")) {
                            continue;
                        }
                        int eqIdx = line.indexOf('=');
                        if (eqIdx > 0) {
                            String key = line.substring(0, eqIdx).trim();
                            String val = line.substring(eqIdx + 1).trim();
                            if ((val.startsWith("\"") && val.endsWith("\"")) ||
                                (val.startsWith("'") && val.endsWith("'"))) {
                                val = val.substring(1, val.length() - 1);
                            }
                            CONFIG_VARS.put(key, val);
                        }
                    }
                    LOGGER.info("📄 Loaded environment variables from: " + envFile.getAbsolutePath());
                    break;
                } catch (Exception e) {
                    LOGGER.warning("Could not read .env file: " + e.getMessage());
                }
            }
        }
    }

    public static Connection getConnection() throws SQLException {
        // 1. Check for complete Database URL / URI
        String dbUrlEnv = getEnv("DATABASE_URL", "MYSQL_URL", "DB_URL", "JDBC_DATABASE_URL");

        if (dbUrlEnv != null && !dbUrlEnv.trim().isEmpty()) {
            dbUrlEnv = dbUrlEnv.trim();

            // Format 1: Standard mysql://user:password@host:port/database (Railway, Render, Heroku)
            if (dbUrlEnv.startsWith("mysql://") || dbUrlEnv.startsWith("mariadb://")) {
                try {
                    String dummyUriStr = "http://" + dbUrlEnv.substring(dbUrlEnv.indexOf("://") + 3);
                    URI uri = new URI(dummyUriStr);

                    String host = uri.getHost();
                    int port = (uri.getPort() > 0) ? uri.getPort() : 3306;
                    String path = uri.getPath();
                    String dbName = (path != null && path.length() > 1) ? path.substring(1) : "tour_db";

                    if (dbName.contains("?")) {
                        dbName = dbName.substring(0, dbName.indexOf("?"));
                    }

                    String username = null;
                    String password = null;
                    String userInfo = uri.getUserInfo();
                    if (userInfo != null) {
                        String[] parts = userInfo.split(":", 2);
                        username = parts[0];
                        if (parts.length > 1) {
                            password = parts[1];
                        }
                    }

                    if (username == null || username.trim().isEmpty()) {
                        username = getEnv("DB_USER", "DB_USERNAME", "MYSQLUSER", "root");
                    }
                    if (password == null) {
                        password = getEnv("DB_PASSWORD", "MYSQLPASSWORD", "Tushar");
                    }

                    String sslParam = "false";
                    String sslEnv = getEnv("DB_SSL", "MYSQL_SSL", null);
                    if ("true".equalsIgnoreCase(sslEnv) || "REQUIRED".equalsIgnoreCase(sslEnv)) {
                        sslParam = "true";
                    }

                    String jdbcUrl = "jdbc:mysql://" + host + ":" + port + "/" + dbName
                            + "?useSSL=" + sslParam + "&allowPublicKeyRetrieval=true&autoReconnect=true&serverTimezone=UTC&characterEncoding=UTF-8";

                    return DriverManager.getConnection(jdbcUrl, username, password != null ? password : "");
                } catch (Exception e) {
                    LOGGER.log(Level.WARNING, "Failed to parse DATABASE_URL as URI, trying as direct JDBC URL: " + e.getMessage());
                }
            }

            // Format 2: Direct JDBC URL
            if (dbUrlEnv.startsWith("jdbc:mysql://") || dbUrlEnv.startsWith("jdbc:mariadb://")) {
                String username = getEnv("DB_USER", "DB_USERNAME", "MYSQLUSER", "root");
                String password = getEnv("DB_PASSWORD", "MYSQLPASSWORD", "Tushar");

                String jdbcUrl = dbUrlEnv;
                if (!jdbcUrl.contains("allowPublicKeyRetrieval")) {
                    jdbcUrl += (jdbcUrl.contains("?") ? "&" : "?") + "allowPublicKeyRetrieval=true&autoReconnect=true&serverTimezone=UTC&characterEncoding=UTF-8";
                }
                return DriverManager.getConnection(jdbcUrl, username, password);
            }
        }

        // 2. Individual Environment Variables with guaranteed safe defaults
        String host = getEnv("DB_HOST", "MYSQLHOST", "localhost");
        String port = getEnv("DB_PORT", "MYSQLPORT", "3306");
        String dbName = getEnv("DB_NAME", "MYSQLDATABASE", "tour_db");
        String username = getEnv("DB_USER", "DB_USERNAME", "MYSQLUSER", "root");
        String password = getEnv("DB_PASSWORD", "MYSQLPASSWORD", "Tushar");

        if (username == null || username.trim().isEmpty()) {
            username = "root";
        }
        if (password == null) {
            password = "Tushar";
        }

        String sslParam = "false";
        String sslEnv = getEnv("DB_SSL", "MYSQL_SSL", null);
        if ("true".equalsIgnoreCase(sslEnv) || "REQUIRED".equalsIgnoreCase(sslEnv)) {
            sslParam = "true";
        }

        String jdbcUrl = "jdbc:mysql://" + host + ":" + port + "/" + dbName
                + "?useSSL=" + sslParam + "&allowPublicKeyRetrieval=true&autoReconnect=true&serverTimezone=UTC&characterEncoding=UTF-8";

        return DriverManager.getConnection(jdbcUrl, username, password);
    }

    /**
     * Reads parameter prioritizing:
     * 1. System Properties (-Dkey=value)
     * 2. OS Environment Variables
     * 3. .env / db.properties Configuration Map
     */
    public static String getEnv(String... keys) {
        for (String key : keys) {
            if (key == null) continue;

            // 1. Check System Property (-Dkey=value)
            String sysProp = System.getProperty(key);
            if (sysProp != null && !sysProp.trim().isEmpty()) {
                return sysProp.trim();
            }

            // 2. Check OS Environment Variable
            String envVal = System.getenv(key);
            if (envVal != null && !envVal.trim().isEmpty()) {
                return envVal.trim();
            }

            // 3. Check loaded properties / .env
            String configVal = CONFIG_VARS.get(key);
            if (configVal != null && !configVal.trim().isEmpty()) {
                return configVal.trim();
            }
        }
        return null;
    }

    public static String getEnv(String key1, String key2, String defaultValue) {
        String val = getEnv(key1, key2);
        return (val != null && !val.trim().isEmpty()) ? val : defaultValue;
    }

    public static void main(String[] args) {
        try {
            System.out.println("Attempting database connection...");
            try (Connection conn = getConnection()) {
                if (conn != null && !conn.isClosed()) {
                    System.out.println("✅ Database Connected Successfully! Catalog: " + conn.getCatalog());
                }
            }
        } catch (SQLException e) {
            System.err.println("❌ Database Connection Failed: " + e.getMessage());
            e.printStackTrace();
        }
    }
}