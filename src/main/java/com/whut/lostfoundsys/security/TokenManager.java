package com.whut.lostfoundsys.security;

import io.jsonwebtoken.Claims;
import io.jsonwebtoken.JwtException;
import io.jsonwebtoken.Jwts;
import io.jsonwebtoken.security.Keys;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Component;

import javax.crypto.SecretKey;
import java.util.Base64;
import java.util.Date;
import java.util.Map;

/**
 * JWT 令牌管理器
 * 负责Token的生成、解析、有效性验证
 */
@Component
public class TokenManager {

    private static final Logger log = LoggerFactory.getLogger(TokenManager.class);

    private final SecretKey secretKey;
    private final long expiration;

    /**
     * 构造函数注入JWT配置
     *
     * @param secret     Base64编码的签名密钥
     * @param expiration 令牌有效秒数
     */
    public TokenManager(@Value("${jwt.secret}") String secret,
                        @Value("${jwt.expiration}") long expiration) {
        byte[] keyBytes = Base64.getDecoder().decode(secret);
        this.secretKey = Keys.hmacShaKeyFor(keyBytes);
        this.expiration = expiration;
    }

    /**
     * 生成JWT令牌
     *
     * @param userId   用户ID
     * @param username 用户名
     * @param roleType 角色类型
     * @return JWT签名字符串
     */
    public String createToken(Long userId, String username, String roleType) {
        Date now = new Date();
        Date expiry = new Date(now.getTime() + expiration * 1000);

        Map<String, Object> claims = Map.of(
                "userId", userId,
                "username", username,
                "roleType", roleType
        );

        String token = Jwts.builder()
                .claims(claims)
                .subject(username)
                .issuedAt(now)
                .expiration(expiry)
                .signWith(secretKey)
                .compact();

        log.debug("JWT令牌已生成: username={}, role={}", username, roleType);
        return token;
    }

    /**
     * 解析并验证JWT令牌，返回Claims
     *
     * @param token JWT字符串
     * @return 令牌中包含的Claims
     * @throws JwtException 令牌无效或已过期
     */
    public Claims parseToken(String token) throws JwtException {
        return Jwts.parser()
                .verifyWith(secretKey)
                .build()
                .parseSignedClaims(token)
                .getPayload();
    }

    /**
     * 检查令牌是否有效
     */
    public boolean isValid(String token) {
        try {
            parseToken(token);
            return true;
        } catch (JwtException e) {
            log.debug("JWT令牌验证失败: {}", e.getMessage());
            return false;
        }
    }
}
