package com.joysistvi.printingapp.repository;

import com.joysistvi.printingapp.model.SalesReport;

/**
 * Database operations used by the owner sales and profit report.
 */
public interface ReportRepository {

    SalesReport generateSalesReport();
}
