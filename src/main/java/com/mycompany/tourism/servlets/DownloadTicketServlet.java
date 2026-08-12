package com.mycompany.tourism.servlets;

import com.itextpdf.text.*;
import com.itextpdf.text.pdf.*;
import com.mycompany.tourism.utils.DBConnection;

import jakarta.servlet.ServletException;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.servlet.http.HttpSession;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.sql.*;

public class DownloadTicketServlet extends HttpServlet {

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp)
            throws ServletException, IOException {

        // ==========================================
        // CHECK LOGIN
        // ==========================================

        HttpSession session = req.getSession(false);

        if (session == null || session.getAttribute("userId") == null) {
            resp.sendRedirect("login.html");
            return;
        }

        int userId;

        try {
            userId = ((Number) session.getAttribute("userId")).intValue();
        } catch (Exception e) {
            resp.sendRedirect("login.html");
            return;
        }


        // ==========================================
        // GET BOOKING ID
        // ==========================================

        String bookingIdStr = req.getParameter("booking_id");

        if (bookingIdStr == null || bookingIdStr.trim().isEmpty()) {
            resp.sendRedirect("bookings");
            return;
        }

        int bookingId;

        try {
            bookingId = Integer.parseInt(bookingIdStr);
        } catch (NumberFormatException e) {
            resp.sendRedirect("bookings");
            return;
        }


        // ==========================================
        // SQL QUERY
        //
        // IMPORTANT:
        // bookings.booking_id
        // packages.package_id
        // users.user_id
        // ==========================================

        String sql =
                "SELECT " +
                        "b.booking_id, " +
                        "b.travelers, " +
                        "b.booking_date, " +
                        "b.total_amount, " +
                        "b.status, " +
                        "b.created_at, " +

                        "p.package_id, " +
                        "p.title, " +
                        "p.description, " +
                        "p.duration, " +

                        "u.user_id, " +
                        "u.name, " +
                        "u.email, " +
                        "u.phone " +

                        "FROM bookings b " +

                        "JOIN packages p " +
                        "ON b.package_id = p.package_id " +

                        "JOIN users u " +
                        "ON b.user_id = u.user_id " +

                        "WHERE b.booking_id = ? " +
                        "AND b.user_id = ?";


        // ==========================================
        // DATABASE
        // ==========================================

        try (Connection conn = DBConnection.getConnection();
             PreparedStatement ps = conn.prepareStatement(sql)) {

            ps.setInt(1, bookingId);
            ps.setInt(2, userId);

            try (ResultSet rs = ps.executeQuery()) {

                // ==========================================
                // BOOKING NOT FOUND
                // ==========================================

                if (!rs.next()) {
                    resp.sendRedirect("bookings");
                    return;
                }


                // ==========================================
                // RESPONSE AS PDF DOWNLOAD
                // ==========================================

                resp.setContentType("application/pdf");

                resp.setHeader(
                        "Content-Disposition",
                        "attachment; filename=\"TravelExplorer_Ticket_"
                                + bookingId
                                + ".pdf\""
                );


                // ==========================================
                // CREATE PDF
                // ==========================================

                Document document = new Document(PageSize.A4);

                ByteArrayOutputStream baos =
                        new ByteArrayOutputStream();

                PdfWriter.getInstance(document, baos);

                document.open();


                // ==========================================
                // FONTS
                // ==========================================

                Font titleFont =
                        new Font(
                                Font.FontFamily.HELVETICA,
                                21,
                                Font.BOLD,
                                new BaseColor(75, 0, 130)
                        );

                Font headFont =
                        new Font(
                                Font.FontFamily.HELVETICA,
                                12,
                                Font.BOLD,
                                BaseColor.WHITE
                        );

                Font labelFont =
                        new Font(
                                Font.FontFamily.HELVETICA,
                                10,
                                Font.BOLD,
                                new BaseColor(50, 50, 50)
                        );

                Font valueFont =
                        new Font(
                                Font.FontFamily.HELVETICA,
                                10,
                                Font.NORMAL,
                                new BaseColor(30, 30, 30)
                        );

                Font footFont =
                        new Font(
                                Font.FontFamily.HELVETICA,
                                9,
                                Font.ITALIC,
                                BaseColor.GRAY
                        );


                // ==========================================
                // HEADER / BANNER
                // ==========================================

                PdfPTable banner = new PdfPTable(1);

                banner.setWidthPercentage(100);

                PdfPCell bannerCell =
                        new PdfPCell(
                                new Phrase(
                                        "TravelExplorer - Booking Confirmation",
                                        titleFont
                                )
                        );

                bannerCell.setBackgroundColor(
                        new BaseColor(238, 228, 255)
                );

                bannerCell.setPadding(18);

                bannerCell.setBorder(Rectangle.NO_BORDER);

                bannerCell.setHorizontalAlignment(
                        Element.ALIGN_CENTER
                );

                banner.addCell(bannerCell);

                document.add(banner);

                document.add(Chunk.NEWLINE);


                // ==========================================
                // BOOKING ID BADGE
                // ==========================================

                PdfPTable badge = new PdfPTable(1);

                badge.setWidthPercentage(35);

                badge.setHorizontalAlignment(
                        Element.ALIGN_CENTER
                );

                PdfPCell idCell =
                        new PdfPCell(
                                new Phrase(
                                        "Booking ID: #"
                                                + rs.getInt("booking_id"),
                                        headFont
                                )
                        );

                idCell.setBackgroundColor(
                        new BaseColor(75, 0, 130)
                );

                idCell.setPadding(9);

                idCell.setBorder(Rectangle.NO_BORDER);

                idCell.setHorizontalAlignment(
                        Element.ALIGN_CENTER
                );

                badge.addCell(idCell);

                document.add(badge);

                document.add(Chunk.NEWLINE);


                // ==========================================
                // DETAILS TABLE
                // ==========================================

                PdfPTable details =
                        new PdfPTable(2);

                details.setWidthPercentage(100);

                details.setWidths(
                        new float[]{35f, 65f}
                );

                details.setSpacingBefore(10);


                // Package
                addRow(
                        details,
                        "Package",
                        rs.getString("title"),
                        labelFont,
                        valueFont
                );


                // Description
                String description =
                        rs.getString("description");

                if (description == null ||
                        description.trim().isEmpty()) {

                    description = "N/A";
                }

                addRow(
                        details,
                        "Description",
                        description,
                        labelFont,
                        valueFont
                );


                // Duration
                String duration =
                        rs.getString("duration");

                if (duration == null ||
                        duration.trim().isEmpty()) {

                    duration = "N/A";
                }

                addRow(
                        details,
                        "Duration",
                        duration,
                        labelFont,
                        valueFont
                );


                // Traveler Name
                addRow(
                        details,
                        "Traveler Name",
                        rs.getString("name"),
                        labelFont,
                        valueFont
                );


                // Email
                addRow(
                        details,
                        "Email",
                        rs.getString("email"),
                        labelFont,
                        valueFont
                );


                // Phone
                String phone =
                        rs.getString("phone");

                if (phone == null ||
                        phone.trim().isEmpty()) {

                    phone = "N/A";
                }

                addRow(
                        details,
                        "Phone",
                        phone,
                        labelFont,
                        valueFont
                );


                // Travelers
                addRow(
                        details,
                        "No. of Travelers",
                        String.valueOf(
                                rs.getInt("travelers")
                        ),
                        labelFont,
                        valueFont
                );


                // Travel Date
                Date bookingDate =
                        rs.getDate("booking_date");

                addRow(
                        details,
                        "Travel Date",
                        bookingDate != null
                                ? bookingDate.toString()
                                : "N/A",
                        labelFont,
                        valueFont
                );


                // Booking Created Date
                Timestamp createdAt =
                        rs.getTimestamp("created_at");

                String createdDate = "N/A";

                if (createdAt != null) {
                    createdDate =
                            createdAt.toString();
                }

                addRow(
                        details,
                        "Booking Date",
                        createdDate,
                        labelFont,
                        valueFont
                );


                // Total Amount
                addRow(
                        details,
                        "Total Amount",
                        "Rs. "
                                + rs.getBigDecimal(
                                "total_amount"
                        ),
                        labelFont,
                        valueFont
                );


                // Status
                String status =
                        rs.getString("status");

                if (status == null ||
                        status.trim().isEmpty()) {

                    status = "CONFIRMED";
                }

                addRow(
                        details,
                        "Status",
                        status.toUpperCase(),
                        labelFont,
                        valueFont
                );


                document.add(details);

                document.add(Chunk.NEWLINE);


                // ==========================================
                // FOOTER
                // ==========================================

                PdfPTable footer =
                        new PdfPTable(1);

                footer.setWidthPercentage(100);

                PdfPCell footerCell =
                        new PdfPCell(
                                new Phrase(
                                        "Thank you for choosing TravelExplorer!\n"
                                                + "Support: support@travelexplorer.com | "
                                                + "+91 98765 43210",
                                        footFont
                                )
                        );

                footerCell.setBorder(
                        Rectangle.TOP
                );

                footerCell.setPadding(10);

                footerCell.setHorizontalAlignment(
                        Element.ALIGN_CENTER
                );

                footer.addCell(footerCell);

                document.add(footer);


                // ==========================================
                // CLOSE PDF
                // ==========================================

                document.close();


                // ==========================================
                // SEND PDF TO BROWSER
                // ==========================================

                resp.setContentLength(
                        baos.size()
                );

                resp.getOutputStream()
                        .write(baos.toByteArray());

                resp.getOutputStream()
                        .flush();
            }

        } catch (SQLException | DocumentException e) {

            e.printStackTrace();

            throw new ServletException(
                    "Unable to generate/download ticket.",
                    e
            );
        }
    }


    // ==========================================
    // ADD TABLE ROW
    // ==========================================

    private void addRow(
            PdfPTable table,
            String label,
            String value,
            Font labelFont,
            Font valueFont) {

        BaseColor background =
                new BaseColor(245, 240, 255);

        BaseColor border =
                new BaseColor(200, 190, 220);


        PdfPCell labelCell =
                new PdfPCell(
                        new Phrase(
                                label,
                                labelFont
                        )
                );

        labelCell.setBackgroundColor(
                background
        );

        labelCell.setPadding(8);

        labelCell.setBorderColor(
                border
        );


        PdfPCell valueCell =
                new PdfPCell(
                        new Phrase(
                                value != null
                                        ? value
                                        : "",
                                valueFont
                        )
                );

        valueCell.setPadding(8);

        valueCell.setBorderColor(
                border
        );


        table.addCell(labelCell);

        table.addCell(valueCell);
    }
}