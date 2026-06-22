package com.whut.lostfoundsys.model.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 失物/拾物信息实体
 * 对应数据库表 lost_article
 */
@Data
public class LostArticle {
    private Long id;
    private String articleType;
    private String title;
    private String description;
    private Long categoryId;
    private String pictureUrls;
    private String locationInfo;
    private LocalDateTime happenedAt;
    private String contactPerson;
    private String contactTel;
    private String contactQq;
    private String contactWx;
    private String articleState;
    private Long publisherId;
    private Long claimantId;
    private LocalDateTime expiryTime;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // ---- 联表查询的扩展字段 ----
    /** 分类名称（JOIN goods_category） */
    private String categoryName;
    /** 发布者昵称（JOIN sys_user） */
    private String publisherName;
}
