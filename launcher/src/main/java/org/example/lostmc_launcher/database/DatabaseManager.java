package org.example.lostmc_launcher.database;

import org.mindrot.jbcrypt.BCrypt;
import java.sql.*;

public class DatabaseManager {
    private static final String URL = "jdbc:postgresql://localhost:5432/lostmc";
    private static final String USER = "ваш_логин";
    private static final String PASSWORD = "ваш_пароль";

    public static Connection getConnection() throws SQLException {
        try {
            Class.forName("org.postgresql.Driver");
            return DriverManager.getConnection(URL, USER, PASSWORD);
        } catch (ClassNotFoundException e) {
            throw new SQLException("PostgreSQL JDBC Driver не найден", e);
        }
    }

    public static boolean authenticate(String username, String password) throws DatabaseException {
        String sql = "SELECT password_hash FROM users WHERE username = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                String storedHash = rs.getString("password_hash");
                return BCrypt.checkpw(password, storedHash);
            }
            return false;
        } catch (SQLException e) {
            throw new DatabaseException("Ошибка аутентификации: " + e.getMessage());
        }
    }

    public static boolean registerUser(String username, String password, String email)
            throws DatabaseException {

        if (isUserExists(username)) {
            throw new DatabaseException("Пользователь уже существует");
        }

        String sql = "INSERT INTO users (username, password_hash, email) VALUES (?, ?, ?)";
        String hashedPassword = BCrypt.hashpw(password, BCrypt.gensalt());

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, hashedPassword);
            stmt.setString(3, email);

            return stmt.executeUpdate() > 0;
        } catch (SQLException e) {
            throw new DatabaseException("Ошибка регистрации: " + e.getMessage());
        }
    }

    private static boolean isUserExists(String username) throws DatabaseException {
        String sql = "SELECT 1 FROM users WHERE username = ?";

        try (Connection conn = getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            return stmt.executeQuery().next();

        } catch (SQLException e) {
            throw new DatabaseException("Ошибка проверки пользователя: " + e.getMessage());
        }
    }
}