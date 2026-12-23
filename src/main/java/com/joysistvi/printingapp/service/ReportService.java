package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.SalesReport;

/**
 * Business rules for owner reports.
 */
public interface ReportService {

    SalesReport generateSalesReport();
}
