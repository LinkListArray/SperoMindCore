package com.speromind.system.service;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.service.IService;
import com.speromind.api.dto.UserCreateDTO;
import com.speromind.api.dto.UserQueryDTO;
import com.speromind.api.dto.UserUpdateDTO;
import com.speromind.api.vo.UserVO;
import com.speromind.system.entity.User;

import java.util.List;

/**
 * 用户服务接口
 */
public interface UserService extends IService<User> {

    /**
     * 分页查询用户列表
     */
    IPage<UserVO> selectUserPage(UserQueryDTO queryDTO);

    /**
     * 根据用户名查询用户
     */
    User selectByUsername(String username);

    /**
     * 创建用户
     */
    Long createUser(UserCreateDTO createDTO);

    /**
     * 更新用户
     */
    Boolean updateUser(UserUpdateDTO updateDTO);

    /**
     * 删除用户
     */
    Boolean deleteUser(Long id);

    /**
     * 批量删除用户
     */
    Boolean deleteUsers(List<Long> ids);

    /**
     * 根据用户ID获取用户信息
     */
    UserVO getUserById(Long id);

    /**
     * 根据用户ID获取用户角色编码列表
     */
    List<String> getRoleCodesByUserId(Long userId);

    /**
     * 根据用户ID获取用户权限编码列表
     */
    List<String> getPermissionCodesByUserId(Long userId);

    /**
     * 重置用户密码
     */
    Boolean resetPassword(Long userId, String newPassword);

    /**
     * 修改用户状态
     */
    Boolean changeStatus(Long userId, Integer status);

    /**
     * 更新最后登录信息
     */
    void updateLastLoginInfo(Long userId, String loginIp);
}
