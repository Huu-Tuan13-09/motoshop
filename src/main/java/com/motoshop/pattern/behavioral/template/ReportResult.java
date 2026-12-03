package com.motoshop.pattern.behavioral.template;

import java.util.List;

/**
 * Ket qua dau ra cua bao cao gom du lieu bang HTML va noi dung CSV.
 */
public record ReportResult(
        String reportKey,
        String title,
        String headerNote,
        List<String> columns,
        List<List<String>> rows,
        List<SummaryMetric> summaryMetrics,
        String csvContent
) {
    public record SummaryMetric(String label, String value) {
    }
}
