package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.model.Customer;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation of customer database operations.
 */
public class CustomerRepositoryImpl implements CustomerRepository {

    private final DbConnection dbConnection;

    public CustomerRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public List<Customer> findAllActive() {
        return findByArchiveStatus(false);
    }

    @Override
    public List<Customer> findAllArchived() {
        return findByArchiveStatus(true);
    }

    private List<Customer> findByArchiveStatus(boolean archived) {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT id, name, contact_number, is_archived FROM customers "
                + "WHERE is_archived = ? ORDER BY id";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, archived);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (list customers): " + e.getMessage());
        }
        return customers;
    }

    @Override
    public List<Customer> searchByName(String keyword, boolean archived) {
        List<Customer> customers = new ArrayList<>();
        String sql = "SELECT id, name, contact_number, is_archived FROM customers "
                + "WHERE is_archived = ? AND name LIKE ? ORDER BY name";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, archived);
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    customers.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (search customers): " + e.getMessage());
        }
        return customers;
    }

    @Override
    public Customer findById(int id) {
        String sql = "SELECT id, name, contact_number, is_archived FROM customers WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (find customer): " + e.getMessage());
        }
        return null;
    }

    @Override
    public boolean save(Customer customer) {
        String sql = "INSERT INTO customers (name, contact_number) VALUES (?, ?)";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getContactNumber());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (save customer): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean update(Customer customer) {
        String sql = "UPDATE customers SET name = ?, contact_number = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, customer.getName());
            ps.setString(2, customer.getContactNumber());
            ps.setInt(3, customer.getId());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (update customer): " + e.getMessage());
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
        String sql = "UPDATE customers SET is_archived = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, archived);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (change customer archive status): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String sql = "DELETE FROM customers WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (delete customer): " + e.getMessage());
            System.out.println("The customer may still be referenced by existing orders.");
            return false;
        }
    }

    private Customer mapRow(ResultSet rs) throws SQLException {
        return new Customer(
                rs.getInt("id"),
                rs.getString("name"),
                rs.getString("contact_number"),
                rs.getBoolean("is_archived"));
    }
}
