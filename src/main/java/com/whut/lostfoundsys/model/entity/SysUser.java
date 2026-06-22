package com.whut.lostfoundsys.model.entity;

import lombok.Data;

import java.time.LocalDateTime;

/**
 * 系统用户实体
 * 对应数据库表 sys_user
 */
@Data
public class SysUser {
    private Long id;
    private String username;
    private String password;
    private String nickname;
    private String mobile;
    private String email;
    private String studentNo;
    private String academy;
    private String avatarUrl;
    private String roleType;
    private Integer isActive;
    private Integer reputation;
    private LocalDateTime createTime;
    private LocalDateTime updateTime;
}
