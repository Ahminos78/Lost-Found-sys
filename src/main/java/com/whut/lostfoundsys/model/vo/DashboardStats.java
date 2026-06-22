package com.whut.lostfoundsys.model.vo;

import lombok.Builder;
import lombok.Data;

/**
 * 管理后台统计概览VO
 */
@Data
@Builder
public class DashboardStats {
    private long totalArticles;
    private long totalUsers;
    private long pendingClaims;
}
