package com.joysistvi.printingapp.service;

import com.joysistvi.printingapp.model.SalesReport;
import com.joysistvi.printingapp.repository.ReportRepository;

/**
 * Generates owner sales and profit reports.
 */
public class ReportServiceImpl implements ReportService {

    private final ReportRepository reportRepository;

    public ReportServiceImpl(ReportRepository reportRepository) {
        this.reportRepository = reportRepository;
    }

    @Override
    public SalesReport generateSalesReport() {
        return reportRepository.generateSalesReport();
    }
}
