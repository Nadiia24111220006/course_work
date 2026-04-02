package com.mobilecompany.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public class DatabaseHandler {
    private static final String URL = "jdbc:sqlserver://localhost:1433;databaseName=MobileCompanyDB;encrypt=true;trustServerCertificate=true;";
    private static final String USER = "sa";
    private static final String PASSWORD = "Admin123";

    public static Connection getConnection() throws SQLException {
        try {

            Class.forName("com.microsoft.sqlserver.jdbc.SQLServerDriver");
        } catch (ClassNotFoundException e) {
            throw new SQLException("Клас драйвера MS SQL не знайдено! Перевір залежності Maven.", e);
        }
        return DriverManager.getConnection(URL, USER, PASSWORD);
    }
}