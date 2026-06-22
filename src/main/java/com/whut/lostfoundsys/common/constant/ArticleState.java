package com.whut.lostfoundsys.common.constant;

/**
 * 物品状态枚举
 *
 * 状态流转规则：
 * PENDING → CLAIMED  (认领申请被管理员批准)
 * PENDING → EXPIRED  (超过过期时间自动下架，或管理员手动下架)
 */
public enum ArticleState {

    PENDING("待认领"),
    CLAIMED("已认领"),
    EXPIRED("已过期");

    private final String label;

    ArticleState(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    /**
     * 判断是否可以从此状态变更到目标状态
     */
    public boolean canTransitionTo(ArticleState target) {
        return switch (this) {
            case PENDING -> target == CLAIMED || target == EXPIRED;
            case CLAIMED, EXPIRED -> false;
        };
    }
}
