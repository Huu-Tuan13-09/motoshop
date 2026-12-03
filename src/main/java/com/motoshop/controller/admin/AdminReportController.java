package com.motoshop.controller.admin;

import com.motoshop.pattern.behavioral.template.ReportResult;
import com.motoshop.service.ReportService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;

import java.nio.charset.StandardCharsets;

/**
 * Controller xem bao cao HTML va xuat CSV bang Template Method (chi Admin).
 */
@Controller
@RequestMapping("/admin/reports")
public class AdminReportController {

    private final ReportService reportService;

    public AdminReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping
    public String defaultReport() {
        return "redirect:/admin/reports/revenue";
    }

    @GetMapping("/{type}")
    public String viewReport(@PathVariable String type, Model model) {
        ReportResult result = reportService.generateReport(type);
        model.addAttribute("report", result);
        return "admin/reports";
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
