package com.whut.lostfoundsys.config;

import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.security.crypto.bcrypt.BCryptPasswordEncoder;
import org.springframework.security.crypto.password.PasswordEncoder;

/**
 * 安全相关Bean配置
 * 提供BCrypt密码加密器
 */
@Configuration
public class SecurityBeans {

    /**
     * BCrypt 密码编码器（强度10）
     */
    @Bean
    public PasswordEncoder passwordEncoder() {
        return new BCryptPasswordEncoder(10);
    }
}
