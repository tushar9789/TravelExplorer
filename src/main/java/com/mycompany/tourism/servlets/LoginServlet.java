package com.mycompany.tourism.servlets;

import com.mycompany.tourism.utils.DBConnection;
import com.mycompany.tourism.utils.PasswordUtil;
import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

public class LoginServlet extends HttpServlet {

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String usernameOrEmail = req.getParameter("email");
        String password = req.getParameter("password");

        if (usernameOrEmail == null || usernameOrEmail.trim().isEmpty() ||
            password == null || password.trim().isEmpty()) {
            resp.sendRedirect("login.html?error=1");
            return;
        }

        usernameOrEmail = usernameOrEmail.trim();
        String hash = PasswordUtil.hashPassword(password);

        String sql = "SELECT user_id, name, email, is_admin " +
                     "FROM users " +
                     "WHERE (name = ? OR email = ?) AND password = ?";

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setString(1, usernameOrEmail);
            ps.setString(2, usernameOrEmail);
            ps.setString(3, hash);

            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    HttpSession session = req.getSession(true);

                    int userId = rs.getInt("user_id");
                    String name = rs.getString("name");
                    String email = rs.getString("email");
                    boolean isAdmin = rs.getBoolean("is_admin");

                    session.setAttribute("userId", userId);
                    session.setAttribute("userName", name);
                    session.setAttribute("email", email);
                    session.setAttribute("isAdmin", isAdmin);

                    if (isAdmin) {
                        resp.sendRedirect("admin-dashboard");
                    } else {
                        resp.sendRedirect("destinations");
                    }
                } else {
                    resp.sendRedirect("login.html?error=1");
                }
            }

        } catch (SQLException e) {
            e.printStackTrace();
            throw new ServletException("Database error during login.", e);
        }
    }
}