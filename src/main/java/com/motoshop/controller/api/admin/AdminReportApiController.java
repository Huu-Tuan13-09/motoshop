package com.motoshop.controller.api.admin;

import com.motoshop.pattern.behavioral.template.ReportResult;
import com.motoshop.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.nio.charset.StandardCharsets;

/**
 * RESTful API xem bao cao JSON va xuat CSV bang Template Method (chi Admin).
 */
@RestController
@RequestMapping("/api/v1/admin/reports")
public class AdminReportApiController {

    private final ReportService reportService;

    public AdminReportApiController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/{type}")
    public ResponseEntity<ReportResult> getReport(@PathVariable String type) {
        return ResponseEntity.ok(reportService.generateReport(type));
    }

    @GetMapping("/{type}/csv")
    public ResponseEntity<byte[]> exportCsv(@PathVariable String type) {
        ReportResult result = reportService.generateReport(type);
        byte[] bytes = result.csvContent().getBytes(StandardCharsets.UTF_8);
        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=\"motoshop-" + result.reportKey() + ".csv\"")
                .contentType(new MediaType("text", "csv", StandardCharsets.UTF_8))
                .body(bytes);
    }
}
