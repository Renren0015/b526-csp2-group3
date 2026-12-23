package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.Order;
import com.joysistvi.printingapp.model.SalesReport;
import com.joysistvi.printingapp.service.OrderService;
import com.joysistvi.printingapp.service.ReportService;
import java.math.BigDecimal;
import java.util.List;

/**
 * Console display for the owner sales, payment, and profit report.
 *
 * Miguel's Version 4 patch adds an order-by-order payment breakdown below the
 * summary totals so the owner can see exactly which orders still have balance.
 */
public class ReportView {

    private final ConsoleView console;
    private final ReportService reportService;
    private final OrderService orderService;

    public ReportView(ConsoleView console, ReportService reportService, OrderService orderService) {
        this.console = console;
        this.reportService = reportService;
        this.orderService = orderService;
    }

    public void showSalesReport() {
        console.printHeader("SALES AND PROFIT REPORT");
        SalesReport report = reportService.generateSalesReport();

        System.out.println("Total Orders       : " + report.getTotalOrders());
        System.out.println("Total Sales        : " + console.money(report.getTotalSales()));
        System.out.println("Payments Collected : " + console.money(report.getPaymentsCollected()));
        System.out.println("Unpaid Balance     : " + console.money(report.getUnpaidBalance()));
        System.out.println("Estimated Cost     : " + console.money(report.getEstimatedCost()));
        System.out.println("Estimated Profit   : " + console.money(report.getEstimatedProfit()));
        System.out.println();
        System.out.println("Note: Profit is computed as total sales minus estimated production cost.");

        printOrderPaymentBreakdown();
        console.pause();
    }

    /**
     * Shows the payment position of every active order. This is helpful when the
     * owner wants to know not only the total unpaid balance, but also which
     * customers/orders contribute to that balance.
     */
    private void printOrderPaymentBreakdown() {
        List<Order> orders = orderService.getActiveOrders();
        console.printSubHeader("ORDER PAYMENT BREAKDOWN");

        if (orders.isEmpty()) {
            console.printEmpty("No active orders are available for reporting.");
            return;
        }

        System.out.printf("%-5s %-16s %-12s %-11s %-11s %-11s %-11s %-9s%n",
                "ID", "Customer", "Service", "Total", "Paid", "Balance", "Profit", "Status");
        System.out.println("------------------------------------------------------------------------------------------");

        for (Order order : orders) {
            BigDecimal estimatedCost = order.getUnitCost()
                    .multiply(BigDecimal.valueOf(order.getQuantity()))
                    .setScale(2);
            BigDecimal estimatedProfit = order.getTotalAmount().subtract(estimatedCost).setScale(2);

            System.out.printf("%-5d %-16s %-12s %-11s %-11s %-11s %-11s %-9s%n",
                    order.getId(),
                    shorten(order.getCustomerName(), 16),
                    shorten(order.getServiceName(), 12),
                    console.money(order.getTotalAmount()),
                    console.money(order.getPaidAmount()),
                    console.money(order.getBalance()),
                    console.money(estimatedProfit),
                    order.getStatus());
        }
    }

    private String shorten(String value, int maxLength) {
        if (value == null) {
            return "";
        }
        return value.length() <= maxLength ? value : value.substring(0, maxLength - 3) + "...";
    }
}
