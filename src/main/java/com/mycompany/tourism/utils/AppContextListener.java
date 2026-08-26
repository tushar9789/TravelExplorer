package com.mycompany.tourism.utils;

import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;

import java.sql.*;
import java.util.HashSet;
import java.util.Set;
import java.util.logging.Level;
import java.util.logging.Logger;

@WebListener
public class AppContextListener implements ServletContextListener {

    private static final Logger LOGGER =
            Logger.getLogger(AppContextListener.class.getName());

    @Override
    public void contextInitialized(ServletContextEvent sce) {

        LOGGER.info("==================================================");
        LOGGER.info("🚀 TravelExplorer Application Initializing...");
        LOGGER.info("==================================================");

        try {
            String realPath = sce.getServletContext().getRealPath("/");
            DBConnection.initWebApp(realPath);
        } catch (Exception e) {
            LOGGER.warning("WebApp initialization notice: " + e.getMessage());
        }

        try (Connection conn = DBConnection.getConnection()) {

            if (conn != null) {

                LOGGER.info("✅ Connected to Database: " + conn.getCatalog());

                migrateAndInitSchema(conn);
            }

        } catch (SQLException e) {

            LOGGER.log(
                    Level.WARNING,
                    "⚠️ Database connection not ready on startup: "
                            + e.getMessage()
                            + " (Tables will be created/accessed on first user request once DB is online)"
            );
        }
    }

