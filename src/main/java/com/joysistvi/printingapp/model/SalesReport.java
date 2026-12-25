package com.joysistvi.printingapp.model;

import java.math.BigDecimal;

/**
 * Holds computed totals for the owner sales and profit report.
 */
public class SalesReport {

    private int totalOrders;
    private BigDecimal totalSales = BigDecimal.ZERO.setScale(2);
    private BigDecimal paymentsCollected = BigDecimal.ZERO.setScale(2);
    private BigDecimal unpaidBalance = BigDecimal.ZERO.setScale(2);
    private BigDecimal estimatedCost = BigDecimal.ZERO.setScale(2);
    private BigDecimal estimatedProfit = BigDecimal.ZERO.setScale(2);

    public int getTotalOrders() {
        return totalOrders;
    }

    public void setTotalOrders(int totalOrders) {
        this.totalOrders = totalOrders;
    }

    public BigDecimal getTotalSales() {
        return totalSales;
    }

    public void setTotalSales(BigDecimal totalSales) {
        this.totalSales = totalSales;
    }

    public BigDecimal getPaymentsCollected() {
        return paymentsCollected;
    }

    public void setPaymentsCollected(BigDecimal paymentsCollected) {
        this.paymentsCollected = paymentsCollected;
    }

    public BigDecimal getUnpaidBalance() {
        return unpaidBalance;
    }

    public void setUnpaidBalance(BigDecimal unpaidBalance) {
        this.unpaidBalance = unpaidBalance;
    }

    public BigDecimal getEstimatedCost() {
        return estimatedCost;
    }

    public void setEstimatedCost(BigDecimal estimatedCost) {
        this.estimatedCost = estimatedCost;
    }

    public BigDecimal getEstimatedProfit() {
        return estimatedProfit;
    }

    public void setEstimatedProfit(BigDecimal estimatedProfit) {
        this.estimatedProfit = estimatedProfit;
    }
}
