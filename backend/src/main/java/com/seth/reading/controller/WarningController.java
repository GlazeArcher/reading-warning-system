package com.seth.reading.controller;

import com.seth.reading.common.PageResult;
import com.seth.reading.common.Result;
import com.seth.reading.entity.WarningDetailVO;
import com.seth.reading.entity.WarningListVO;
import com.seth.reading.entity.WarningOverviewVO;
import com.seth.reading.entity.WarningPageQuery;
import com.seth.reading.entity.WarningTrendVO;
import com.seth.reading.entity.PythonTaskResult;
import com.seth.reading.service.PythonPipelineService;
import com.seth.reading.service.WarningService;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/warning")
public class WarningController {

    private final WarningService warningService;
    private final PythonPipelineService pythonPipelineService;

    public WarningController(WarningService warningService, PythonPipelineService pythonPipelineService) {
        this.warningService = warningService;
        this.pythonPipelineService = pythonPipelineService;
    }

    @PostMapping("/generate")
    public Result<PythonTaskResult> generate() {
        PythonTaskResult taskResult = pythonPipelineService.runPipeline();
        if (Boolean.TRUE.equals(taskResult.getSuccess())) {
            return Result.success("预警及关联画像、推荐已重新生成", taskResult);
        }
        return new Result<>(500, taskResult.getMessage(), taskResult);
    }

    @GetMapping("/overview")
    public Result<WarningOverviewVO> overview() {
        return Result.success(warningService.getOverview());
    }

    @GetMapping("/page")
    public Result<PageResult<WarningListVO>> page(WarningPageQuery query) {
        return Result.success(warningService.page(query));
    }

    @GetMapping("/detail/{studentId}")
    public Result<WarningDetailVO> detail(@PathVariable Long studentId) {
        WarningDetailVO detail = warningService.getDetail(studentId);
        if (detail == null) {
            return Result.error("未找到该学生预警信息");
        }
        return Result.success(detail);
    }

    @GetMapping("/trend/{studentId}")
    public Result<List<WarningTrendVO>> getTrend(@PathVariable Long studentId) {
        return Result.success(warningService.getStudentBorrowTrend(studentId));
    }
}
