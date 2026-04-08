package dao;

import models.User;
import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * H2 Database DAO for user authentication (admin/manager/employee roles).
 */
public class UserDAO {
    private static final String DB_URL = "jdbc:h2:~/hrdb;DB_CLOSE_DELAY=-1";
    private static final String DB_USER = "sa";
    private static final String DB_PASS = "";

    public UserDAO() {
        initUsersTable();
    }

    private void initUsersTable() {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS)) {
            String createTable = "CREATE TABLE IF NOT EXISTS users (" +
                "id IDENTITY PRIMARY KEY," +
                "username VARCHAR(50) UNIQUE NOT NULL," +
                "password VARCHAR(100) NOT NULL," +
                "role VARCHAR(20) NOT NULL" +
                ")";
            
            try (Statement stmt = conn.createStatement()) {
                stmt.execute(createTable);
                
                // Insert default users if empty
                ResultSet rs = stmt.executeQuery("SELECT COUNT(*) FROM users");
                rs.next();
                if (rs.getInt(1) == 0) {
                    insertDefaultUsers(conn);
                }
            }
        } catch (SQLException e) {
            System.err.println("User table init error: " + e.getMessage());
        }
    }

    private void insertDefaultUsers(Connection conn) throws SQLException {
        String defaultUsers = "INSERT INTO users (username, password, role) VALUES " +
            "('admin', 'admin123', 'admin'), " +
            "('manager', 'manager123', 'manager'), " +
            "('emp001', 'emp123', 'employee')";
        
        try (Statement stmt = conn.createStatement()) {
            stmt.execute(defaultUsers);
            System.out.println("Default users created: admin/admin123, manager/manager123, emp001/emp123");
        }
    }

    /**
     * Authenticate user and return User object if valid.
     */
    public User authenticate(String username, String password) {
        String sql = "SELECT * FROM users WHERE username = ? AND password = ?";
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             PreparedStatement pstmt = conn.prepareStatement(sql)) {
            
            pstmt.setString(1, username);
            pstmt.setString(2, password);
            
            try (ResultSet rs = pstmt.executeQuery()) {
                if (rs.next()) {
                    User user = new User();
                    user.setId(rs.getLong("id"));
                    user.setUsername(rs.getString("username"));
                    user.setPassword(rs.getString("password"));
                    user.setRole(rs.getString("role"));
                    return user;
                }
            }
        } catch (SQLException e) {
            System.err.println("Auth error: " + e.getMessage());
        }
        return null;
    }

    public List<User> getAllUsers() {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, username, role FROM users";  // Hide passwords
        
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASS);
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {
            
            while (rs.next()) {
                User user = new User();
                user.setId(rs.getLong("id"));
                user.setUsername(rs.getString("username"));
                user.setRole(rs.getString("role"));
                users.add(user);
            }
        } catch (SQLException e) {
            System.err.println("Get users error: " + e.getMessage());
        }
        return users;
    }
}