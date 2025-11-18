package com.speromind.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 用户信息响应VO
 * 与Vben Admin前端getUserInfo接口对接
 */
@Data
@Schema(description = "用户信息响应")
public class UserInfoVO {

    @Schema(description = "用户ID", example = "1")
    private String userId;

    @Schema(description = "用户名", example = "admin")
    private String username;

    @Schema(description = "昵称", example = "超级管理员")
    private String nickname;

    @Schema(description = "头像", example = "https://example.com/avatar.jpg")
    private String avatar;

    @Schema(description = "角色列表", example = "[\"admin\"]")
    private List<String> roles;

    @Schema(description = "权限编码列表", example = "[\"system:user:query\", \"system:user:add\"]")
    private List<String> permCodes;

    @Schema(description = "部门信息")
    private DeptVO dept;

    @Schema(description = "岗位信息")
    private PositionVO position;

    @Data
    @Schema(description = "部门信息")
    public static class DeptVO {
        @Schema(description = "部门ID", example = "100")
        private String id;

        @Schema(description = "部门名称", example = "总部")
        private String name;
    }

    @Data
    @Schema(description = "岗位信息")
    public static class PositionVO {
        @Schema(description = "岗位ID", example = "1")
        private String id;

        @Schema(description = "岗位名称", example = "总经理")
        private String name;
    }
}
