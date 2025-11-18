package com.speromind.auth.service.impl;

import com.speromind.api.dto.LoginDTO;
import com.speromind.api.vo.LoginVO;
import com.speromind.api.vo.UserInfoVO;
import com.speromind.auth.service.AuthService;
import com.speromind.auth.utils.JwtUtils;
import com.speromind.common.enums.ErrorCode;
import com.speromind.common.exception.BusinessException;
import com.speromind.system.entity.User;
import com.speromind.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.data.redis.core.ValueOperations;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 认证服务实现类测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("认证服务实现类测试")
class AuthServiceImplTest {

    @Mock
    private UserService userService;

    @Mock
    private PasswordEncoder passwordEncoder;

    @Mock
    private JwtUtils jwtUtils;

    @Mock
    private RedisTemplate<String, String> redisTemplate;

    @Mock
    private ValueOperations<String, String> valueOperations;

    @InjectMocks
    private AuthServiceImpl authService;

    private User testUser;
    private LoginDTO validLoginDTO;

    @BeforeEach
    void setUp() {
        when(redisTemplate.opsForValue()).thenReturn(valueOperations);

        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("$2a$10$encodedPassword");
        testUser.setNickname("测试用户");
        testUser.setEmail("test@example.com");
        testUser.setStatus(1);

        validLoginDTO = new LoginDTO();
        validLoginDTO.setUsername("testuser");
        validLoginDTO.setPassword("password123");
        validLoginDTO.setCaptcha("123456");
        validLoginDTO.setCaptchaKey("test-key");
    }

    @Test
    @DisplayName("测试成功登录")
    void testSuccessfulLogin() {
        // 准备测试数据
        when(userService.selectByUsername("testuser")).thenReturn(testUser);
        when(passwordEncoder.matches("password123", "$2a$10$encodedPassword")).thenReturn(true);
        when(valueOperations.get("captcha:test-key")).thenReturn("123456");
        when(jwtUtils.generateAccessToken(1L, "testuser")).thenReturn("access-token");
        when(jwtUtils.generateRefreshToken(1L, "testuser")).thenReturn("refresh-token");

        // 执行测试
        LoginVO result = authService.login(validLoginDTO, "127.0.0.1");

        // 验证结果
        assertNotNull(result);
        assertEquals("access-token", result.getAccessToken());
        assertEquals("refresh-token", result.getRefreshToken());
        assertEquals(7200L, result.getExpiresIn());

        // 验证方法调用
        verify(userService).updateLastLoginInfo(1L, "127.0.0.1");
        verify(valueOperations).delete("captcha:test-key");
    }

