package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.config.DbConnection;
import com.joysistvi.printingapp.model.SalesReport;
import java.math.BigDecimal;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;

/**
 * JDBC implementation for sales report totals.
 */
public class ReportRepositoryImpl implements ReportRepository {

    private final DbConnection dbConnection;

    public ReportRepositoryImpl(DbConnection dbConnection) {
        this.dbConnection = dbConnection;
    }

    @Override
    public SalesReport generateSalesReport() {
        SalesReport report = new SalesReport();
        String sql = "SELECT COUNT(o.id) AS total_orders, "
                + "COALESCE(SUM(o.total_amount), 0) AS total_sales, "
                + "COALESCE(SUM(o.unit_cost * o.quantity), 0) AS estimated_cost, "
                + "(SELECT COALESCE(SUM(p.amount), 0) FROM payments p "
                + " JOIN orders po ON po.id = p.order_id WHERE po.is_archived = 0) AS payments_collected "
                + "FROM orders o WHERE o.is_archived = 0";

        try (Connection conn = dbConnection.connect();
                PreparedStatement ps = conn.prepareStatement(sql);
                ResultSet rs = ps.executeQuery()) {

            if (rs.next()) {
                BigDecimal totalSales = rs.getBigDecimal("total_sales").setScale(2);
                BigDecimal paymentsCollected = rs.getBigDecimal("payments_collected").setScale(2);
                BigDecimal estimatedCost = rs.getBigDecimal("estimated_cost").setScale(2);

                report.setTotalOrders(rs.getInt("total_orders"));
                report.setTotalSales(totalSales);
                report.setPaymentsCollected(paymentsCollected);
                report.setUnpaidBalance(totalSales.subtract(paymentsCollected).setScale(2));
                report.setEstimatedCost(estimatedCost);
                report.setEstimatedProfit(totalSales.subtract(estimatedCost).setScale(2));
            }
        } catch (SQLException e) {
            System.out.println("Repository Error (sales report): " + e.getMessage());
        }
        return report;
    }
}
