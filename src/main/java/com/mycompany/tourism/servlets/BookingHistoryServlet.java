package com.mycompany.tourism.servlets;

import com.mycompany.tourism.utils.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.*;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class BookingHistoryServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // Check login
        HttpSession s = req.getSession(false);

        if (s == null || s.getAttribute("userId") == null) {
            resp.sendRedirect("login.html");
            return;
        }

        int userId = (int) s.getAttribute("userId");

        /*
         * Database columns:
         *
         * bookings.booking_id
         * bookings.user_id
         * bookings.package_id
         *
         * packages.package_id
         */

        String sql =
                "SELECT " +
                        "b.booking_id, " +
                        "b.travelers, " +
                        "b.booking_date, " +
                        "b.total_amount, " +
                        "b.status, " +
                        "b.created_at, " +
                        "p.package_id AS package_id, " +
                        "p.title, " +
                        "p.image, " +
                        "p.duration " +
                        "FROM bookings b " +
                        "JOIN packages p ON b.package_id = p.package_id " +
                        "WHERE b.user_id = ? " +
                        "ORDER BY b.created_at DESC";

        // Find packages already reviewed by this user
        Set<Integer> reviewed = new HashSet<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps2 = conn.prepareStatement(
                     "SELECT package_id FROM reviews WHERE user_id = ?")) {

            ps2.setInt(1, userId);

            try (ResultSet r2 = ps2.executeQuery()) {

                while (r2.next()) {
                    reviewed.add(r2.getInt("package_id"));
                }
            }

        } catch (SQLException ex) {
            // If reviews table doesn't exist, continue normally
            System.out.println("Review check skipped: " + ex.getMessage());
        }

        List<HashMap<String, Object>> bookings = new ArrayList<>();

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, userId);

            try (ResultSet rs = ps.executeQuery()) {

                while (rs.next()) {

                    HashMap<String, Object> m = new HashMap<>();

                    int bookingId = rs.getInt("booking_id");
                    int packageId = rs.getInt("package_id");

                    m.put("id", bookingId);
                    m.put("booking_id", bookingId);

                    m.put("package_id", packageId);

                    m.put("travelers",
                            rs.getInt("travelers"));

                    m.put("booking_date",
                            rs.getDate("booking_date"));

                    m.put("total_amount",
                            rs.getBigDecimal("total_amount"));

                    m.put("status",
                            rs.getString("status"));

                    m.put("created_at",
                            rs.getTimestamp("created_at"));

                    m.put("title",
                            rs.getString("title"));

                    m.put("image",
                            rs.getString("image"));

                    m.put("duration",
                            rs.getString("duration"));

                    m.put("already_reviewed",
                            reviewed.contains(packageId));

                    bookings.add(m);
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException(e);
        }

        req.setAttribute("bookings", bookings);

        req.getRequestDispatcher("bookings.jsp")
                .forward(req, resp);
    }
}