package com.whut.lostfoundsys.security;

/**
 * 当前请求用户上下文信息
 * 使用 record 类保持简洁和不可变性
 */
public record UserPrincipal(
        Long userId,
        String username,
        String roleType
) {
    /**
     * 判断当前用户是否为管理员
     */
    public boolean isAdministrator() {
        return "ADMIN".equals(roleType);
    }
}
