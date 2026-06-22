package com.whut.lostfoundsys.model.vo;

import lombok.AllArgsConstructor;
import lombok.Data;

/**
 * 登录成功响应VO
 */
@Data
@AllArgsConstructor
public class LoginResult {
    private String token;
    private String username;
    private String nickname;
    private String roleType;
}
