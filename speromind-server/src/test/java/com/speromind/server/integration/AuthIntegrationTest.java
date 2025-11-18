package com.speromind.server.integration;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.speromind.api.dto.LoginDTO;
import com.speromind.api.vo.LoginVO;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureWebMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.context.WebApplicationContext;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 认证集成测试
 */
@SpringBootTest
@AutoConfigureWebMvc
@ActiveProfiles("test")
@Transactional
@DisplayName("认证集成测试")
class AuthIntegrationTest {

    @Autowired
    private WebApplicationContext webApplicationContext;

    @Autowired
    private ObjectMapper objectMapper;

    private MockMvc mockMvc;

    @Test
    @DisplayName("测试完整认证流程")
    void testCompleteAuthenticationFlow() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        // 1. 获取验证码
        String captchaResponse = mockMvc.perform(get("/api/v1/auth/captcha")
                .param("captchaKey", "test-key"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andReturn().getResponse().getContentAsString();

        String captcha = objectMapper.readTree(captchaResponse).get("data").asText();

        // 2. 用户登录
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("admin123");
        loginDTO.setCaptcha(captcha);
        loginDTO.setCaptchaKey("test-key");

        String loginResponse = mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDTO))
                .header("X-Real-IP", "127.0.0.1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists())
                .andReturn().getResponse().getContentAsString();

        LoginVO loginResult = objectMapper.readValue(loginResponse, LoginVO.class);
        String accessToken = loginResult.getAccessToken();
        String refreshToken = loginResult.getRefreshToken();

        // 3. 获取用户信息
        mockMvc.perform(get("/api/v1/auth/user-info")
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("admin"))
                .andExpect(jsonPath("$.data.roles").isArray())
                .andExpect(jsonPath("$.data.permCodes").isArray());

        // 4. 刷新令牌
        mockMvc.perform(post("/api/v1/auth/refresh")
                .param("refreshToken", refreshToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.accessToken").exists())
                .andExpect(jsonPath("$.data.refreshToken").exists());

        // 5. 用户登出
        mockMvc.perform(post("/api/v1/auth/logout")
                .header("Authorization", "Bearer " + accessToken))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));
    }

    @Test
    @DisplayName("测试登录失败流程")
    void testLoginFailureFlow() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        // 1. 错误密码登录
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("wrongpassword");

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isInternalServerError());

        // 2. 不存在的用户登录
        loginDTO.setUsername("nonexistent");
        loginDTO.setPassword("password");

        mockMvc.perform(post("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(loginDTO)))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试令牌验证")
    void testTokenValidation() throws Exception {
        mockMvc = MockMvcBuilders.webAppContextSetup(webApplicationContext).build();

        // 1. 无效令牌访问
        mockMvc.perform(get("/api/v1/auth/user-info")
                .header("Authorization", "Bearer invalid-token"))
                .andExpect(status().isInternalServerError());

        // 2. 缺少令牌访问
        mockMvc.perform(get("/api/v1/auth/user-info"))
                .andExpect(status().isBadRequest());

        // 3. 错误的令牌格式
        mockMvc.perform(get("/api/v1/auth/user-info")
                .header("Authorization", "InvalidFormat token"))
                .andExpect(status().isBadRequest());
    }
}
