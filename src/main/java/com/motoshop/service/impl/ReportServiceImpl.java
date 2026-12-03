package com.motoshop.service.impl;

import com.motoshop.exception.ResourceNotFoundException;
import com.motoshop.pattern.behavioral.template.AbstractReportGenerator;
import com.motoshop.pattern.behavioral.template.InventoryReportGenerator;
import com.motoshop.pattern.behavioral.template.ReportResult;
import com.motoshop.pattern.behavioral.template.RevenueReportGenerator;
import com.motoshop.pattern.behavioral.template.TopSellingReportGenerator;
import com.motoshop.service.ReportService;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.Map;

/**
 * Dieu phoi cac bo sinh bao cao Template Method theo loai bao cao.
 */
@Service
public class ReportServiceImpl implements ReportService {

    private final Map<String, AbstractReportGenerator<?>> generators;

    public ReportServiceImpl(RevenueReportGenerator revenueReportGenerator,
                             InventoryReportGenerator inventoryReportGenerator,
                             TopSellingReportGenerator topSellingReportGenerator) {
        this.generators = Map.of(
                RevenueReportGenerator.REPORT_KEY, revenueReportGenerator,
                InventoryReportGenerator.REPORT_KEY, inventoryReportGenerator,
                TopSellingReportGenerator.REPORT_KEY, topSellingReportGenerator
        );
    }

    @Override
    @Transactional(readOnly = true)
    public ReportResult generateReport(String reportType) {
        String normalized = reportType != null ? reportType.trim().toLowerCase() : "";
        AbstractReportGenerator<?> generator = generators.get(normalized);
        if (generator == null) {
            throw new ResourceNotFoundException("Không tìm thấy loại báo cáo: " + reportType);
        }
        return generator.generate();
    }
}
