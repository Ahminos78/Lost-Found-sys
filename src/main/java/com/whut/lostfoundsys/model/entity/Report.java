package com.whut.lostfoundsys.model.entity;

import lombok.Data;
import java.time.LocalDateTime;

@Data
public class Report {
    private Long id;
    private Long reporterId;
    private String targetType;
    private Long targetId;
    private String reason;
    private String status;
    private Long handledBy;
    private String handleComment;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;

    // 联表字段
    private String reporterName;
}
