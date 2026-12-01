package com.seth.reading.controller;

import com.seth.reading.common.Result;
import com.seth.reading.entity.PythonTaskResult;
import com.seth.reading.service.PythonPipelineService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/pipeline")
public class PythonPipelineController {

    private final PythonPipelineService pythonPipelineService;

    public PythonPipelineController(PythonPipelineService pythonPipelineService) {
        this.pythonPipelineService = pythonPipelineService;
    }

    @PostMapping("/run")
    public Result<PythonTaskResult> runPipeline() {
        PythonTaskResult taskResult = pythonPipelineService.runPipeline();

        if (Boolean.TRUE.equals(taskResult.getSuccess())) {
            return Result.success("智能分析执行成功", taskResult);
        }

        return new Result<>(500, taskResult.getMessage(), taskResult);
    }
}