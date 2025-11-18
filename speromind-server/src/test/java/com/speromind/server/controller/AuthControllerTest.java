package com.speromind.server.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.speromind.api.dto.LoginDTO;
import com.speromind.api.vo.LoginVO;
import com.speromind.auth.service.AuthService;
import com.speromind.common.model.Result;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 认证控制器测试
 */
@WebMvcTest(AuthController.class)
@DisplayName("认证控制器测试")
class AuthControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private AuthService authService;

    @Autowired
    private ObjectMapper objectMapper;

    private LoginDTO validLoginDTO;
    private LoginVO mockLoginVO;

    @BeforeEach
    void setUp() {
        validLoginDTO = new LoginDTO();
        validLoginDTO.setUsername("testuser");
        validLoginDTO.setPassword("password123");
        validLoginDTO.setCaptcha("123456");
        validLoginDTO.setCaptchaKey("test-key");

        mockLoginVO = new LoginVO();
        mockLoginVO.setAccessToken("access-token");
        mockLoginVO.setRefreshToken("refresh-token");
        mockLoginVO.setExpiresIn(7200L);
    }

    @Test
    @DisplayName("测试用户登录成功")
    void testLoginSuccess() throws Exception {
        when(authService.login(any(LoginDTO.class), anyString())).thenReturn(mockLoginVO);

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginDTO))
                .header("X-Real-IP", "127.0.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"))
                .andExpect(jsonPath("$.data.accessToken").value("access-token"))
                .andExpect(jsonPath("$.data.refreshToken").value("refresh-token"))
                .andExpect(jsonPath("$.data.expiresIn").value(7200));

        verify(authService).login(any(LoginDTO.class), eq("127.0.0.1"));
    }

    @Test
    @DisplayName("测试用户登录失败-参数错误")
    void testLoginFailureWithInvalidParams() throws Exception {
        LoginDTO invalidLoginDTO = new LoginDTO();
        // 缺少必要参数

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidLoginDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("测试用户登出成功")
    void testLogoutSuccess() throws Exception {
        String token = "Bearer access-token";
        String extractedToken = "access-token";

        doNothing().when(authService).logout(extractedToken);

        mockMvc.perform(post("/api/v1/auth/logout")
                .header("Authorization", token))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"));

        verify(authService).logout(extractedToken);
    }

    @Test
    @DisplayName("测试用户登出-缺少Authorization头")
    void testLogoutWithoutAuthorization() throws Exception {
        mockMvc.perform(post("/api/v1/auth/logout"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.message").value("操作成功"));
    }

    @Test
    @DisplayName("测试刷新令牌成功")
    void testRefreshTokenSuccess() throws Exception {
        String refreshToken = "refresh-token";
        LoginVO newLoginVO = new LoginVO();
        newLoginVO.setAccessToken("new-access-token");
        newLoginVO.setRefreshToken("new-refresh-token");
        newLoginVO.setExpiresIn(7200L);

        when(authService.refreshToken(refreshToken)).thenReturn(newLoginVO);

        mockMvc.perform(post("/api/v1/auth/refresh")
                .param("refreshToken", refreshToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.accessToken").value("new-access-token"))
                .andExpect(jsonPath("$.data.refreshToken").value("new-refresh-token"));

        verify(authService).refreshToken(refreshToken);
    }

    @Test
    @DisplayName("测试刷新令牌-缺少参数")
    void testRefreshTokenWithoutParameter() throws Exception {
        mockMvc.perform(post("/api/v1/auth/refresh"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("测试生成验证码成功")
    void testGenerateCaptchaSuccess() throws Exception {
        String captchaKey = "test-key";
        String captcha = "123456";

        when(authService.generateCaptcha(captchaKey)).thenReturn(captcha);

        mockMvc.perform(get("/api/v1/auth/captcha")
                .param("captchaKey", captchaKey))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(captcha));

        verify(authService).generateCaptcha(captchaKey);
    }

    @Test
    @DisplayName("测试生成验证码-缺少参数")
    void testGenerateCaptchaWithoutParameter() throws Exception {
        mockMvc.perform(get("/api/v1/auth/captcha"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("测试获取当前用户信息成功")
    void testGetCurrentUserInfoSuccess() throws Exception {
        Long userId = 1L;
        var mockUserInfoVO = new com.speromind.api.vo.UserInfoVO();
        mockUserInfoVO.setUserId("1");
        mockUserInfoVO.setUsername("testuser");
        mockUserInfoVO.setNickname("测试用户");

        when(authService.getCurrentUserInfo(userId)).thenReturn(mockUserInfoVO);

        mockMvc.perform(get("/api/v1/auth/user-info")
                .header("Authorization", "Bearer access-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.userId").value("1"))
                .andExpect(jsonPath("$.data.username").value("testuser"))
                .andExpect(jsonPath("$.data.nickname").value("测试用户"));
    }

    @Test
    @DisplayName("测试登录业务异常处理")
    void testLoginWithBusinessException() throws Exception {
        when(authService.login(any(LoginDTO.class), anyString()))
                .thenThrow(new RuntimeException("用户名或密码错误"));

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginDTO)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试登出业务异常处理")
    void testLogoutWithBusinessException() throws Exception {
        doThrow(new RuntimeException("令牌无效"))
                .when(authService).logout(anyString());

        mockMvc.perform(post("/api/v1/auth/logout")
                .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试刷新令牌业务异常处理")
    void testRefreshTokenWithBusinessException() throws Exception {
        when(authService.refreshToken(anyString()))
                .thenThrow(new RuntimeException("令牌已过期"));

        mockMvc.perform(post("/api/v1/auth/refresh")
                .param("refreshToken", "expired-token"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试生成验证码业务异常处理")
    void testGenerateCaptchaWithBusinessException() throws Exception {
        when(authService.generateCaptcha(anyString()))
                .thenThrow(new RuntimeException("生成验证码失败"));

        mockMvc.perform(get("/api/v1/auth/captcha")
                .param("captchaKey", "test-key"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试获取用户信息业务异常处理")
    void testGetUserInfoWithBusinessException() throws Exception {
        when(authService.getCurrentUserInfo(anyLong()))
                .thenThrow(new RuntimeException("用户不存在"));

        mockMvc.perform(get("/api/v1/auth/user-info")
                .header("Authorization", "Bearer access-token"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试请求头获取真实IP")
    void testGetRealIPFromHeaders() throws Exception {
        // 测试X-Real-IP头
        when(authService.login(any(LoginDTO.class), eq("192.168.1.100")))
                .thenReturn(mockLoginVO);

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(validLoginDTO))
                .header("X-Real-IP", "192.168.1.100"))
                .andExpect(status().isOk());

        verify(authService).login(any(LoginDTO.class), eq("192.168.1.100"));
    }

    @Test
    @DisplayName("测试JSON格式错误处理")
    void testInvalidJsonFormat() throws Exception {
        String invalidJson = "{ invalid json }";

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }
}
