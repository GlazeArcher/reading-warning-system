package com.seth.reading.controller;

import com.seth.reading.common.PageResult;
import com.seth.reading.common.Result;
import com.seth.reading.entity.Student;
import com.seth.reading.entity.StudentPageQuery;
import com.seth.reading.entity.User;
import com.seth.reading.service.StudentService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/student")
public class StudentController {

    private final StudentService studentService;

    public StudentController(StudentService studentService) {
        this.studentService = studentService;
    }

    @GetMapping("/list")
    public Result<List<Student>> list() {
        List<Student> list = studentService.list();
        return Result.success(list);
    }

    @GetMapping("/me")
    public Result<Student> me(Authentication authentication) {
        if (authentication == null || !(authentication.getPrincipal() instanceof User currentUser)) {
            return new Result<>(401, "未登录", null);
        }
        if (currentUser.getStudentId() == null) {
            return Result.error("当前账号未绑定学生档案");
        }

        Student student = studentService.getById(currentUser.getStudentId());
        if (student == null) {
            return Result.error("当前账号绑定的学生档案不存在");
        }
        return Result.success(student);
    }

    @GetMapping("/page")
    public Result<PageResult<Student>> page(StudentPageQuery query) {
        return Result.success(studentService.page(query));
    }

    @GetMapping("/{id}")
    public Result<Student> getById(@PathVariable Long id) {
        Student student = studentService.getById(id);

        if (student == null) {
            return Result.error("学生不存在");
        }

        return Result.success(student);
    }

    @PostMapping
    public Result<String> add(@RequestBody Student student) {
        boolean success = studentService.add(student);

        if (!success) {
            return Result.error("新增学生失败");
        }

        return Result.success("新增学生成功", null);
    }

    @PutMapping
    public Result<String> update(@RequestBody Student student) {
        if (student.getId() == null) {
            return Result.error("学生ID不能为空");
        }

        boolean success = studentService.update(student);

        if (!success) {
            return Result.error("修改学生失败");
        }

        return Result.success("修改学生成功", null);
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        boolean success = studentService.deleteById(id);

        if (!success) {
            return Result.error("删除学生失败");
        }

        return Result.success("删除学生成功", null);
    }

    @GetMapping("/grades")
    public Result<List<String>> getGrades() {
        return Result.success(studentService.getAllGrades());
    }

    @GetMapping("/classes")
    public Result<List<String>> getClassNames() {
        return Result.success(studentService.getAllClassNames());
    }
}
