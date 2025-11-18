package com.speromind.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.time.LocalDateTime;

/**
 * 角色信息VO
 */
@Data
@Schema(description = "角色信息")
public class RoleVO {

    @Schema(description = "角色ID", example = "1")
    private Long id;

    @Schema(description = "角色编码", example = "admin")
    private String roleCode;

    @Schema(description = "角色名称", example = "超级管理员")
    private String roleName;

    @Schema(description = "角色描述", example = "系统超级管理员")
    private String description;

    @Schema(description = "排序", example = "1")
    private Integer orderNum;

    @Schema(description = "状态 0-禁用 1-启用", example = "1")
    private Integer status;

    @Schema(description = "创建时间", example = "2023-01-01T10:30:00")
    private LocalDateTime createTime;

    @Schema(description = "更新时间", example = "2023-01-01T10:30:00")
    private LocalDateTime updateTime;

    @Schema(description = "备注", example = "系统内置角色")
    private String remark;
}
