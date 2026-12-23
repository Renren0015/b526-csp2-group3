package com.joysistvi.printingapp.model;

import java.time.LocalDateTime;

public class Order {
    private int id;
    private int customerId;
    private int userId;
    private int serviceId;
    private int sizeOptionId;
    private int materialOptionId;
    private int printOptionId;
    private int quantity;
    private Double unitPrice;
    private Double unitCost;
    private Double totalAmount;
    private String status;
    private LocalDateTime createdAt;
    private boolean archived;

    public Order() {
    }

    public Order(int id,
            int customerId,
            int userId,
            int serviceId,
            int sizeOptionId,
            int materialOptionId,
            int printOptionId,
            int quantity,
            Double unitPrice,
            Double unitCost,
            Double totalAmount,
            String status,
            LocalDateTime createdAt,
            boolean archived) {
        this.id = id;
        this.customerId = customerId;
        this.userId = userId;
        this.serviceId = serviceId;
        this.sizeOptionId = sizeOptionId;
        this.materialOptionId = materialOptionId;
        this.printOptionId = printOptionId;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.unitCost = unitCost;
        this.totalAmount = totalAmount;
        this.status = status;
        this.createdAt = createdAt;
        this.archived = archived;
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

    public Double getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(Double unitPrice) {
        this.unitPrice = unitPrice;
    }

    public Double getUnitCost() {
        return unitCost;
    }

    public void setUnitCost(Double unitCost) {
        this.unitCost = unitCost;
    }

    public Double getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(Double totalAmount) {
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
}
