package com.speromind.api.vo;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;

import java.util.List;

/**
 * 菜单信息VO
 * 与Vben Admin前端菜单结构对接
 */
@Data
@Schema(description = "菜单信息")
public class MenuVO {

    @Schema(description = "菜单ID", example = "1")
    private String id;

    @Schema(description = "父菜单ID", example = "0")
    private String parentId;

    @Schema(description = "菜单名称", example = "System")
    private String name;

    @Schema(description = "菜单路径", example = "/system")
    private String path;

    @Schema(description = "组件路径", example = "LAYOUT")
    private String component;

    @Schema(description = "重定向路径", example = "/system/user")
    private String redirect;

    @Schema(description = "菜单元信息")
    private MetaVO meta;

    @Schema(description = "子菜单列表")
    private List<MenuVO> children;

    @Data
    @Schema(description = "菜单元信息")
    public static class MetaVO {
        @Schema(description = "菜单标题", example = "系统管理")
        private String title;

        @Schema(description = "菜单图标", example = "ion:settings-outline")
        private String icon;

        @Schema(description = "排序号", example = "10")
        private Integer orderNo;

        @Schema(description = "是否隐藏菜单", example = "false")
        private Boolean hideMenu = false;

        @Schema(description = "是否缓存页面", example = "true")
        private Boolean ignoreKeepAlive = false;

        @Schema(description = "是否固定标签", example = "false")
        private Boolean affix = false;

        @Schema(description = "所需角色", example = "[\"admin\"]")
        private List<String> roles;

        @Schema(description = "权限编码", example = "system:user:query")
        private String permissionCode;
    }
}
