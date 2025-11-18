package com.speromind.system.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.speromind.api.vo.RoleVO;
import com.speromind.system.entity.Role;

import java.util.List;

/**
 * 角色服务接口
 */
public interface RoleService extends IService<Role> {

    /**
     * 查询所有角色列表
     */
    List<RoleVO> selectAllRoles();

    /**
     * 查询所有启用角色
     */
    List<RoleVO> selectEnabledRoles();

    /**
     * 根据用户ID查询角色列表
     */
    List<RoleVO> selectRolesByUserId(Long userId);

    /**
     * 根据角色编码查询角色
     */
    Role selectByRoleCode(String roleCode);

    /**
     * 创建角色
     */
    Long createRole(Role role);

    /**
     * 更新角色
     */
    Boolean updateRole(Role role);

    /**
     * 删除角色
     */
    Boolean deleteRole(Long id);

    /**
     * 分配角色菜单权限
     */
    Boolean assignRoleMenus(Long roleId, List<Long> menuIds);

    /**
     * 根据角色ID查询菜单ID列表
     */
    List<Long> getMenuIdsByRoleId(Long roleId);
}
