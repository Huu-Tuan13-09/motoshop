package com.motoshop.service;

import com.motoshop.pattern.behavioral.template.ReportResult;

/**
 * Dich vu tao bao cao qua Template Method.
 */
public interface ReportService {

    ReportResult generateReport(String reportType);
}
