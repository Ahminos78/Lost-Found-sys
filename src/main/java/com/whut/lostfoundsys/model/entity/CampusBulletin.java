package com.whut.lostfoundsys.model.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 校园公告实体
 * 对应数据库表 campus_bulletin
 */
@Data
public class CampusBulletin {
    private Long id;
    private String subject;
    private String body;
    private Integer isPinned;
    private Long authorId;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
