package com.joysistvi.printingapp.model;

public class SalesReport {
    private int totalOrders;
    private Double totalSales;
    private Double paymentsCollected;
    private Double unpaidBalance;
    private Double estimatedCost;
    private Double estimatedProfit;

    public SalesReport() {
    }

    public SalesReport(int totalOrders,
            Double totalSales,
            Double paymentsCollected,
            Double unpaidBalance,
            Double estimatedCost,
            Double estimatedProfit) {
        this.totalOrders = totalOrders;
        this.totalSales = totalSales;
        this.paymentsCollected = paymentsCollected;
        this.unpaidBalance = unpaidBalance;
        this.estimatedCost = estimatedCost;
        this.estimatedProfit = estimatedProfit;
    }

    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public Double getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(Double totalSales) {
        this.totalSales = totalSales;
    }

    public Double getPaymentsCollected() {
        return paymentsCollected;
    }

    public void setPaymentsCollected(Double paymentsCollected) {
        this.paymentsCollected = paymentsCollected;
    }

    public Double getUnpaidBalance() {
        return unpaidBalance;
    }

    public void setUnpaidBalance(Double unpaidBalance) {
        this.unpaidBalance = unpaidBalance;
    }

    public Double getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(Double estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public Double getEstimatedProfit() {
        return estimatedProfit;
    }

    public void setEstimatedProfit(Double estimatedProfit) {
        this.estimatedProfit = estimatedProfit;
    }
}
