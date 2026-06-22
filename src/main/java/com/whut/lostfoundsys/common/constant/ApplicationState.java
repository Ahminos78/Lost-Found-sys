package com.whut.lostfoundsys.common.constant;

/**
 * 认领申请状态枚举
 *
 * 状态流转规则：
 * PENDING → APPROVED (管理员审核通过，同时物品状态变更为CLAIMED)
 * PENDING → REJECTED (管理员驳回)
 * APPROVED、REJECTED 为终态，不可再变更
 */
public enum ApplicationState {

    PENDING("审核中"),
    APPROVED("已批准"),
    REJECTED("已驳回");

    private final String label;

    ApplicationState(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }
}