    /**
     * Creates missing tables and columns for PostgreSQL.
     */
    public static void migrateAndInitSchema(Connection conn) {

        try (Statement stmt = conn.createStatement()) {

            DatabaseMetaData meta = conn.getMetaData();
            String catalog = conn.getCatalog();

            // ============================================================
            // 1. USERS TABLE
            // ============================================================

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS users (" +
                            "user_id SERIAL PRIMARY KEY, " +
                            "name VARCHAR(100) NOT NULL, " +
                            "email VARCHAR(100) NOT NULL UNIQUE, " +
                            "phone VARCHAR(20), " +
                            "password VARCHAR(255) NOT NULL, " +
                            "is_admin BOOLEAN DEFAULT FALSE, " +
                            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                            ")"
            );

            Set<String> userCols =
                    getColumns(meta, catalog, "users");

            if (!userCols.contains("is_admin")) {

                LOGGER.info(
                        "🔄 Adding missing column 'is_admin' to 'users' table..."
                );

                stmt.executeUpdate(
                        "ALTER TABLE users " +
                                "ADD COLUMN is_admin BOOLEAN DEFAULT FALSE"
                );
            }

            if (!userCols.contains("phone")) {

                LOGGER.info(
                        "🔄 Adding missing column 'phone' to 'users' table..."
                );

                stmt.executeUpdate(
                        "ALTER TABLE users " +
                                "ADD COLUMN phone VARCHAR(20)"
                );
            }

            if (!userCols.contains("created_at")) {

                LOGGER.info(
                        "🔄 Adding missing column 'created_at' to 'users' table..."
                );

                stmt.executeUpdate(
                        "ALTER TABLE users " +
                                "ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                );
            }

            // ============================================================
            // 2. PACKAGES TABLE
            // ============================================================

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS packages (" +
                            "package_id SERIAL PRIMARY KEY, " +
                            "title VARCHAR(150) NOT NULL, " +
                            "description TEXT NOT NULL, " +
                            "short_desc VARCHAR(255), " +
                            "price DECIMAL(10,2) NOT NULL, " +
                            "image VARCHAR(255) DEFAULT 'goa.jpg', " +
                            "duration VARCHAR(50) DEFAULT 'N/A', " +
                            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                            ")"
            );

            Set<String> pkgCols =
                    getColumns(meta, catalog, "packages");

            if (!pkgCols.contains("short_desc")) {

                LOGGER.info(
                        "🔄 Adding missing column 'short_desc' to 'packages' table..."
                );

                stmt.executeUpdate(
                        "ALTER TABLE packages " +
                                "ADD COLUMN short_desc VARCHAR(255)"
                );
            }

            if (!pkgCols.contains("duration")) {

                LOGGER.info(
                        "🔄 Adding missing column 'duration' to 'packages' table..."
                );

                stmt.executeUpdate(
                        "ALTER TABLE packages " +
                                "ADD COLUMN duration VARCHAR(50) DEFAULT 'N/A'"
                );
            }

            if (!pkgCols.contains("created_at")) {

                LOGGER.info(
                        "🔄 Adding missing column 'created_at' to 'packages' table..."
                );

                stmt.executeUpdate(
                        "ALTER TABLE packages " +
                                "ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                );
            }

            // ============================================================
            // 3. BOOKINGS TABLE
            // ============================================================

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS bookings (" +
                            "booking_id SERIAL PRIMARY KEY, " +
                            "user_id INT NOT NULL, " +
                            "package_id INT NOT NULL, " +
                            "travelers INT NOT NULL DEFAULT 1, " +
                            "booking_date DATE NOT NULL, " +
                            "total_amount DECIMAL(10,2) NOT NULL, " +
                            "status VARCHAR(30) DEFAULT 'confirmed', " +
                            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                            ")"
            );

            Set<String> bkCols =
                    getColumns(meta, catalog, "bookings");

            if (!bkCols.contains("created_at")) {

                LOGGER.info(
                        "🔄 Adding missing column 'created_at' to 'bookings' table..."
                );

                stmt.executeUpdate(
                        "ALTER TABLE bookings " +
                                "ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                );
            }

            if (!bkCols.contains("status")) {

                LOGGER.info(
                        "🔄 Adding missing column 'status' to 'bookings' table..."
                );

                stmt.executeUpdate(
                        "ALTER TABLE bookings " +
                                "ADD COLUMN status VARCHAR(30) DEFAULT 'confirmed'"
                );
            }

            // ============================================================
            // 4. REVIEWS TABLE
            // ============================================================

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS reviews (" +
                            "review_id SERIAL PRIMARY KEY, " +
                            "user_id INT NOT NULL, " +
                            "package_id INT NOT NULL, " +
                            "rating INT NOT NULL CHECK (rating >= 1 AND rating <= 5), " +
                            "comment TEXT, " +
                            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                            ")"
            );

            Set<String> revCols =
                    getColumns(meta, catalog, "reviews");

            if (!revCols.contains("created_at")) {

                LOGGER.info(
                        "🔄 Adding missing column 'created_at' to 'reviews' table..."
                );

                stmt.executeUpdate(
                        "ALTER TABLE reviews " +
                                "ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                );
            }

            // ============================================================
            // 5. CONTACTS TABLE
            // ============================================================

            stmt.executeUpdate(
                    "CREATE TABLE IF NOT EXISTS contacts (" +
                            "contact_id SERIAL PRIMARY KEY, " +
                            "name VARCHAR(100) NOT NULL, " +
                            "email VARCHAR(100) NOT NULL, " +
                            "subject VARCHAR(200) NOT NULL, " +
                            "message TEXT NOT NULL, " +
                            "created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP" +
                            ")"
            );

            Set<String> contCols =
                    getColumns(meta, catalog, "contacts");

            if (!contCols.contains("created_at")) {

                LOGGER.info(
                        "🔄 Adding missing column 'created_at' to 'contacts' table..."
                );

                stmt.executeUpdate(
                        "ALTER TABLE contacts " +
                                "ADD COLUMN created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP"
                );
            }

            // ============================================================
            // 6. ADMIN USER
            // ============================================================

            try {

                String checkAdmin =
                        "SELECT COUNT(*) FROM users WHERE email = ?";

                try (PreparedStatement ps =
                             conn.prepareStatement(checkAdmin)) {

                    ps.setString(
                            1,
                            "admin@travelexplorer.com"
                    );

                    try (ResultSet rs = ps.executeQuery()) {

                        if (rs.next() && rs.getInt(1) == 0) {

                            String insertAdmin =
                                    "INSERT INTO users " +
                                            "(name, email, phone, password, is_admin) " +
                                            "VALUES (?, ?, ?, ?, ?)";

                            try (PreparedStatement insert =
                                         conn.prepareStatement(insertAdmin)) {

                                insert.setString(
                                        1,
                                        "Admin User"
                                );

                                insert.setString(
                                        2,
                                        "admin@travelexplorer.com"
                                );

                                insert.setString(
                                        3,
                                        "+91 98765 43210"
                                );

                                insert.setString(
                                        4,
                                        "240be518fabd2724ddb6f04eeb1da5967448d7e831c08c8fa822809f74c720a9"
                                );

                                insert.setBoolean(
                                        5,
                                        true
                                );

                                insert.executeUpdate();

                                LOGGER.info(
                                        "✅ Default admin user created."
                                );
                            }

                        } else {

                            try (PreparedStatement update =
                                         conn.prepareStatement(
                                                 "UPDATE users " +
                                                         "SET is_admin = TRUE " +
                                                         "WHERE email = ?"
                                         )) {

                                update.setString(
                                        1,
                                        "admin@travelexplorer.com"
                                );

                                update.executeUpdate();
                            }

                            LOGGER.info(
                                    "✅ Admin user already exists."
                            );
                        }
                    }
                }

            } catch (Exception e) {

                LOGGER.warning(
                        "Admin user seed notice: "
                                + e.getMessage()
                );
            }

            // ============================================================
            // 7. DEFAULT PACKAGES
            // ============================================================

            try (ResultSet rs =
                         stmt.executeQuery(
                                 "SELECT COUNT(*) FROM packages"
                         )) {

                if (rs.next() && rs.getInt(1) == 0) {

                    LOGGER.info(
                            "🌱 Seeding default travel packages..."
                    );

                    String insertPackages =
                            "INSERT INTO packages " +
                                    "(package_id, title, description, short_desc, price, image, duration) VALUES " +

                                    "(1, 'Goa Beach Vacation', " +
                                    "'Experience sunny beaches, vibrant nightlife, historic architecture and coastal seafood in Goa.', " +
                                    "'Beaches, fun and relaxation await you in India''s party capital.', " +
                                    "8999.00, 'goa.jpg', '4 Days, 3 Nights'), " +

                                    "(2, 'Romantic Paris Getaway', " +
                                    "'Discover the magic of Paris with the Eiffel Tower, Louvre, Seine cruises and French cuisine.', " +
                                    "'Experience the city of love and lights with unforgettable moments.', " +
                                    "49999.00, 'paris.jpg', '6 Days, 5 Nights'), " +

                                    "(3, 'Swiss Alps Explorer', " +
                                    "'Marvel at snow-capped peaks, scenic alpine trains, pristine lakes and mountain villages.', " +
                                    "'Enjoy scenic beauty and alpine adventures in the heart of Europe.', " +
                                    "79999.00, 'swiss.jpg', '7 Days, 6 Nights'), " +

                                    "(4, 'Manali Mountain Escape', " +
                                    "'Breathtaking Himalayan valleys, snow adventures at Solang Valley and pine valleys.', " +
                                    "'Escape to the majestic Himalayas with snow, adventure and valleys.', " +
                                    "12499.00, 'manali.jpg', '5 Days, 4 Nights'), " +

                                    "(5, 'Kerala Backwaters & Serenity', " +
                                    "'Unwind in traditional houseboats on Alleppey backwaters and lush tea gardens of Munnar.', " +
                                    "'Lush greenery, peaceful houseboats and misty hill stations.', " +
                                    "15999.00, 'Kerela.jpg', '5 Days, 4 Nights')";

                    stmt.executeUpdate(insertPackages);

                    LOGGER.info(
                            "✅ Default travel packages created."
                    );
                }
            }

            // ============================================================
            // FINAL SUCCESS
            // ============================================================

            LOGGER.info(
                    "=================================================="
            );

            LOGGER.info(
                    "✅ Database schema migrated and validated successfully!"
            );

            LOGGER.info(
                    "=================================================="
            );

        } catch (SQLException e) {

            LOGGER.log(
                    Level.WARNING,
                    "❌ Error during schema migration: "
                            + e.getMessage(),
                    e
            );
        }
    }

    // ================================================================
    // GET TABLE COLUMNS
    // ================================================================

    private static Set<String> getColumns(
            DatabaseMetaData meta,
            String catalog,
            String tableName) {

        Set<String> cols = new HashSet<>();

        try (ResultSet rs =
                     meta.getColumns(
                             catalog,
                             null,
                             tableName,
                             "%"
                     )) {

            while (rs.next()) {

                cols.add(
                        rs.getString("COLUMN_NAME")
                                .toLowerCase()
                );
            }

        } catch (SQLException e) {

            LOGGER.warning(
                    "Could not inspect columns for table "
                            + tableName
                            + ": "
                            + e.getMessage()
            );
        }

        return cols;
    }

    @Override
    public void contextDestroyed(
            ServletContextEvent sce) {

        LOGGER.info(
                "🛑 TravelExplorer Application Shutting Down."
        );
    }
}