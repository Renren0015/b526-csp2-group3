package com.joysistvi.printingapp.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents one payment made for an order.
 * The staff member who encoded the payment is recorded through userId.
 */
public class Payment {

    private int id;
    private int orderId;
    private int userId;
    private BigDecimal amount;
    private LocalDateTime paidAt;

    // Display-only helper fields loaded through joins when needed.
    private String staffUsername;
    private String customerName;

    public Payment() {
    }

    public Payment(int id, int orderId, int userId, BigDecimal amount, LocalDateTime paidAt) {
        this.id = id;
        this.orderId = orderId;
        this.userId = userId;
        this.amount = amount;
        this.paidAt = paidAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getOrderId() {
        return orderId;
    }

    public void setOrderId(int orderId) {
        this.orderId = orderId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public void setAmount(BigDecimal amount) {
        this.amount = amount;
    }

    public LocalDateTime getPaidAt() {
        return paidAt;
    }

    public void setPaidAt(LocalDateTime paidAt) {
        this.paidAt = paidAt;
    }

    public String getStaffUsername() {
        return staffUsername;
    }

    public void setStaffUsername(String staffUsername) {
        this.staffUsername = staffUsername;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }
}
