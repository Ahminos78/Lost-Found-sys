package com.whut.lostfoundsys.controller;

import com.whut.lostfoundsys.common.result.ApiResult;
import com.whut.lostfoundsys.model.dto.PasswordChangeDTO;
import com.whut.lostfoundsys.model.entity.SysUser;
import com.whut.lostfoundsys.security.UserContext;
import com.whut.lostfoundsys.service.UserService;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;

/**
 * 个人中心控制器（需登录）
 */
@RestController
@RequestMapping("/api/user")
public class UserProfileController {

    private final UserService userService;

    public UserProfileController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 获取个人资料
     */
    @GetMapping("/profile")
    public ApiResult<SysUser> getProfile() {
        SysUser user = userService.getProfile(UserContext.currentUserId());
        return ApiResult.ok(user);
    }

    /**
     * 更新个人资料
     */
    @PutMapping("/profile")
    public ApiResult<Void> updateProfile(@RequestBody SysUser user) {
        userService.updateProfile(UserContext.currentUserId(), user);
        return ApiResult.ok();
    }

    /**
     * 修改密码
     */
    @PutMapping("/password")
    public ApiResult<Void> changePassword(@Valid @RequestBody PasswordChangeDTO dto) {
        userService.changePassword(UserContext.currentUserId(), dto);
        return ApiResult.ok();
    }
}
