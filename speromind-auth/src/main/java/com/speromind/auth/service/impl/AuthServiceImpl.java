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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.redis.core.RedisTemplate;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.time.Duration;
import java.util.UUID;
import java.util.concurrent.TimeUnit;

/**
 * 认证服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class AuthServiceImpl implements AuthService {

    private final UserService userService;
    private final PasswordEncoder passwordEncoder;
    private final JwtUtils jwtUtils;
    private final RedisTemplate<String, String> redisTemplate;

    @Override
    public LoginVO login(LoginDTO loginDTO, String clientIp) {
        // 查询用户
        User user = userService.selectByUsername(loginDTO.getUsername());
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 检查用户状态
        if (user.getStatus() == 0) {
            throw new BusinessException(ErrorCode.ACCOUNT_LOCKED, "账户已被禁用");
        }

        // 验证密码
        if (!passwordEncoder.matches(loginDTO.getPassword(), user.getPassword())) {
            throw new BusinessException(ErrorCode.PASSWORD_ERROR);
        }

        // 验证验证码（如果启用）
        validateCaptcha(loginDTO.getCaptcha(), loginDTO.getCaptchaKey());

        // 生成令牌
        String accessToken = jwtUtils.generateAccessToken(user.getId(), user.getUsername());
        String refreshToken = jwtUtils.generateRefreshToken(user.getId(), user.getUsername());

        // 更新最后登录信息
        userService.updateLastLoginInfo(user.getId(), clientIp);

        // 构建登录响应
        LoginVO loginVO = new LoginVO();
        loginVO.setAccessToken(accessToken);
        loginVO.setRefreshToken(refreshToken);
        loginVO.setExpiresIn(7200L); // 2小时

        log.info("用户登录成功: {} from {}", user.getUsername(), clientIp);
        return loginVO;
    }

    @Override
    public void logout(String token) {
        try {
            // 将令牌加入黑名单
            jwtUtils.blacklistToken(token);
            log.info("用户登出成功");
        } catch (Exception e) {
            log.error("用户登出失败", e);
            throw new BusinessException("登出失败");
        }
    }

    @Override
    public LoginVO refreshToken(String refreshToken) {
        try {
            // 验证刷新令牌
            if (!jwtUtils.validateToken(refreshToken)) {
                throw new BusinessException(ErrorCode.TOKEN_INVALID, "刷新令牌无效");
            }

            // 检查令牌类型
            String tokenType = jwtUtils.getTokenType(refreshToken);
            if (!"refresh".equals(tokenType)) {
                throw new BusinessException(ErrorCode.TOKEN_INVALID, "令牌类型错误");
            }

            // 获取用户信息
            Long userId = jwtUtils.getUserId(refreshToken);
            String username = jwtUtils.getUsername(refreshToken);

            User user = userService.getById(userId);
            if (user == null || user.getStatus() == 0) {
                throw new BusinessException(ErrorCode.USER_NOT_FOUND, "用户不存在或已禁用");
            }

            // 生成新的访问令牌
            String newAccessToken = jwtUtils.generateAccessToken(userId, username);
            String newRefreshToken = jwtUtils.generateRefreshToken(userId, username);

            // 将旧刷新令牌加入黑名单
            jwtUtils.blacklistToken(refreshToken);

            // 构建响应
            LoginVO loginVO = new LoginVO();
            loginVO.setAccessToken(newAccessToken);
            loginVO.setRefreshToken(newRefreshToken);
            loginVO.setExpiresIn(7200L);

            log.info("令牌刷新成功: {}", username);
            return loginVO;

        } catch (Exception e) {
            log.error("刷新令牌失败", e);
            throw new BusinessException(ErrorCode.TOKEN_INVALID, "刷新令牌失败");
        }
    }

    @Override
    public UserInfoVO getCurrentUserInfo(Long userId) {
        User user = userService.getById(userId);
        if (user == null) {
            throw new BusinessException(ErrorCode.USER_NOT_FOUND);
        }

        // 获取用户角色和权限
        var roleCodes = userService.getRoleCodesByUserId(userId);
        var permissionCodes = userService.getPermissionCodesByUserId(userId);

        // 构建用户信息
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setUserId(String.valueOf(user.getId()));
        userInfoVO.setUsername(user.getUsername());
        userInfoVO.setNickname(user.getNickname());
        userInfoVO.setAvatar(user.getAvatar());
        userInfoVO.setRoles(roleCodes);
        userInfoVO.setPermCodes(permissionCodes);

        // 部门信息（简化处理）
        if (user.getDeptId() != null) {
            UserInfoVO.DeptVO deptVO = new UserInfoVO.DeptVO();
            deptVO.setId(String.valueOf(user.getDeptId()));
            deptVO.setName("总部"); // TODO: 查询部门名称
            userInfoVO.setDept(deptVO);
        }

        return userInfoVO;
    }

    @Override
    public boolean validatePassword(String rawPassword, String encodedPassword) {
        return passwordEncoder.matches(rawPassword, encodedPassword);
    }

    @Override
    public String generateCaptcha(String captchaKey) {
        // 生成6位数字验证码
        String captcha = String.valueOf((int) ((Math.random() * 9 + 1) * 100000));
        
        // 存储到Redis，5分钟过期
        String key = "captcha:" + captchaKey;
        redisTemplate.opsForValue().set(key, captcha, Duration.ofMinutes(5));
        
        return captcha;
    }

    /**
     * 验证验证码
     */
    private void validateCaptcha(String captcha, String captchaKey) {
        if (captchaKey != null && captcha != null) {
            String key = "captcha:" + captchaKey;
            String storedCaptcha = redisTemplate.opsForValue().get(key);
            
            if (storedCaptcha == null) {
                throw new BusinessException("验证码已过期");
            }
            
            if (!captcha.equalsIgnoreCase(storedCaptcha)) {
                throw new BusinessException("验证码错误");
            }
            
            // 验证成功后删除验证码
            redisTemplate.delete(key);
        }
    }
}
