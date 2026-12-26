package com.justin.eventops.util;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

public final class MySQLUtil {
    private static final String URL =
            "jdbc:mysql://localhost:3306/eventops_db?useSSL=false&serverTimezone=Asia/Jakarta&allowPublicKeyRetrieval=true";
    private static final String USER = "root";
    private static final String PASS = "1234";

    static {
        try {
            Class.forName("com.mysql.cj.jdbc.Driver");
        } catch (ClassNotFoundException e) {
            throw new IllegalStateException("MySQL JDBC Driver tidak ditemukan di lib/", e);
        }
    }

    private MySQLUtil() {}

    public static Connection createConnection() throws SQLException {
        return DriverManager.getConnection(URL, USER, PASS);
    }
}