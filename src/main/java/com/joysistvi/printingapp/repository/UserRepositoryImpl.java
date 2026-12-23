package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.model.User;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of user account database operations.
 */
public class UserRepositoryImpl implements UserRepository {

    private final DbConnection dbConnection;

    public UserRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<User> findAllActive() {
        return findByArchiveStatus(false);
    }

    @Override
    public List<User> findAllArchived() {
        return findByArchiveStatus(true);
    }

    private List<User> findByArchiveStatus(boolean archived) {
        List<User> users = new ArrayList<>();
        String sql = "SELECT id, username, password, email, role, created_at, is_archived "
                + "FROM users WHERE is_archived = ? ORDER BY id";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, archived);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    users.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (list users): " + e.getMessage());
        }
        return users;
    }

    @Override
    public User findById(int id) {
        String sql = "SELECT id, username, password, email, role, created_at, is_archived "
                + "FROM users WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (find user by id): " + e.getMessage());
        }
        return null;
    }

    @Override
    public User findByUsername(String username) {
        String sql = "SELECT id, username, password, email, role, created_at, is_archived "
                + "FROM users WHERE username = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, username);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (find user by username): " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean usernameExists(String username) {
        return exists("SELECT 1 FROM users WHERE username = ?", username, "check username");
    }

    @Override
    public boolean emailExists(String email) {
        return exists("SELECT 1 FROM users WHERE email = ?", email, "check email");
    }

    private boolean exists(String sql, String value, String operationName) {
        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, value);
            try (ResultSet rs = ps.executeQuery()) {
                return rs.next();
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (" + operationName + "): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean save(User user) {
        String sql = "INSERT INTO users (username, password, email, role) VALUES (?, ?, ?, ?)";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getPassword());
            ps.setString(3, user.getEmail());
            ps.setString(4, user.getRole());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (save user): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updateDetails(User user) {
        String sql = "UPDATE users SET username = ?, email = ?, role = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, user.getUsername());
            ps.setString(2, user.getEmail());
            ps.setString(3, user.getRole());
            ps.setInt(4, user.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (update user): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean updatePassword(int userId, String passwordHash) {
        String sql = "UPDATE users SET password = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, passwordHash);
            ps.setInt(2, userId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (update password): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean archiveById(int id) {
        return changeArchiveStatus(id, true);
    }

    @Override
    public boolean restoreById(int id) {
        return changeArchiveStatus(id, false);
    }

    private boolean changeArchiveStatus(int id, boolean archived) {
        String sql = "UPDATE users SET is_archived = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, archived);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (change user archive status): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM users WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (delete user): " + e.getMessage());
            System.out.println("The user may still be referenced by orders or payments.");
            return false;
        }
    }

    @Override
    public int countActiveAdmins() {
        String sql = "SELECT COUNT(*) AS total FROM users WHERE role = 'ADMIN' AND is_archived = 0";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {
            if (rs.next()) {
                return rs.getInt("total");
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (count active admins): " + e.getMessage());
        }
        return 0;
    }

    private User mapRow(ResultSet rs) throws SQLException {
        Timestamp createdAt = rs.getTimestamp("created_at");
        return new User(
                rs.getInt("id"),
                rs.getString("username"),
                rs.getString("password"),
                rs.getString("email"),
                rs.getString("role"),
                createdAt == null ? null : createdAt.toLocalDateTime(),
                rs.getBoolean("is_archived"));
    }
}
