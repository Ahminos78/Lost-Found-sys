package com.whut.lostfoundsys.controller.admin;

import com.whut.lostfoundsys.common.result.ApiResult;
import com.whut.lostfoundsys.common.result.PageView;
import com.whut.lostfoundsys.model.entity.SysUser;
import com.whut.lostfoundsys.service.UserService;
import org.springframework.web.bind.annotation.*;

/**
 * 管理后台：用户管理
 */
@RestController
@RequestMapping("/api/admin/users")
public class AdminUserController {

    private final UserService userService;

    public AdminUserController(UserService userService) {
        this.userService = userService;
    }

    /**
     * 用户列表（支持关键词搜索）
     */
    @GetMapping
    public ApiResult<PageView<SysUser>> list(
            @RequestParam(required = false) String keyword,
            @RequestParam(defaultValue = "1") int page,
            @RequestParam(defaultValue = "10") int size) {
        return ApiResult.ok(userService.listUsers(keyword, page, size));
    }

    /**
     * 切换用户启用/禁用状态
     */
    @PutMapping("/{id}/toggle-status")
    public ApiResult<Void> toggleStatus(@PathVariable Long id) {
        userService.toggleUserStatus(id);
        return ApiResult.ok();
    }
}
