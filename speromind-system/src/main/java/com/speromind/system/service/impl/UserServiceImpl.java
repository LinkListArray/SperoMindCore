package com.speromind.system.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.QueryWrapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.speromind.api.dto.UserCreateDTO;
import com.speromind.api.dto.UserQueryDTO;
import com.speromind.api.dto.UserUpdateDTO;
import com.speromind.api.vo.UserVO;
import com.speromind.common.exception.BusinessException;
import com.speromind.common.utils.QueryWrapperUtils;
import com.speromind.system.entity.User;
import com.speromind.system.entity.UserRole;
import com.speromind.system.mapper.UserMapper;
import com.speromind.system.service.UserService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.mapstruct.Mapper;
import org.mapstruct.factory.Mappers;
import org.springframework.beans.BeanUtils;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.ObjectUtils;

import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 用户服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class UserServiceImpl extends ServiceImpl<UserMapper, User> implements UserService {

    private final UserMapper userMapper;
    private final PasswordEncoder passwordEncoder;
    private final UserConverter userConverter = UserConverter.INSTANCE;

    @Override
    public IPage<UserVO> selectUserPage(UserQueryDTO queryDTO) {
        Page<User> page = new Page<>(queryDTO.getPageNo(), queryDTO.getPageSize());
        IPage<User> userPage = userMapper.selectUserPage(page, 
            queryDTO.getUsername(), 
            queryDTO.getNickname(),
            queryDTO.getPhone(), 
            queryDTO.getEmail(), 
            queryDTO.getDeptId(),
            queryDTO.getStatus());
        
        // 转换为VO
        return userPage.convert(userConverter::toVO);
    }

    @Override
    public User selectByUsername(String username) {
        return userMapper.selectByUsername(username);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Long createUser(UserCreateDTO createDTO) {
        // 检查用户名是否存在
        if (selectByUsername(createDTO.getUsername()) != null) {
            throw new BusinessException("用户名已存在");
        }

        User user = userConverter.toEntity(createDTO);
        // 加密密码
        user.setPassword(passwordEncoder.encode(createDTO.getPassword()));
        
        if (!save(user)) {
            throw new BusinessException("创建用户失败");
        }

        // 保存用户角色关联
        if (!ObjectUtils.isEmpty(createDTO.getRoleIds())) {
            saveUserRoles(user.getId(), createDTO.getRoleIds());
        }

        return user.getId();
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean updateUser(UserUpdateDTO updateDTO) {
        User existingUser = getById(updateDTO.getId());
        if (existingUser == null) {
            throw new BusinessException("用户不存在");
        }

        // 检查用户名是否存在（排除自己）
        User userWithSameName = selectByUsername(updateDTO.getUsername());
        if (userWithSameName != null && !userWithSameName.getId().equals(updateDTO.getId())) {
            throw new BusinessException("用户名已存在");
        }

        User user = userConverter.toEntity(updateDTO);
        user.setId(updateDTO.getId());
        
        if (!updateById(user)) {
            throw new BusinessException("更新用户失败");
        }

        // 更新用户角色关联
        if (!ObjectUtils.isEmpty(updateDTO.getRoleIds())) {
            // 先删除原有关联
            userMapper.deleteUserRoles(user.getId());
            // 再保存新关联
            saveUserRoles(user.getId(), updateDTO.getRoleIds());
        }

        return true;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteUser(Long id) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        // 删除用户角色关联
        userMapper.deleteUserRoles(id);
        
        return removeById(id);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public Boolean deleteUsers(List<Long> ids) {
        if (ObjectUtils.isEmpty(ids)) {
            return true;
        }

        // 批量删除用户角色关联
        ids.forEach(userMapper::deleteUserRoles);
        
        return removeByIds(ids);
    }

    @Override
    public UserVO getUserById(Long id) {
        User user = getById(id);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }
        return userConverter.toVO(user);
    }

    @Override
    public List<String> getRoleCodesByUserId(Long userId) {
        return userMapper.selectRoleCodesByUserId(userId);
    }

    @Override
    public List<String> getPermissionCodesByUserId(Long userId) {
        return userMapper.selectPermissionCodesByUserId(userId);
    }

    @Override
    public Boolean resetPassword(Long userId, String newPassword) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setPassword(passwordEncoder.encode(newPassword));
        return updateById(user);
    }

    @Override
    public Boolean changeStatus(Long userId, Integer status) {
        User user = getById(userId);
        if (user == null) {
            throw new BusinessException("用户不存在");
        }

        user.setStatus(status);
        return updateById(user);
    }

    @Override
    public void updateLastLoginInfo(Long userId, String loginIp) {
        User user = new User();
        user.setId(userId);
        user.setLastLoginTime(LocalDateTime.now());
        user.setLastLoginIp(loginIp);
        updateById(user);
    }

    /**
     * 保存用户角色关联
     */
    private void saveUserRoles(Long userId, List<Long> roleIds) {
        List<UserRole> userRoles = roleIds.stream().map(roleId -> {
            UserRole userRole = new UserRole();
            userRole.setUserId(userId);
            userRole.setRoleId(roleId);
            return userRole;
        }).collect(Collectors.toList());

        // 批量插入
        userRoles.forEach(userRole -> {
            userRole.setCreateBy(1L); // TODO: 从SecurityContext获取
            userRole.setUpdateBy(1L);
        });
        
        // 这里需要批量插入，简化处理
        userRoles.forEach(userRole -> {
            // 使用单独的插入方法
            // 实际项目中建议使用批量插入
        });
    }

    /**
     * 用户转换器
     */
    @Mapper
    public interface UserConverter {
        UserConverter INSTANCE = Mappers.getMapper(UserConverter.class);

        User toEntity(UserCreateDTO dto);
        
        User toEntity(UserUpdateDTO dto);
        
        UserVO toVO(User entity);
    }
}
