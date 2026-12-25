package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.Order;
import com.joysistvi.printingapp.model.Payment;
import com.joysistvi.printingapp.service.OrderService;
import com.joysistvi.printingapp.service.PaymentService;
import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * Console menu for recording and correcting payments.
 */
public class PaymentView {

    private final ConsoleView console;
    private final PaymentService paymentService;
    private final OrderService orderService;

    public PaymentView(ConsoleView console, PaymentService paymentService, OrderService orderService) {
        this.console = console;
        this.paymentService = paymentService;
        this.orderService = orderService;
    }

    public void showMenu(boolean isAdmin, int currentUserId) {
        boolean back = false;
        while (!back) {
            console.printHeader("PAYMENT MANAGEMENT");
            System.out.println("[1] Record Payment");
            System.out.println("[2] View Payment History for Order");
            if (isAdmin) {
                System.out.println("[3] Correct Payment Amount");
                System.out.println("[4] Delete Payment");
            }
            System.out.println("[0] Back");

            int choice = console.promptMenuChoice();
            switch (choice) {
                case 1 -> recordPayment(currentUserId);
                case 2 -> viewPaymentHistory();
                case 3 -> { if (isAdmin) correctPayment(); else invalidChoice(); }
                case 4 -> { if (isAdmin) deletePayment(); else invalidChoice(); }
                case 0 -> back = true;
                default -> invalidChoice();
            }
        }
    }

    private void recordPayment(int currentUserId) {
        console.printSubHeader("RECORD PAYMENT");
        printActiveOrderBalances();
        int orderId = console.promptInt("Order ID");
        Order order = orderService.findOrderById(orderId);
        if (order == null || order.isArchived()) {
            console.printError("Active order not found.");
            console.pause();
            return;
        }
        System.out.println("Remaining balance: " + console.money(order.getBalance()));
        BigDecimal amount = console.promptMoney("Payment amount");
        if (paymentService.recordPayment(orderId, currentUserId, amount)) {
            console.printSuccess("Payment recorded.");
        }
        console.pause();
    }

    private void viewPaymentHistory() {
        console.printSubHeader("PAYMENT HISTORY");
        int orderId = console.promptInt("Order ID");
        Order order = orderService.findOrderById(orderId);
        if (order == null) {
            console.printError("Order not found.");
            console.pause();
            return;
        }
        System.out.println("Order #" + order.getId() + " for " + order.getCustomerName());
        System.out.println("Total: " + console.money(order.getTotalAmount())
                + " | Paid: " + console.money(order.getPaidAmount())
                + " | Balance: " + console.money(order.getBalance()));
        printPayments(paymentService.getPaymentsForOrder(orderId));
        console.pause();
    }

    private void correctPayment() {
        console.printSubHeader("CORRECT PAYMENT AMOUNT");
        int orderId = console.promptInt("Order ID to inspect");
        printPayments(paymentService.getPaymentsForOrder(orderId));
        int paymentId = console.promptInt("Payment ID to correct");
        BigDecimal newAmount = console.promptMoney("Corrected payment amount");
        boolean confirmed = console.promptYesNo("Save payment correction?");
        if (confirmed && paymentService.correctPaymentAmount(paymentId, newAmount)) {
            console.printSuccess("Payment corrected.");
        }
        console.pause();
    }

    private void deletePayment() {
        console.printSubHeader("DELETE PAYMENT");
        int orderId = console.promptInt("Order ID to inspect");
        printPayments(paymentService.getPaymentsForOrder(orderId));
        int paymentId = console.promptInt("Payment ID to delete");
        boolean confirmed = console.promptYesNo("Delete this payment record?");
        if (confirmed && paymentService.deletePayment(paymentId)) {
            console.printSuccess("Payment deleted.");
        }
        console.pause();
    }

    private void printActiveOrderBalances() {
        List<Order> orders = orderService.getActiveOrders();
        if (orders.isEmpty()) {
            console.printEmpty("No active orders.");
            return;
        }
        System.out.printf("%-5s %-20s %-12s %-12s %-10s%n", "ID", "Customer", "Total", "Balance", "Status");
        System.out.println("-------------------------------------------------------------------");
        for (Order order : orders) {
            System.out.printf("%-5d %-20s %-12s %-12s %-10s%n",
                    order.getId(), order.getCustomerName(),
                    console.money(order.getTotalAmount()),
                    console.money(order.getBalance()),
                    order.getStatus());
        }
    }

    private void printPayments(List<Payment> payments) {
        if (payments.isEmpty()) {
            console.printEmpty("No payment records for this order.");
            return;
        }
        System.out.printf("%-5s %-14s %-16s %-18s%n", "ID", "Amount", "Encoded By", "Date/Time");
        System.out.println("---------------------------------------------------------");
        DateTimeFormatter formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
        for (Payment payment : payments) {
            String paidAt = payment.getPaidAt() == null ? "" : payment.getPaidAt().format(formatter);
            System.out.printf("%-5d %-14s %-16s %-18s%n",
                    payment.getId(), console.money(payment.getAmount()),
                    payment.getStaffUsername(), paidAt);
        }
    }

    private void invalidChoice() {
        console.printError("Invalid menu choice.");
        console.pause();
    }
}
