package com.seth.reading.controller;

import com.seth.reading.common.Result;
import com.seth.reading.entity.StudentProfileVO;
import com.seth.reading.entity.User;
import com.seth.reading.service.StudentProfileService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;
import com.seth.reading.entity.ProfileDistributionVO;
import java.util.List;

@RestController
@RequestMapping("/profile")
public class StudentProfileController {

    private final StudentProfileService studentProfileService;

    public StudentProfileController(StudentProfileService studentProfileService) {
        this.studentProfileService = studentProfileService;
    }

    @GetMapping("/list")
    public Result<List<StudentProfileVO>> list() {
        return Result.success(studentProfileService.list());
    }

    @GetMapping("/{studentId}")
    public Result<StudentProfileVO> detail(@PathVariable Long studentId, Authentication authentication) {
        if (!canAccessStudent(authentication, studentId)) {
            return new Result<>(403, "无权限查看其他学生的阅读画像", null);
        }
        StudentProfileVO vo = studentProfileService.getByStudentId(studentId);
        if (vo == null) {
            return Result.error("学生画像不存在");
        }
        return Result.success(vo);
    }

    @GetMapping("/distribution")
    public Result<List<ProfileDistributionVO>> getDistribution() {
        return Result.success(studentProfileService.getProfileDistribution());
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
