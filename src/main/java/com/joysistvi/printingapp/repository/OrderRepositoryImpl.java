package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.model.Order;
import com.joysistvi.printingapp.model.Payment;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.sql.Timestamp;
import java.util.ArrayList;
import java.util.List;

/**
 * JDBC implementation for orders.
 * The most important method is saveWithInitialPayment because it protects the
 * order and first payment using one database transaction.
 */
public class OrderRepositoryImpl implements OrderRepository {

    private static final String ORDER_SELECT =
            "SELECT o.id, o.customer_id, o.user_id, o.service_id, o.size_option_id, "
            + "o.material_option_id, o.print_option_id, o.quantity, o.unit_price, o.unit_cost, "
            + "o.total_amount, o.status, o.created_at, o.is_archived, "
            + "c.name AS customer_name, u.username AS staff_username, s.name AS service_name, "
            + "size_opt.name AS size_option_name, material_opt.name AS material_option_name, "
            + "print_opt.name AS print_option_name, "
            + "(SELECT COALESCE(SUM(p.amount), 0) FROM payments p WHERE p.order_id = o.id) AS paid_amount "
            + "FROM orders o "
            + "JOIN customers c ON c.id = o.customer_id "
            + "JOIN users u ON u.id = o.user_id "
            + "JOIN services s ON s.id = o.service_id "
            + "JOIN service_options size_opt ON size_opt.id = o.size_option_id "
            + "JOIN service_options material_opt ON material_opt.id = o.material_option_id "
            + "JOIN service_options print_opt ON print_opt.id = o.print_option_id ";

    private final DbConnection dbConnection;

    public OrderRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public int saveWithInitialPayment(Order order, Payment initialPayment) {
        String insertOrder = "INSERT INTO orders "
                + "(customer_id, user_id, service_id, size_option_id, material_option_id, print_option_id, "
                + "quantity, unit_price, unit_cost, total_amount, status) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?, ?, ?, ?)";
        String insertPayment = "INSERT INTO payments (order_id, user_id, amount) VALUES (?, ?, ?)";

        try (Connection conn = dbConnection.connect()) {
            conn.setAutoCommit(false);

            try (PreparedStatement orderPs = conn.prepareStatement(insertOrder, Statement.RETURN_GENERATED_KEYS)) {
                orderPs.setInt(1, order.getCustomerId());
                orderPs.setInt(2, order.getUserId());
                orderPs.setInt(3, order.getServiceId());
                orderPs.setInt(4, order.getSizeOptionId());
                orderPs.setInt(5, order.getMaterialOptionId());
                orderPs.setInt(6, order.getPrintOptionId());
                orderPs.setInt(7, order.getQuantity());
                orderPs.setBigDecimal(8, order.getUnitPrice());
                orderPs.setBigDecimal(9, order.getUnitCost());
                orderPs.setBigDecimal(10, order.getTotalAmount());
                orderPs.setString(11, order.getStatus());
                orderPs.executeUpdate();

                int generatedOrderId;
                try (ResultSet keys = orderPs.getGeneratedKeys()) {
                    if (!keys.next()) {
                        conn.rollback();
                        return -1;
                    }
                    generatedOrderId = keys.getInt(1);
                }

                // A zero down payment means there is no first payment row to insert.
                if (initialPayment != null && initialPayment.getAmount().compareTo(BigDecimal.ZERO) > 0) {
                    try (PreparedStatement paymentPs = conn.prepareStatement(insertPayment)) {
                        paymentPs.setInt(1, generatedOrderId);
                        paymentPs.setInt(2, initialPayment.getUserId());
                        paymentPs.setBigDecimal(3, initialPayment.getAmount());
                        paymentPs.executeUpdate();
                    }
                }

                conn.commit();
                return generatedOrderId;
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Repository Error (save order transaction): " + e.getMessage());
                return -1;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (order connection): " + e.getMessage());
            return -1;
        }
    }

    @Override
    public Order findById(int id) {
        String sql = ORDER_SELECT + "WHERE o.id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setInt(1, id);
            try (ResultSet rs = ps.executeQuery()) {
                if (rs.next()) {
                    return mapRow(rs);
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (find order): " + e.getMessage());
        }
        return null;
    }

    @Override
    public List<Order> findAllActive() {
        return findOrdersByArchiveStatus(false);
    }

    @Override
    public List<Order> findAllArchived() {
        return findOrdersByArchiveStatus(true);
    }

    private List<Order> findOrdersByArchiveStatus(boolean archived) {
        List<Order> orders = new ArrayList<>();
        String sql = ORDER_SELECT + "WHERE o.is_archived = ? ORDER BY o.id DESC";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, archived);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (list orders): " + e.getMessage());
        }
        return orders;
    }

