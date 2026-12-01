package com.seth.reading.controller;

import com.seth.reading.common.Result;
import com.seth.reading.entity.BookCategoryRankVO;
import com.seth.reading.entity.BorrowTrendVO;
import com.seth.reading.entity.DashboardOverviewVO;
import com.seth.reading.entity.RecentWarningVO;
import com.seth.reading.service.DashboardService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/dashboard")
public class DashboardController {

    private final DashboardService dashboardService;

    public DashboardController(DashboardService dashboardService) {
        this.dashboardService = dashboardService;
    }

    @GetMapping("/overview")
    public Result<DashboardOverviewVO> getOverview() {
        return Result.success(dashboardService.getOverview());
    }

    @GetMapping("/borrowTrend")
    public Result<List<BorrowTrendVO>> getBorrowTrend() {
        return Result.success(dashboardService.getBorrowTrend());
    }

    @GetMapping("/bookCategoryRank")
    public Result<List<BookCategoryRankVO>> getBookCategoryRank() {
        return Result.success(dashboardService.getBookCategoryRank());
    }

    @GetMapping("/recentWarnings")
    public Result<List<RecentWarningVO>> getRecentWarnings() {
        return Result.success(dashboardService.getRecentWarnings());
    }
}