    @Test
    @DisplayName("测试用户不存在登录失败")
    void testLoginWithNonExistentUser() {
        when(userService.selectByUsername("nonexistent")).thenReturn(null);

        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("nonexistent");
        loginDTO.setPassword("password");

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(loginDTO, "127.0.0.1");
        });

        assertEquals(ErrorCode.USER_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试用户被禁用登录失败")
    void testLoginWithDisabledUser() {
        testUser.setStatus(0);
        when(userService.selectByUsername("testuser")).thenReturn(testUser);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(validLoginDTO, "127.0.0.1");
        });

        assertEquals(ErrorCode.ACCOUNT_LOCKED.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试密码错误登录失败")
    void testLoginWithWrongPassword() {
        when(userService.selectByUsername("testuser")).thenReturn(testUser);
        when(passwordEncoder.matches("wrongpassword", "$2a$10$encodedPassword")).thenReturn(false);

        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("testuser");
        loginDTO.setPassword("wrongpassword");

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(loginDTO, "127.0.0.1");
        });

        assertEquals(ErrorCode.PASSWORD_ERROR.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试验证码错误登录失败")
    void testLoginWithWrongCaptcha() {
        when(userService.selectByUsername("testuser")).thenReturn(testUser);
        when(passwordEncoder.matches("password123", "$2a$10$encodedPassword")).thenReturn(true);
        when(valueOperations.get("captcha:test-key")).thenReturn("654321"); // 不同的验证码

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(validLoginDTO, "127.0.0.1");
        });

        assertEquals("验证码错误", exception.getMessage());
    }

    @Test
    @DisplayName("测试验证码过期登录失败")
    void testLoginWithExpiredCaptcha() {
        when(userService.selectByUsername("testuser")).thenReturn(testUser);
        when(passwordEncoder.matches("password123", "$2a$10$encodedPassword")).thenReturn(true);
        when(valueOperations.get("captcha:test-key")).thenReturn(null); // 验证码不存在

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.login(validLoginDTO, "127.0.0.1");
        });

        assertEquals("验证码已过期", exception.getMessage());
    }

    @Test
    @DisplayName("测试成功登出")
    void testSuccessfulLogout() {
        String token = "valid-jwt-token";
        when(jwtUtils.parseToken(token)).thenReturn(mock(io.jsonwebtoken.Claims.class));
        when(jwtUtils.getTokenId(token)).thenReturn("token-id");

        assertDoesNotThrow(() -> {
            authService.logout(token);
        });

        verify(jwtUtils).blacklistToken(token);
    }

    @Test
    @DisplayName("测试刷新令牌成功")
    void testSuccessfulRefreshToken() {
        String refreshToken = "valid-refresh-token";
        String newAccessToken = "new-access-token";
        String newRefreshToken = "new-refresh-token";

        when(jwtUtils.validateToken(refreshToken)).thenReturn(true);
        when(jwtUtils.getTokenType(refreshToken)).thenReturn("refresh");
        when(jwtUtils.getUserId(refreshToken)).thenReturn(1L);
        when(jwtUtils.getUsername(refreshToken)).thenReturn("testuser");
        when(userService.getById(1L)).thenReturn(testUser);
        when(jwtUtils.generateAccessToken(1L, "testuser")).thenReturn(newAccessToken);
        when(jwtUtils.generateRefreshToken(1L, "testuser")).thenReturn(newRefreshToken);

        LoginVO result = authService.refreshToken(refreshToken);

        assertNotNull(result);
        assertEquals(newAccessToken, result.getAccessToken());
        assertEquals(newRefreshToken, result.getRefreshToken());
        verify(jwtUtils).blacklistToken(refreshToken);
    }

    @Test
    @DisplayName("测试刷新无效令牌失败")
    void testRefreshInvalidToken() {
        String invalidToken = "invalid-token";
        when(jwtUtils.validateToken(invalidToken)).thenReturn(false);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.refreshToken(invalidToken);
        });

        assertEquals(ErrorCode.TOKEN_INVALID.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试使用访问令牌刷新失败")
    void testRefreshWithAccessToken() {
        String accessToken = "access-token";
        when(jwtUtils.validateToken(accessToken)).thenReturn(true);
        when(jwtUtils.getTokenType(accessToken)).thenReturn("access");

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.refreshToken(accessToken);
        });

        assertEquals(ErrorCode.TOKEN_INVALID.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试获取当前用户信息")
    void testGetCurrentUserInfo() {
        Long userId = 1L;
        List<String> roles = Arrays.asList("admin", "user");
        List<String> permissions = Arrays.asList("user:query", "user:add");

        when(userService.getById(userId)).thenReturn(testUser);
        when(userService.getRoleCodesByUserId(userId)).thenReturn(roles);
        when(userService.getPermissionCodesByUserId(userId)).thenReturn(permissions);

        UserInfoVO result = authService.getCurrentUserInfo(userId);

        assertNotNull(result);
        assertEquals("1", result.getUserId());
        assertEquals("testuser", result.getUsername());
        assertEquals("测试用户", result.getNickname());
        assertEquals(roles, result.getRoles());
        assertEquals(permissions, result.getPermCodes());
    }

    @Test
    @DisplayName("测试获取不存在用户信息失败")
    void testGetCurrentUserInfoForNonExistentUser() {
        Long userId = 999L;
        when(userService.getById(userId)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            authService.getCurrentUserInfo(userId);
        });

        assertEquals(ErrorCode.USER_NOT_FOUND.getCode(), exception.getCode());
    }

    @Test
    @DisplayName("测试密码验证")
    void testPasswordValidation() {
        String rawPassword = "password123";
        String encodedPassword = "$2a$10$encodedPassword";

        when(passwordEncoder.matches(rawPassword, encodedPassword)).thenReturn(true);

        boolean result = authService.validatePassword(rawPassword, encodedPassword);

        assertTrue(result);
        verify(passwordEncoder).matches(rawPassword, encodedPassword);
    }

    @Test
    @DisplayName("测试生成验证码")
    void testGenerateCaptcha() {
        String captchaKey = "test-key";

        String result = authService.generateCaptcha(captchaKey);

        assertNotNull(result);
        assertEquals(6, result.length()); // 6位数字验证码
        assertTrue(result.matches("\\d{6}"));

        verify(valueOperations).set(
            eq("captcha:" + captchaKey),
            eq(result),
            any()
        );
    }

    @Test
    @DisplayName("测试登录时不验证验证码")
    void testLoginWithoutCaptcha() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("testuser");
        loginDTO.setPassword("password123");
        // 不设置验证码

        when(userService.selectByUsername("testuser")).thenReturn(testUser);
        when(passwordEncoder.matches("password123", "$2a$10$encodedPassword")).thenReturn(true);
        when(jwtUtils.generateAccessToken(1L, "testuser")).thenReturn("access-token");
        when(jwtUtils.generateRefreshToken(1L, "testuser")).thenReturn("refresh-token");

        assertDoesNotThrow(() -> {
            LoginVO result = authService.login(loginDTO, "127.0.0.1");
            assertNotNull(result);
        });
    }
}
