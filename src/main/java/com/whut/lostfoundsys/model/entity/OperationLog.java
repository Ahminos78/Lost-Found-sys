package com.whut.lostfoundsys.model.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 操作审计日志实体
 * 对应数据库表 operation_log
 */
@Data
public class OperationLog {
    private Long id;
    private Long operatorId;
    private String actionType;
    private String entityType;
    private Long entityId;
    private String changeSummary;
    private String requestIp;
    private LocalDateTime createTime;
}
