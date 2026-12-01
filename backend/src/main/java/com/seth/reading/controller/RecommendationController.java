package com.seth.reading.controller;

import com.seth.reading.common.Result;
import com.seth.reading.entity.RecommendationSummaryVO;
import com.seth.reading.entity.RecommendationVO;
import com.seth.reading.entity.User;
import com.seth.reading.service.RecommendationService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/recommend")
public class RecommendationController {

    private final RecommendationService recommendationService;

    public RecommendationController(RecommendationService recommendationService) {
        this.recommendationService = recommendationService;
    }

    @GetMapping("/summary/{studentId}")
    public Result<RecommendationSummaryVO> getSummary(@PathVariable Long studentId, Authentication authentication) {
        if (!canAccessStudent(authentication, studentId)) {
            return new Result<>(403, "无权限查看其他学生的推荐信息", null);
        }
        RecommendationSummaryVO summary = recommendationService.getSummary(studentId);
        if (summary == null) {
            return Result.error("学生不存在");
        }
        return Result.success(summary);
    }

    @GetMapping("/list/{studentId}")
    public Result<List<RecommendationVO>> list(@PathVariable Long studentId, Authentication authentication) {
        if (!canAccessStudent(authentication, studentId)) {
            return new Result<>(403, "无权限查看其他学生的推荐信息", null);
        }
        return Result.success(recommendationService.listByStudentId(studentId));
    }

    @PostMapping("/generate/{studentId}")
    public Result<List<RecommendationVO>> generate(@PathVariable Long studentId, Authentication authentication) {
        if (!canAccessStudent(authentication, studentId)) {
            return new Result<>(403, "无权限生成其他学生的推荐信息", null);
        }
        return Result.success("推荐生成成功", recommendationService.generate(studentId));
    }

    private boolean canAccessStudent(Authentication authentication, Long studentId) {
        if (authentication == null || !(authentication.getPrincipal() instanceof User currentUser)) {
            return false;
        }
        if (!"student".equalsIgnoreCase(currentUser.getRole())) {
            return true;
        }
        return currentUser.getStudentId() != null && currentUser.getStudentId().equals(studentId);
    }
}
