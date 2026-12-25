package com.joysistvi.printingapp.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides JDBC connections to the MySQL database.
 *
 * Version 2 uses printing_db_v2 so it does not conflict with the original
 * Version 1 printing_db database on the same XAMPP server.
 */
public class DbConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/printing_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
