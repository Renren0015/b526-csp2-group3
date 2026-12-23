package com.joysistvi.printingapp.config;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Provides JDBC connections to the MySQL database.
 *
 * This shared group version uses the printing_db database from the
 * original group specification.
 */
public class DbConnection {

    private static final String URL = "jdbc:mysql://localhost:3306/printing_db";
    private static final String USERNAME = "root";
    private static final String PASSWORD = "";

    public Connection connect() throws SQLException {
        return DriverManager.getConnection(URL, USERNAME, PASSWORD);
    }
}
