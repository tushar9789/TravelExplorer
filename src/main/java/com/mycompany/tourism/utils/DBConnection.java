package com.mycompany.tourism.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DBConnection {

    public static Connection getConnection() throws SQLException {

        String url = "jdbc:mysql://localhost:3306/tour_db";
        String username = "root";
        String password = "Tushar";

        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("MySQL JDBC Driver nahi mila!", e);
        }

        return DriverManager.getConnection(url, username, password);
    }

    public static void main(String[] args) {

        try {
            Connection connection = getConnection();

            if (connection != null) {
                System.out.println("Database Connected Successfully!");
                connection.close();
            }

        } catch (SQLException e) {
            e.printStackTrace();
        }
    }
}