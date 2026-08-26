package com.mycompany.tourism.servlets;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.*;
import java.io.IOException;

public class DestinationDetailsServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        String idStr = req.getParameter("id");
        if (idStr != null && !idStr.trim().isEmpty()) {
            resp.sendRedirect("booking.jsp?id=" + idStr.trim());
        } else {
            resp.sendRedirect("destinations");
        }
    }
}