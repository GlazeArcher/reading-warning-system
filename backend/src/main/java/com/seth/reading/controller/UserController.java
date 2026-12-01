package com.seth.reading.controller;

import com.seth.reading.common.Result;
import com.seth.reading.config.JwtUtil;
import com.seth.reading.entity.*;
import com.seth.reading.service.UserService;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/user")
public class UserController {

    private final UserService userService;
    private final JwtUtil jwtUtil;

    public UserController(UserService userService, JwtUtil jwtUtil) {
        this.userService = userService;
        this.jwtUtil = jwtUtil;
    }

    @PostMapping("/login")
    public Result<LoginResponseVO> login(@RequestBody LoginRequest loginRequest) {
        User user = userService.login(loginRequest);

        if (user == null) {
            return Result.error("用户名或密码错误");
        }

        String token = jwtUtil.generateToken(user);

        LoginUserVO loginUserVO = new LoginUserVO();
        loginUserVO.setId(user.getId());
        loginUserVO.setStudentId(user.getStudentId());
        loginUserVO.setUsername(user.getUsername());
        loginUserVO.setRealName(user.getRealName());
        loginUserVO.setRole(user.getRole());
        loginUserVO.setStatus(user.getStatus());

        LoginResponseVO responseVO = new LoginResponseVO();
        responseVO.setToken(token);
        responseVO.setUser(loginUserVO);

        return Result.success("登录成功", responseVO);
    }

    @GetMapping("/me")
    public Result<LoginUserVO> me(Authentication authentication) {
        if (authentication == null || authentication.getPrincipal() == null) {
            return Result.error("未登录");
        }

        User currentUser = (User) authentication.getPrincipal();

        LoginUserVO vo = new LoginUserVO();
        vo.setId(currentUser.getId());
        vo.setStudentId(currentUser.getStudentId());
        vo.setUsername(currentUser.getUsername());
        vo.setRealName(currentUser.getRealName());
        vo.setRole(currentUser.getRole());
        vo.setStatus(currentUser.getStatus());

        return Result.success(vo);
    }
}
