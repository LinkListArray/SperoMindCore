package com.speromind.auth.utils;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.time.Instant;
import java.util.Date;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * JWT 工具类测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("JWT 工具类测试")
class JwtUtilsTest {

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private JwtUtils jwtUtils;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);
    }

    @Test
    @DisplayName("测试生成访问令牌")
    void testGenerateAccessToken() {
        Long userId = 12345L;
        String username = "testuser";

        String token = jwtUtils.generateAccessToken(userId, username);

        assertNotNull(token);
        assertFalse(token.isEmpty());
        assertTrue(token.split("\\.").length == 3); // JWT格式：header.payload.signature
    }

    @Test
    @DisplayName("测试生成刷新令牌")
    void testGenerateRefreshToken() {
        Long userId = 12345L;
        String username = "testuser";

        String refreshToken = jwtUtils.generateRefreshToken(userId, username);

        assertNotNull(refreshToken);
        assertFalse(refreshToken.isEmpty());
        assertTrue(refreshToken.split("\\.").length == 3);
    }

    @Test
    @DisplayName("测试解析令牌")
    void testParseToken() {
        Long userId = 12345L;
        String username = "testuser";

        String token = jwtUtils.generateAccessToken(userId, username);

        var claims = jwtUtils.parseToken(token);

        assertNotNull(claims);
        assertEquals(userId.toString(), claims.getSubject());
        assertEquals(username, claims.get("username"));
        assertEquals("access", claims.get("type"));
        assertNotNull(claims.getId());
        assertNotNull(claims.getIssuedAt());
        assertNotNull(claims.getExpiration());
    }

    @Test
    @DisplayName("测试获取用户ID")
    void testGetUserId() {
        Long userId = 12345L;
        String username = "testuser";

        String token = jwtUtils.generateAccessToken(userId, username);

        Long extractedUserId = jwtUtils.getUserId(token);

        assertEquals(userId, extractedUserId);
    }

    @Test
    @DisplayName("测试获取用户名")
    void testGetUsername() {
        Long userId = 12345L;
        String username = "testuser";

        String token = jwtUtils.generateAccessToken(userId, username);

        String extractedUsername = jwtUtils.getUsername(token);

        assertEquals(username, extractedUsername);
    }

    @Test
    @DisplayName("测试获取令牌类型")
    void testGetTokenType() {
        Long userId = 12345L;
        String username = "testuser";

        String accessToken = jwtUtils.generateAccessToken(userId, username);
        String refreshToken = jwtUtils.generateRefreshToken(userId, username);

        assertEquals("access", jwtUtils.getTokenType(accessToken));
        assertEquals("refresh", jwtUtils.getTokenType(refreshToken));
    }

    @Test
    @DisplayName("测试验证有效令牌")
    void testValidateValidToken() {
        Long userId = 12345L;
        String username = "testuser";

        String token = jwtUtils.generateAccessToken(userId, username);

        boolean isValid = jwtUtils.validateToken(token);

        assertTrue(isValid);
    }

    @Test
    @DisplayName("测试验证无效令牌")
    void testValidateInvalidToken() {
        String invalidToken = "invalid.token.here";

        boolean isValid = jwtUtils.validateToken(invalidToken);

        assertFalse(isValid);
    }

    @Test
    @DisplayName("测试验证空令牌")
    void testValidateEmptyToken() {
        boolean isValid = jwtUtils.validateToken(null);
        assertFalse(isValid);

        isValid = jwtUtils.validateToken("");
        assertFalse(isValid);
    }

    @Test
    @DisplayName("测试令牌黑名单")
    void testTokenBlacklist() {
        Long userId = 12345L;
        String username = "testuser";

        String token = jwtUtils.generateAccessToken(userId, username);

        // 令牌应该有效
        assertTrue(jwtUtils.validateToken(token));

        // 加入黑名单
        jwtUtils.blacklistToken(token);

        // 验证Redis操作被调用
        verify(valueOperations).set(
            startsWith("jwt:blacklist:"),
            eq("1"),
            anyLong(),
            any()
        );

        // 模拟黑名单检查
        when(redisTemplate.hasKey(anyString())).thenReturn(true);
        
        // 令牌应该无效
        assertFalse(jwtUtils.validateToken(token));
    }

    @Test
    @DisplayName("测试从Authorization头提取令牌")
    void testExtractToken() {
        String token = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.test.signature";
        String authorization = "Bearer " + token;

        String extractedToken = jwtUtils.extractToken(authorization);

        assertEquals(token, extractedToken);
    }

    @Test
    @DisplayName("测试从无效Authorization头提取令牌")
    void testExtractTokenFromInvalidHeader() {
        assertNull(jwtUtils.extractToken(null));
        assertNull(jwtUtils.extractToken(""));
        assertNull(jwtUtils.extractToken("InvalidHeader"));
        assertNull(jwtUtils.extractToken("Bearer"));
        assertNull(jwtUtils.extractToken("Bearer "));
    }

    @Test
    @DisplayName("测试令牌过期")
    void testTokenExpiration() {
        // 这个测试需要创建一个立即过期的令牌
        // 由于当前实现使用固定过期时间，这里主要测试异常处理
        String expiredToken = "eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9.eyJzdWIiOiIxMjM0NSIsImV4cCI6MX0.invalid";

        assertThrows(SecurityException.class, () -> {
            jwtUtils.parseToken(expiredToken);
        });
    }

    @Test
    @DisplayName("测试令牌生成参数")
    void testTokenGenerationParameters() {
        Long userId = 99999L;
        String username = "testuser999";

        String accessToken = jwtUtils.generateAccessToken(userId, username);
        String refreshToken = jwtUtils.generateRefreshToken(userId, username);

        var accessClaims = jwtUtils.parseToken(accessToken);
        var refreshClaims = jwtUtils.parseToken(refreshToken);

        // 验证访问令牌过期时间较短（2小时）
        Instant accessExpiry = accessClaims.getExpiration().toInstant();
        Instant now = Instant.now();
        assertTrue(accessExpiry.isAfter(now));
        assertTrue(accessExpiry.isBefore(now.plusSeconds(7200 + 60))); // 允许1分钟误差

        // 验证刷新令牌过期时间较长（7天）
        Instant refreshExpiry = refreshClaims.getExpiration().toInstant();
        assertTrue(refreshExpiry.isAfter(now));
        assertTrue(refreshExpiry.isBefore(now.plusSeconds(604800 + 60))); // 允许1分钟误差
    }
}
