package com.motoshop.pattern.behavioral.template;

import java.util.List;

/**
 * Du lieu trung gian sau buoc tong hop aggregate() de truyen sang format().
 */
public record ReportBody(
        List<String> columns,
        List<List<String>> rows,
        List<ReportResult.SummaryMetric> summaryMetrics
) {
}
