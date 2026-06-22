package com.whut.lostfoundsys.controller;

import com.whut.lostfoundsys.common.result.ApiResult;
import com.whut.lostfoundsys.model.dto.LoginForm;
import com.whut.lostfoundsys.model.dto.RegisterForm;
import com.whut.lostfoundsys.model.entity.SysUser;
import com.whut.lostfoundsys.model.vo.LoginResult;
import com.whut.lostfoundsys.security.UserContext;
import com.whut.lostfoundsys.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 认证控制器
 * 处理用户登录、注册、获取当前用户信息
 */
@RestController
@RequestMapping("/api/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户登录
     */
    @PostMapping("/login")
    public ApiResult<LoginResult> login(@Valid @RequestBody LoginForm form) {
        LoginResult result = userService.login(form);
        return ApiResult.ok("登录成功", result);
    }

    /**
     * 用户注册
     */
    @PostMapping("/register")
    public ApiResult<Void> register(@Valid @RequestBody RegisterForm form) {
        userService.register(form);
        return ApiResult.ok();
    }

    /**
     * 获取当前登录用户信息（用于前端刷新用户状态）
     */
    @GetMapping("/info")
    public ApiResult<SysUser> info() {
        SysUser user = userService.getProfile(UserContext.currentUserId());
        return ApiResult.ok(user);
    }
}
