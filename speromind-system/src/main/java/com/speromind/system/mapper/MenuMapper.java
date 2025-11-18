package com.speromind.system.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.speromind.system.entity.Menu;
import org.apache.ibatis.annotations.Mapper;
import org.apache.ibatis.annotations.Param;

import java.util.List;

/**
 * 菜单Mapper接口
 */
@Mapper
public interface MenuMapper extends BaseMapper<Menu> {

    /**
     * 查询菜单树
     */
    List<Menu> selectMenuTree(@Param("status") Integer status);

    /**
     * 根据用户ID查询菜单树
     */
    List<Menu> selectMenuTreeByUserId(@Param("userId") Long userId);

    /**
     * 根据角色ID查询菜单列表
     */
    List<Menu> selectMenusByRoleId(@Param("roleId") Long roleId);

    /**
     * 根据父菜单ID查询子菜单
     */
    List<Menu> selectMenusByParentId(@Param("parentId") Long parentId);

    /**
     * 查询所有按钮权限
     */
    List<Menu> selectButtonPermissions();

    /**
     * 根据用户ID查询权限编码列表
     */
    List<String> selectPermissionCodesByUserId(@Param("userId") Long userId);
}
