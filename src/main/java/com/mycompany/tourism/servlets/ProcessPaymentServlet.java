package com.mycompany.tourism.servlets;

import com.mycompany.tourism.utils.DBConnection;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;

import java.io.IOException;
import java.sql.*;

public class ProcessPaymentServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect("login.html");
            return;
        }

        String bookingIdParam = req.getParameter("booking_id");

        if (bookingIdParam == null || bookingIdParam.trim().isEmpty()) {
            resp.sendRedirect("bookings");
            return;
        }

        int bookingId;

        try {
            bookingId = Integer.parseInt(bookingIdParam);
        } catch (NumberFormatException e) {
            resp.sendRedirect("bookings");
            return;
        }

        int userId = (int) session.getAttribute("userId");

        String paymentMethod = req.getParameter("payment_method");

        String sql =
                "UPDATE bookings " +
                        "SET status = 'paid' " +
                        "WHERE booking_id = ? AND user_id = ?";

        try (Connection con = DBConnection.getConnection();
             PreparedStatement ps = con.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ps.setInt(2, userId);

            int rows = ps.executeUpdate();

            if (rows > 0) {

                // Payment successful
                resp.sendRedirect("payment-success.jsp?booking_id=" + bookingId);

            } else {

                // Booking not found / doesn't belong to user
                resp.sendRedirect("bookings");
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Payment processing failed.", e);
        }
    }
}