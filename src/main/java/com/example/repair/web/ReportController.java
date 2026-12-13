package com.example.repair.web;

import com.example.repair.application.ReportService;
import com.example.repair.application.WorkloadReport;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/workload")
    public WorkloadReportDto workload() {
        WorkloadReport report = reportService.buildWorkloadReport();
        WorkloadReportDto dto = new WorkloadReportDto();
        dto.setByStatus(report.getByStatus());
        dto.setOverdueCount(report.getOverdueCount());
        return dto;
    }
}
