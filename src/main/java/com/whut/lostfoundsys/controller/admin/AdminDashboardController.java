package com.whut.lostfoundsys.controller.admin;

import com.whut.lostfoundsys.common.result.ApiResult;
import com.whut.lostfoundsys.mapper.UserMapper;
import com.whut.lostfoundsys.model.vo.DashboardStats;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

/**
 * 管理后台：数据概览
 */
@RestController
@RequestMapping("/api/admin")
public class AdminDashboardController {

    private final UserMapper userMapper;

    public AdminDashboardController(UserMapper userMapper) {
        this.userMapper = userMapper;
    }

    /**
     * 首页统计数据
     */
    @GetMapping("/stats")
    public ApiResult<DashboardStats> stats() {
        DashboardStats stats = DashboardStats.builder()
                .totalArticles(userMapper.countArticles())
                .pendingClaims(userMapper.countPendingClaims())
                .totalUsers(userMapper.countUserList(null))
                .build();
        return ApiResult.ok(stats);
    }
}
