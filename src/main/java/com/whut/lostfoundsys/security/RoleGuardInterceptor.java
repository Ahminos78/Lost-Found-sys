package com.whut.lostfoundsys.security;

import com.whut.lostfoundsys.common.exception.AuthException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * 管理员角色拦截器
 * 在JWT认证之后执行，校验当前用户是否具有管理员权限
 */
@Component
public class RoleGuardInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(RoleGuardInterceptor.class);

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        UserPrincipal currentUser = UserContext.currentUser();
        if (currentUser == null) {
            throw new AuthException("请先登录");
        }

        if (!currentUser.isAdministrator()) {
            log.warn("权限拒绝: 用户 {} 尝试访问管理员接口 {}",
                     currentUser.username(), request.getRequestURI());
            throw new AuthException("权限不足，仅管理员可访问此功能");
        }

        return true;
    }
}
