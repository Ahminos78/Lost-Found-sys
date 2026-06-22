package com.whut.lostfoundsys.security;

/**
 * 用户上下文持有者
 * 基于 ThreadLocal 存储当前请求的用户信息，确保线程安全
 */
public final class UserContext {

    private static final ThreadLocal<UserPrincipal> CURRENT_USER = new ThreadLocal<>();

    private UserContext() {
        // 工具类禁止实例化
    }

    /**
     * 设置当前请求的用户信息
     */
    public static void setCurrentUser(UserPrincipal user) {
        CURRENT_USER.set(user);
    }

    /**
     * 获取当前用户信息
     *
     * @return 当前用户，如果未登录则返回null
     */
    public static UserPrincipal currentUser() {
        return CURRENT_USER.get();
    }

    /**
     * 获取当前用户ID
     */
    public static Long currentUserId() {
        UserPrincipal user = CURRENT_USER.get();
        return user != null ? user.userId() : null;
    }

    /**
     * 获取当前用户名
     */
    public static String currentUsername() {
        UserPrincipal user = CURRENT_USER.get();
        return user != null ? user.username() : null;
    }

    /**
     * 判断当前用户是否为管理员
     */
    public static boolean isAdministrator() {
        UserPrincipal user = CURRENT_USER.get();
        return user != null && user.isAdministrator();
    }

    /**
     * 清除上下文（请求结束时调用，防止内存泄漏）
     */
    public static void clear() {
        CURRENT_USER.remove();
    }
}
