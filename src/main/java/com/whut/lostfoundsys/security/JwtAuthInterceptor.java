package com.whut.lostfoundsys.security;

import com.whut.lostfoundsys.common.exception.AuthException;
import io.jsonwebtoken.Claims;
import io.jsonwebtoken.ExpiredJwtException;
import io.jsonwebtoken.JwtException;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Component;
import org.springframework.web.servlet.HandlerInterceptor;

/**
 * JWT认证拦截器
 * 从请求头中提取Bearer Token，验证后设置用户上下文
 * 未登录请求（白名单路径除外）直接返回401
 */
@Component
public class JwtAuthInterceptor implements HandlerInterceptor {

    private static final Logger log = LoggerFactory.getLogger(JwtAuthInterceptor.class);
    private static final String AUTH_HEADER = "Authorization";
    private static final String TOKEN_PREFIX = "Bearer ";

    private final TokenManager tokenManager;

    public JwtAuthInterceptor(TokenManager tokenManager) {
        this.tokenManager = tokenManager;
    }

    @Override
    public boolean preHandle(HttpServletRequest request,
                             HttpServletResponse response,
                             Object handler) {
        // 放行 OPTIONS 预检请求
        if ("OPTIONS".equalsIgnoreCase(request.getMethod())) {
            return true;
        }

        // GET 请求的公开接口：无需认证即可访问
        if ("GET".equalsIgnoreCase(request.getMethod()) && isPublicPath(request.getRequestURI())) {
            return true;
        }

        // 提取Token
        String token = extractToken(request);
        if (token == null || token.isBlank()) {
            throw new AuthException("请先登录后再访问");
        }

        // 验证Token
        try {
            Claims claims = tokenManager.parseToken(token);
            Long userId = claims.get("userId", Long.class);
            String username = claims.getSubject();
            String roleType = claims.get("roleType", String.class);

            // 设置用户上下文
            UserPrincipal principal = new UserPrincipal(userId, username, roleType);
            UserContext.setCurrentUser(principal);

            log.debug("用户认证成功: userId={}, role={}", userId, roleType);
            return true;

        } catch (ExpiredJwtException e) {
            throw new AuthException("登录信息已过期，请重新登录");
        } catch (JwtException e) {
            throw new AuthException("无效的身份凭证");
        }
    }

    @Override
    public void afterCompletion(HttpServletRequest request,
                                HttpServletResponse response,
                                Object handler,
                                Exception ex) {
        // 请求结束后清除ThreadLocal，避免内存泄漏
        UserContext.clear();
    }

    /**
     * 判断是否为 GET 公开路径
     */
    private boolean isPublicPath(String uri) {
        return uri.startsWith("/api/articles") || uri.startsWith("/api/categories");
    }

    /**
     * 从请求头中提取Bearer Token
     */
    private String extractToken(HttpServletRequest request) {
        String authHeader = request.getHeader(AUTH_HEADER);
        if (authHeader != null && authHeader.startsWith(TOKEN_PREFIX)) {
            return authHeader.substring(TOKEN_PREFIX.length());
        }
        return null;
    }
}
