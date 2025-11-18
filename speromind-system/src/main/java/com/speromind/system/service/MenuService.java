package com.speromind.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.speromind.api.vo.MenuVO;
import com.speromind.system.entity.Menu;

import java.util.List;

/**
 * 菜单服务接口
 */
public interface MenuService extends IService<Menu> {

    /**
     * 查询菜单树
     */
    List<MenuVO> selectMenuTree();

    /**
     * 根据用户ID查询菜单树
     */
    List<MenuVO> selectMenuTreeByUserId(Long userId);

    /**
     * 根据角色ID查询菜单列表
     */
    List<MenuVO> selectMenusByRoleId(Long roleId);

    /**
     * 构建菜单树
     */
    List<MenuVO> buildMenuTree(List<MenuVO> menus);

    /**
     * 创建菜单
     */
    Long createMenu(Menu menu);

    /**
     * 更新菜单
     */
    Boolean updateMenu(Menu menu);

    /**
     * 删除菜单
     */
    Boolean deleteMenu(Long id);

    /**
     * 根据用户ID查询权限编码列表
     */
    List<String> getPermissionCodesByUserId(Long userId);

    /**
     * 查询所有按钮权限
     */
    List<MenuVO> selectButtonPermissions();
}
