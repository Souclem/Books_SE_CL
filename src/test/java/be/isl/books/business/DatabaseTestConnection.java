package be.isl.books.business;

import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.SQLException;

public class DatabaseTestConnection {

    public static Connection getTestConnection() throws SQLException {
        return DriverManager.getConnection("jdbc:h2:mem:books_test;DB_CLOSE_DELAY=-1");
    }
    public static void executeSqlScript(Connection conn, String resourceName) throws Exception {
        // 📁 Le fichier .sql doit être placé dans src/test/resources
        try (InputStream in = DatabaseTestConnection.class.getClassLoader().getResourceAsStream(resourceName)) {
            if (in == null) {
                throw new IllegalArgumentException("❌ Fichier SQL introuvable : " + resourceName);
            }

            String sql = new String(in.readAllBytes(), StandardCharsets.UTF_8);
            String[] statements = sql.split(";");

            for (String statement : statements) {
                String trimmed = statement.trim();
                if (!trimmed.isEmpty()) {
                    try (PreparedStatement stmt = conn.prepareStatement(trimmed)) {
                        stmt.execute();
                    }
                }
            }
        }
    }
}

