package com.motoshop.pattern.behavioral.template;

import java.math.BigDecimal;
import java.text.NumberFormat;
import java.util.List;
import java.util.Locale;

/**
 * <h3>Design Pattern: Template Method (Behavioral)</h3>
 *
 * <p><b>Vấn đề giải quyết:</b> Hệ thống cần xuất nhiều loại báo cáo khác nhau
 * (doanh thu, tồn kho, xe bán chạy) ra giao diện HTML và tệp CSV. Tất cả báo cáo
 * đều tuân theo cùng khung quy trình 4 bước cố định, chỉ khác nguồn dữ liệu và
 * cách tổng hợp chi tiết.</p>
 *
 * <p><b>Vai trò các lớp:</b></p>
 * <ul>
 *   <li>{@code AbstractReportGenerator}: AbstractClass định nghĩa Template Method
 *   {@link #generate()} ({@code final}) gọi theo đúng trình tự
 *   {@link #fetchData()} → {@link #aggregate(List)} → {@link #addHeader()} →
 *   {@link #format(String, ReportBody)}.</li>
 *   <li>{@link RevenueReportGenerator}, {@link InventoryReportGenerator},
 *   {@link TopSellingReportGenerator}: ConcreteClass cài đặt dữ liệu và công thức riêng từng báo cáo.</li>
 * </ul>
 *
 * @param <T> Kiểu phần tử dữ liệu thô được lấy ở bước {@code fetchData()}
 */
public abstract class AbstractReportGenerator<T> {

    private static final Locale VI_LOCALE = new Locale("vi", "VN");

    /**
     * Template method co dinh khung xu ly tao bao cao.
     */
    public final ReportResult generate() {
        List<T> rawData = fetchData();
        ReportBody body = aggregate(rawData);
        String headerNote = addHeader();
        return format(headerNote, body);
    }

    protected abstract List<T> fetchData();

    protected abstract ReportBody aggregate(List<T> rawData);

    /**
     * Hook cho phep lop con tuy chinh thong tin tieu de bo sung.
     */
    protected String addHeader() {
        return "Báo cáo quản trị hệ thống MotoShop";
    }

    protected abstract ReportResult format(String headerNote, ReportBody body);

    protected final ReportResult buildReportResult(String reportKey,
                                                   String title,
                                                   String headerNote,
                                                   ReportBody body) {
        String csv = toCsv(title, headerNote, body);
        return new ReportResult(
                reportKey,
                title,
                headerNote,
                body.columns(),
                body.rows(),
                body.summaryMetrics(),
                csv
        );
    }

    protected static String formatMoney(BigDecimal amount) {
        BigDecimal safe = amount != null ? amount : BigDecimal.ZERO;
        return NumberFormat.getInstance(VI_LOCALE).format(safe) + " ₫";
    }

    private String toCsv(String title, String headerNote, ReportBody body) {
        StringBuilder sb = new StringBuilder();
        sb.append('\uFEFF');
        sb.append(escapeCsv(title)).append('\n');
        if (headerNote != null && !headerNote.isBlank()) {
            sb.append(escapeCsv(headerNote)).append('\n');
        }
        appendCsvRow(sb, body.columns());
        for (List<String> row : body.rows()) {
            appendCsvRow(sb, row);
        }
        if (!body.summaryMetrics().isEmpty()) {
            sb.append('\n');
            appendCsvRow(sb, List.of("Tổng hợp", "Giá trị"));
            for (ReportResult.SummaryMetric metric : body.summaryMetrics()) {
                appendCsvRow(sb, List.of(metric.label(), metric.value()));
            }
        }
        return sb.toString();
    }

    private void appendCsvRow(StringBuilder sb, List<String> cells) {
        for (int i = 0; i < cells.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(escapeCsv(cells.get(i)));
        }
        sb.append('\n');
    }

    private String escapeCsv(String value) {
        String safe = value != null ? value : "";
        boolean mustQuote = safe.contains(",") || safe.contains("\"") || safe.contains("\n") || safe.contains("\r");
        String escaped = safe.replace("\"", "\"\"");
        return mustQuote ? "\"" + escaped + "\"" : escaped;
    }
}