    @Override
    public List<Order> searchByCustomerName(String keyword, boolean archived) {
        List<Order> orders = new ArrayList<>();
        String sql = ORDER_SELECT + "WHERE o.is_archived = ? AND c.name LIKE ? ORDER BY o.id DESC";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, archived);
            ps.setString(2, "%" + keyword + "%");
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (search orders): " + e.getMessage());
        }
        return orders;
    }

    @Override
    public List<Order> findByCustomerId(int customerId, boolean archived) {
        List<Order> orders = new ArrayList<>();
        String sql = ORDER_SELECT + "WHERE o.is_archived = ? AND o.customer_id = ? ORDER BY o.id DESC";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, archived);
            ps.setInt(2, customerId);
            try (ResultSet rs = ps.executeQuery()) {
                while (rs.next()) {
                    orders.add(mapRow(rs));
                }
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (find orders by customer): " + e.getMessage());
        }
        return orders;
    }

    @Override
    public boolean updateStatus(int orderId, String status) {
        String sql = "UPDATE orders SET status = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setString(1, status);
            ps.setInt(2, orderId);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (update order status): " + e.getMessage());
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
        String sql = "UPDATE orders SET is_archived = ? WHERE id = ?";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql)) {
            ps.setBoolean(1, archived);
            ps.setInt(2, id);
            return ps.executeUpdate() == 1;
        } catch (SQLException e) {
            System.out.println("Repository Error (change order archive status): " + e.getMessage());
            return false;
        }
    }

    @Override
    public boolean deleteById(int id) {
        String deletePayments = "DELETE FROM payments WHERE order_id = ?";
        String deleteOrder = "DELETE FROM orders WHERE id = ?";

        try (Connection conn = dbConnection.connect()) {
            conn.setAutoCommit(false);
            try (PreparedStatement paymentsPs = conn.prepareStatement(deletePayments);
                    PreparedStatement orderPs = conn.prepareStatement(deleteOrder)) {
                paymentsPs.setInt(1, id);
                paymentsPs.executeUpdate();

                orderPs.setInt(1, id);
                int deleted = orderPs.executeUpdate();

                conn.commit();
                return deleted == 1;
            } catch (SQLException e) {
                conn.rollback();
                System.out.println("Repository Error (delete order): " + e.getMessage());
                return false;
            } finally {
                conn.setAutoCommit(true);
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (delete order connection): " + e.getMessage());
            return false;
        }
    }

    private Order mapRow(ResultSet rs) throws SQLException {
        Order order = new Order();
        order.setId(rs.getInt("id"));
        order.setCustomerId(rs.getInt("customer_id"));
        order.setUserId(rs.getInt("user_id"));
        order.setServiceId(rs.getInt("service_id"));
        order.setSizeOptionId(rs.getInt("size_option_id"));
        order.setMaterialOptionId(rs.getInt("material_option_id"));
        order.setPrintOptionId(rs.getInt("print_option_id"));
        order.setQuantity(rs.getInt("quantity"));
        order.setUnitPrice(rs.getBigDecimal("unit_price"));
        order.setUnitCost(rs.getBigDecimal("unit_cost"));
        order.setTotalAmount(rs.getBigDecimal("total_amount"));
        order.setStatus(rs.getString("status"));

        Timestamp createdAt = rs.getTimestamp("created_at");
        order.setCreatedAt(createdAt == null ? null : createdAt.toLocalDateTime());
        order.setArchived(rs.getBoolean("is_archived"));

        order.setCustomerName(rs.getString("customer_name"));
        order.setStaffUsername(rs.getString("staff_username"));
        order.setServiceName(rs.getString("service_name"));
        order.setSizeOptionName(rs.getString("size_option_name"));
        order.setMaterialOptionName(rs.getString("material_option_name"));
        order.setPrintOptionName(rs.getString("print_option_name"));

        BigDecimal paid = rs.getBigDecimal("paid_amount");
        if (paid == null) {
            paid = BigDecimal.ZERO;
        }
        paid = paid.setScale(2);
        order.setPaidAmount(paid);
        order.setBalance(order.getTotalAmount().subtract(paid).setScale(2));
        return order;
    }
}
