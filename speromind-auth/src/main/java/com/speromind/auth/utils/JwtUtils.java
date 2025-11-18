package com.speromind.auth.utils;

import io.jsonwebtoken.*;
import io.jsonwebtoken.security.Keys;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.stereotype.Component;

import jakarta.annotation.PostConstruct;
import javax.crypto.SecretKey;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.Date;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * JWT 工具类
 * 使用HS256算法生成和解析JWT令牌
 */
@Slf4j
@Component
public class JwtUtils {

    @Value("${jwt.secret:speromind-default-secret-key-for-jwt-token-generation}")
    private String secret;

    @Value("${jwt.access-token-expiration:7200}")
    private Long accessTokenExpiration; // 2小时

    @Value("${jwt.refresh-token-expiration:604800}")
    private Long refreshTokenExpiration; // 7天

    @Value("${jwt.issuer:speromind}")
    private String issuer;

    private final RedisTemplate<String, String> redisTemplate;
    private SecretKey key;

    public JwtUtils(RedisTemplate<String, String> redisTemplate) {
        this.redisTemplate = redisTemplate;
    }

    @PostConstruct
    public void init() {
        // 使用HS256算法（简化版，生产环境建议使用RS256）
        this.key = Keys.hmacShaKeyFor(secret.getBytes(StandardCharsets.UTF_8));
    }

    /**
     * 生成访问令牌
     */
    public String generateAccessToken(Long userId, String username) {
        Instant now = Instant.now();
        Instant expiryDate = now.plus(accessTokenExpiration, ChronoUnit.SECONDS);

        return Jwts.builder()
                .issuer(issuer)
                .subject(String.valueOf(userId))
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiryDate))
                .claim("username", username)
                .claim("type", "access")
                .id(UUID.randomUUID().toString())
                .signWith(key)
                .compact();
    }

    /**
     * 生成刷新令牌
     */
    public String generateRefreshToken(Long userId, String username) {
        Instant now = Instant.now();
        Instant expiryDate = now.plus(refreshTokenExpiration, ChronoUnit.SECONDS);

        return Jwts.builder()
                .issuer(issuer)
                .subject(String.valueOf(userId))
                .issuedAt(Date.from(now))
                .expiration(Date.from(expiryDate))
                .claim("username", username)
                .claim("type", "refresh")
                .id(UUID.randomUUID().toString())
                .signWith(key)
                .compact();
    }

    /**
     * 解析JWT令牌
     */
    public Claims parseToken(String token) {
        try {
            return Jwts.parser()
                    .verifyWith(key)
                    .build()
                    .parseSignedClaims(token)
                    .getPayload();
        } catch (ExpiredJwtException e) {
            log.warn("JWT令牌已过期: {}", e.getMessage());
            throw new SecurityException("令牌已过期");
        } catch (UnsupportedJwtException e) {
            log.warn("不支持的JWT令牌: {}", e.getMessage());
            throw new SecurityException("不支持的令牌");
        } catch (MalformedJwtException e) {
            log.warn("JWT令牌格式错误: {}", e.getMessage());
            throw new SecurityException("令牌格式错误");
        } catch (SecurityException e) {
            log.warn("JWT令牌签名无效: {}", e.getMessage());
            throw new SecurityException("令牌签名无效");
        } catch (IllegalArgumentException e) {
            log.warn("JWT令牌参数异常: {}", e.getMessage());
            throw new SecurityException("令牌参数异常");
        }
    }

    /**
     * 获取用户ID
     */
    public Long getUserId(String token) {
        Claims claims = parseToken(token);
        return Long.valueOf(claims.getSubject());
    }

    /**
     * 获取用户名
     */
    public String getUsername(String token) {
        Claims claims = parseToken(token);
        return claims.get("username", String.class);
    }

    /**
     * 获取令牌类型
     */
    public String getTokenType(String token) {
        Claims claims = parseToken(token);
        return claims.get("type", String.class);
    }

    /**
     * 获取令牌ID
     */
    public String getTokenId(String token) {
        Claims claims = parseToken(token);
        return claims.getId();
    }

    /**
     * 验证令牌是否有效
     */
    public boolean validateToken(String token) {
        try {
            parseToken(token);
            
            // 检查是否在黑名单中
            String tokenId = getTokenId(token);
            if (isTokenBlacklisted(tokenId)) {
                return false;
            }
            
            return true;
        } catch (Exception e) {
            log.debug("JWT令牌验证失败: {}", e.getMessage());
            return false;
        }
    }

    /**
     * 将令牌加入黑名单
     */
    public void blacklistToken(String token) {
        try {
            Claims claims = parseToken(token);
            String tokenId = claims.getId();
            Date expiration = claims.getExpiration();
            
            // 将令牌ID加入Redis黑名单，设置过期时间为令牌剩余时间
            long ttl = expiration.getTime() - System.currentTimeMillis();
            if (ttl > 0) {
                redisTemplate.opsForValue().set("jwt:blacklist:" + tokenId, "1", ttl, TimeUnit.MILLISECONDS);
                log.info("JWT令牌已加入黑名单: {}", tokenId);
            }
        } catch (Exception e) {
            log.error("将JWT令牌加入黑名单失败", e);
        }
    }

    /**
     * 检查令牌是否在黑名单中
     */
    private boolean isTokenBlacklisted(String tokenId) {
        String key = "jwt:blacklist:" + tokenId;
        return Boolean.TRUE.equals(redisTemplate.hasKey(key));
    }

    /**
     * 从Authorization头中提取令牌
     */
    public String extractToken(String authorization) {
        if (authorization != null && authorization.startsWith("Bearer ")) {
            return authorization.substring(7);
        }
        return null;
    }
}
