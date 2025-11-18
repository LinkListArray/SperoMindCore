package com.speromind.auth.service;

import com.speromind.api.dto.LoginDTO;
import com.speromind.api.vo.LoginVO;
import com.speromind.api.vo.UserInfoVO;

/**
 * 认证服务接口
 */
public interface AuthService {

    /**
     * 用户登录
     */
    LoginVO login(LoginDTO loginDTO, String clientIp);

    /**
     * 用户登出
     */
    void logout(String token);

    /**
     * 刷新令牌
     */
    LoginVO refreshToken(String refreshToken);

    /**
     * 获取当前用户信息
     */
    UserInfoVO getCurrentUserInfo(Long userId);

    /**
     * 验证密码
     */
    boolean validatePassword(String rawPassword, String encodedPassword);

    /**
     * 生成验证码
     */
    String generateCaptcha(String captchaKey);
}
