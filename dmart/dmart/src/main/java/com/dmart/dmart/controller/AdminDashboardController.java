package com.dmart.dmart.controller;

import java.time.Year;
import java.util.List;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;
import com.dmart.dmart.dto.DashboardSummaryDTO;
import com.dmart.dmart.dto.RevenuePointDTO;
import com.dmart.dmart.dto.TopProductDTO;
import com.dmart.dmart.service.ReportService;

@RestController
@RequestMapping("/api/admin/dashboard")
public class AdminDashboardController {
    private final ReportService reportService;

    public AdminDashboardController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/summary")
    public DashboardSummaryDTO summary() {
        return reportService.getSummary();
    }

    @GetMapping("/revenue/monthly")
    public List<RevenuePointDTO> monthlyRevenue(@RequestParam(required = false) Integer year) {
        int targetYear = (year != null) ? year : Year.now().getValue();
        return reportService.getMonthlyRevenue(targetYear);
    }

    @GetMapping("/revenue/yearly")
    public List<RevenuePointDTO> yearlyRevenue() {
        return reportService.getYearlyRevenue();
    }

    @GetMapping("/top-selling")
    public List<TopProductDTO> topSelling() {
        return reportService.getTop10BestSelling();
    }

    @GetMapping("/slow-selling")
    public List<TopProductDTO> slowSelling() {
        return reportService.getTop10SlowSelling();
    }
}