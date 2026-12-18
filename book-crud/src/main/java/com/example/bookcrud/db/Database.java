package com.example.bookcrud.db;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;
import java.sql.Statement;

public class Database {

    private static String url = "jdbc:postgresql://localhost:5432/bookdb";
    private static String user = "postgres";
    private static String password = "2507";

    public static void configure(String newUrl, String newUser, String newPassword) {
        url = newUrl;
        user = newUser;
        password = newPassword;
    }

    public static Connection getConnection() throws SQLException {
        return DriverManager.getConnection(url, user, password);
    }

    public static void initSchema() {
        try (Connection conn = getConnection();
             Statement stmt = conn.createStatement();
             InputStream in = Database.class.getResourceAsStream("/db/schema.sql")) {

            if (in == null) throw new IllegalStateException("schema.sql not found");
            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            for (String stmtSql : sql.split(";")) {
                if (!stmtSql.isBlank()) stmt.execute(stmtSql.trim());
            }
        } catch (Exception e) {
            throw new RuntimeException("Не удалось инициализировать БД: " + e.getMessage(), e);
        }
    }
}