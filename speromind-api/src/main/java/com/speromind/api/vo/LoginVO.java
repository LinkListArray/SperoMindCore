package com.speromind.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

/**
 * 登录响应VO
 * 与Vben Admin前端登录接口对接
 */
@Data
@Schema(description = "登录响应")
public class LoginVO {

    @Schema(description = "令牌类型", example = "Bearer")
    private String tokenType = "Bearer";

    @Schema(description = "访问令牌", example = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String accessToken;

    @Schema(description = "令牌过期时间(秒)", example = "7200")
    private Long expiresIn = 7200L;

    @Schema(description = "刷新令牌", example = "eyJhbGciOiJSUzI1NiIsInR5cCI6IkpXVCJ9...")
    private String refreshToken;
}
