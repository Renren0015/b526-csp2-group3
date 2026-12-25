package com.joysistvi.printingapp.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * Represents one printing order.
 * Some fields are display-only values loaded through SQL joins, such as
 * customerName and serviceName. paidAmount and balance are computed values.
 */
public class Order {

    public static final String STATUS_PENDING = "PENDING";
    public static final String STATUS_PRINTING = "PRINTING";
    public static final String STATUS_READY = "READY";
    public static final String STATUS_CLAIMED = "CLAIMED";

    private int id;
    private int customerId;
    private int userId;
    private int serviceId;
    private int sizeOptionId;
    private int materialOptionId;
    private int printOptionId;
    private int quantity;
    private BigDecimal unitPrice;
    private BigDecimal unitCost;
    private BigDecimal totalAmount;
    private String status;
    private LocalDateTime createdAt;
    private boolean archived;

    // Display and computed fields. These are not separate columns in the orders table.
    private String customerName;
    private String staffUsername;
    private String serviceName;
    private String sizeOptionName;
    private String materialOptionName;
    private String printOptionName;
    private BigDecimal paidAmount = BigDecimal.ZERO.setScale(2);
    private BigDecimal balance = BigDecimal.ZERO.setScale(2);

    public Order() {
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCustomerId() {
        return customerId;
    }

    public void setCustomerId(int customerId) {
        this.customerId = customerId;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public int getServiceId() {
        return serviceId;
    }

    public void setServiceId(int serviceId) {
        this.serviceId = serviceId;
    }

    public int getSizeOptionId() {
        return sizeOptionId;
    }

    public void setSizeOptionId(int sizeOptionId) {
        this.sizeOptionId = sizeOptionId;
    }

    public int getMaterialOptionId() {
        return materialOptionId;
    }

    public void setMaterialOptionId(int materialOptionId) {
        this.materialOptionId = materialOptionId;
    }

    public int getPrintOptionId() {
        return printOptionId;
    }

    public void setPrintOptionId(int printOptionId) {
        this.printOptionId = printOptionId;
    }

    public int getQuantity() {
        return quantity;
    }

    public void setQuantity(int quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }

    public boolean isArchived() {
        return archived;
    }

    public void setArchived(boolean archived) {
        this.archived = archived;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public String getStaffUsername() {
        return staffUsername;
    }

    public void setStaffUsername(String staffUsername) {
        this.staffUsername = staffUsername;
    }

    public String getServiceName() {
        return serviceName;
    }

    public void setServiceName(String serviceName) {
        this.serviceName = serviceName;
    }

    public String getSizeOptionName() {
        return sizeOptionName;
    }

    public void setSizeOptionName(String sizeOptionName) {
        this.sizeOptionName = sizeOptionName;
    }

    public String getMaterialOptionName() {
        return materialOptionName;
    }

    public void setMaterialOptionName(String materialOptionName) {
        this.materialOptionName = materialOptionName;
    }

    public String getPrintOptionName() {
        return printOptionName;
    }

    public void setPrintOptionName(String printOptionName) {
        this.printOptionName = printOptionName;
    }

    public BigDecimal getPaidAmount() {
        return paidAmount;
    }

    public void setPaidAmount(BigDecimal paidAmount) {
        this.paidAmount = paidAmount;
    }

    public BigDecimal getBalance() {
        return balance;
    }

    public void setBalance(BigDecimal balance) {
        this.balance = balance;
    }
}
