package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.model.Payment;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation for payment records.
 */
public class PaymentRepositoryImpl implements PaymentRepository {

    private static final String PAYMENT_SELECT =
            "SELECT p.id, p.order_id, p.user_id, p.amount, p.paid_at, "
            + "u.username AS staff_username, c.name AS customer_name "
            + "FROM payments p "
            + "JOIN users u ON u.id = p.user_id "
            + "JOIN orders o ON o.id = p.order_id "
            + "JOIN customers c ON c.id = o.customer_id ";

    private final DbConnection dbConnection;

    public PaymentRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public boolean save(Payment payment) {
        String sql = "INSERT INTO payments (order_id, user_id, amount) VALUES (?, ?, ?)";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, payment.getOrderId());
            ps.setInt(2, payment.getUserId());
            ps.setBigDecimal(3, payment.getAmount());
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (save payment): " + e.getMessage());
            return false;
        }
    }

    @Override
    public Payment findById(int id) {
        String sql = PAYMENT_SELECT + "WHERE p.id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (find payment): " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Payment> findByOrderId(int orderId) {
        List<Payment> payments = new ArrayList<>();
        String sql = PAYMENT_SELECT + "WHERE p.order_id = ? ORDER BY p.paid_at, p.id";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    payments.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (list payments): " + e.getMessage());
        }
        return payments;
    }

    @Override
    public BigDecimal getTotalPaidForOrder(int orderId) {
        String sql = "SELECT COALESCE(SUM(amount), 0) AS total_paid FROM payments WHERE order_id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, orderId);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return rs.getBigDecimal("total_paid").setScale(2);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (total payments): " + e.getMessage());
        }
        return BigDecimal.ZERO.setScale(2);
    }

    @Override
    public boolean updateAmount(int paymentId, BigDecimal newAmount) {
        String sql = "UPDATE payments SET amount = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBigDecimal(1, newAmount);
            ps.setInt(2, paymentId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (update payment): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int paymentId) {
        String sql = "DELETE FROM payments WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, paymentId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (delete payment): " + e.getMessage());
            return false;
        }
    }

    private Payment mapRow(ResultSet rs) throws SQLException {
        Timestamp paidAt = rs.getTimestamp("paid_at");
        Payment payment = new Payment(
                rs.getInt("id"),
                rs.getInt("order_id"),
                rs.getInt("user_id"),
                rs.getBigDecimal("amount"),
                paidAt == null ? null : paidAt.toLocalDateTime());
        payment.setStaffUsername(rs.getString("staff_username"));
        payment.setCustomerName(rs.getString("customer_name"));
        return payment;
    }
}
