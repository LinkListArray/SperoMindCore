package com.speromind.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 用户信息VO
 * 用于用户列表展示
 */
@Data
@Schema(description = "用户信息")
public class UserVO {

    @Schema(description = "用户ID", example = "1")
    private Long id;

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "昵称", example = "超级管理员")
    private String nickname;

    @Schema(description = "头像", example = "https://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "邮箱", example = "admin@example.com")
    private String email;

    @Schema(description = "手机号", example = "13800138000")
    private String phone;

    @Schema(description = "性别 0-未知 1-男 2-女", example = "1")
    private Integer sex;

    @Schema(description = "部门名称", example = "总部")
    private String deptName;

    @Schema(description = "岗位名称", example = "总经理")
    private String positionName;

    @Schema(description = "角色名称列表", example = "[\"超级管理员\", \"普通管理员\"]")
    private String roleNames;

    @Schema(description = "状态 0-禁用 1-启用", example = "1")
    private Integer status;

    @Schema(description = "最后登录时间", example = "2023-12-01T10:30:00")
    private LocalDateTime lastLoginTime;

    @Schema(description = "创建时间", example = "2023-01-01T10:30:00")
    private LocalDateTime createTime;

    @Schema(description = "备注", example = "系统管理员")
    private String remark;
}
