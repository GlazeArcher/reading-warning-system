package com.seth.reading.controller;

import com.seth.reading.common.Result;
import com.seth.reading.entity.*;
import com.seth.reading.service.AnalysisService;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/analysis")
public class AnalysisController {

    private final AnalysisService analysisService;

    public AnalysisController(AnalysisService analysisService) {
        this.analysisService = analysisService;
    }

    @GetMapping("/studentRank")
    public Result<List<StudentRankVO>> getStudentRank(AnalysisQuery query) {
        return Result.success(analysisService.getStudentRank(query));
    }

    @GetMapping("/categoryDistribution")
    public Result<List<CategoryDistributionVO>> getCategoryDistribution(AnalysisQuery query) {
        return Result.success(analysisService.getCategoryDistribution(query));
    }

    @GetMapping("/monthlyTrend")
    public Result<List<MonthlyTrendVO>> getMonthlyTrend(AnalysisQuery query) {
        return Result.success(analysisService.getMonthlyTrend(query));
    }

    @GetMapping("/classBorrowStats")
    public Result<List<ClassBorrowStatVO>> getClassBorrowStats(AnalysisQuery query) {
        return Result.success(analysisService.getClassBorrowStats(query));
    }
}