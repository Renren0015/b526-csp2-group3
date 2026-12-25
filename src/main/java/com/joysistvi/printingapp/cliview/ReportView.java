package com.joysistvi.printingapp.cliview;

import com.joysistvi.printingapp.model.SalesReport;
import com.joysistvi.printingapp.service.ReportService;

/**
 * Console display for the owner sales and profit report.
 */
public class ReportView {

    private final ConsoleView console;
    private final ReportService reportService;

    public ReportView(ConsoleView console, ReportService reportService) {
        this.console = console;
        this.reportService = reportService;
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
        console.pause();
    }
}
