package com.whut.lostfoundsys.model.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 认领申请实体
 * 对应数据库表 claim_application
 */
@Data
public class ClaimApplication {
    private Long id;
    private Long articleId;
    private Long applicantId;
    private String claimReason;
    private String proofMaterial;
    private String applyState;
    private Integer adminEndorsed;
    private String reviewComment;
    private Long reviewerId;
    private LocalDateTime reviewTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // ---- 联表查询的扩展字段 ----
    /** 物品标题（JOIN lost_article） */
    private String articleTitle;
    /** 物品类型 LOST/FOUND（JOIN lost_article） */
    private String articleType;
    /** 申请人昵称（JOIN sys_user） */
    private String applicantName;
}
