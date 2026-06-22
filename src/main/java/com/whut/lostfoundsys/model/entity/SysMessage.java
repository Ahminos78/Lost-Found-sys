package com.whut.lostfoundsys.model.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统消息通知实体
 * 对应数据库表 sys_message
 */
@Data
public class SysMessage {
    private Long id;
    private Long recipientId;
    private String msgType;
    private String msgTitle;
    private String msgBody;
    private Integer isRead;
    private Long bizReference;
    private LocalDateTime createTime;
}
