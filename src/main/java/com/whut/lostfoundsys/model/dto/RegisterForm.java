package com.whut.lostfoundsys.model.dto;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.Data;

/**
 * 用户注册请求DTO
 */
@Data
public class RegisterForm {

    @NotBlank(message = "用户名不能为空")
    @Size(min = 2, max = 50, message = "用户名长度2-50字符")
    private String username;

    @NotBlank(message = "密码不能为空")
    @Size(min = 4, max = 50, message = "密码长度4-50字符")
    private String password;

    @Size(max = 50, message = "昵称最长50字符")
    private String nickname;

    @Size(max = 20, message = "手机号最长20字符")
    private String mobile;

    @Size(max = 20, message = "学号最长20字符")
    private String studentNo;

    @Size(max = 100, message = "学院最长100字符")
    private String academy;
}
