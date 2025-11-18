package com.speromind.system.service.impl;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.speromind.api.dto.UserCreateDTO;
import com.speromind.api.dto.UserQueryDTO;
import com.speromind.api.dto.UserUpdateDTO;
import com.speromind.api.vo.UserVO;
import com.speromind.common.exception.BusinessException;
import com.speromind.system.entity.User;
import com.speromind.system.mapper.UserMapper;
import com.speromind.system.service.UserService;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;

/**
 * 用户服务实现类测试
 */
@ExtendWith(MockitoExtension.class)
@DisplayName("用户服务实现类测试")
class UserServiceImplTest {

    @Mock
    private UserMapper userMapper;

    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private UserServiceImpl userService;

    private User testUser;
    private UserCreateDTO userCreateDTO;
    private UserUpdateDTO userUpdateDTO;
    private UserQueryDTO userQueryDTO;

    @BeforeEach
    void setUp() {
        testUser = new User();
        testUser.setId(1L);
        testUser.setUsername("testuser");
        testUser.setPassword("encodedPassword");
        testUser.setNickname("测试用户");
        testUser.setEmail("test@example.com");
        testUser.setPhone("13800138000");
        testUser.setStatus(1);

        userCreateDTO = new UserCreateDTO();
        userCreateDTO.setUsername("newuser");
        userCreateDTO.setPassword("password123");
        userCreateDTO.setNickname("新用户");
        userCreateDTO.setEmail("new@example.com");
        userCreateDTO.setPhone("13800138001");
        userCreateDTO.setRoleIds(Arrays.asList(1L, 2L));

        userUpdateDTO = new UserUpdateDTO();
        userUpdateDTO.setId(1L);
        userUpdateDTO.setUsername("updateduser");
        userUpdateDTO.setNickname("更新的用户");
        userUpdateDTO.setEmail("updated@example.com");
        userUpdateDTO.setRoleIds(Arrays.asList(2L, 3L));

        userQueryDTO = new UserQueryDTO();
        userQueryDTO.setPageNo(1);
        userQueryDTO.setPageSize(10);
        userQueryDTO.setUsername("test");
        userQueryDTO.setStatus(1);
    }

    @Test
    @DisplayName("测试分页查询用户成功")
    void testSelectUserPageSuccess() {
        // 准备测试数据
        Page<User> userPage = new Page<>(1, 10, 25);
        userPage.setRecords(Arrays.asList(testUser));

        when(userMapper.selectUserPage(any(Page.class), eq("test"), isNull(), isNull(), isNull(), isNull(), eq(1)))
                .thenReturn(userPage);

        // 执行测试
        IPage<UserVO> result = userService.selectUserPage(userQueryDTO);

        // 验证结果
        assertNotNull(result);
        assertEquals(25L, result.getTotal());
        assertEquals(1, result.getRecords().size());
        assertEquals("testuser", result.getRecords().get(0).getUsername());
    }

    @Test
    @DisplayName("测试根据用户名查询用户")
    void testSelectByUsername() {
        when(userMapper.selectByUsername("testuser")).thenReturn(testUser);

        User result = userService.selectByUsername("testuser");

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        verify(userMapper).selectByUsername("testuser");
    }

    @Test
    @DisplayName("测试创建用户成功")
    void testCreateUserSuccess() {
        when(userService.selectByUsername("newuser")).thenReturn(null);
        when(passwordEncoder.encode("password123")).thenReturn("encodedPassword123");
        when(userService.save(any(User.class))).thenReturn(true);

        Long userId = userService.createUser(userCreateDTO);

        assertNotNull(userId);
        verify(passwordEncoder).encode("password123");
        verify(userService).save(any(User.class));
    }

    @Test
    @DisplayName("测试创建用户-用户名已存在")
    void testCreateUserWithExistingUsername() {
        when(userService.selectByUsername("newuser")).thenReturn(testUser);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.createUser(userCreateDTO);
        });

        assertEquals("用户名已存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试更新用户成功")
    void testUpdateUserSuccess() {
        when(userService.getById(1L)).thenReturn(testUser);
        when(userService.selectByUsername("updateduser")).thenReturn(null);
        when(userService.updateById(any(User.class))).thenReturn(true);

        Boolean result = userService.updateUser(userUpdateDTO);

        assertTrue(result);
        verify(userService).updateById(any(User.class));
    }

    @Test
    @DisplayName("测试更新用户-用户不存在")
    void testUpdateUserNotExists() {
        when(userService.getById(999L)).thenReturn(null);

        UserUpdateDTO updateDTO = new UserUpdateDTO();
        updateDTO.setId(999L);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.updateUser(updateDTO);
        });

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试更新用户-用户名已存在")
    void testUpdateUserWithExistingUsername() {
        User otherUser = new User();
        otherUser.setId(2L);
        otherUser.setUsername("updateduser");

        when(userService.getById(1L)).thenReturn(testUser);
        when(userService.selectByUsername("updateduser")).thenReturn(otherUser);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.updateUser(userUpdateDTO);
        });

        assertEquals("用户名已存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试删除用户成功")
    void testDeleteUserSuccess() {
        when(userService.getById(1L)).thenReturn(testUser);
        when(userService.removeById(1L)).thenReturn(true);

        Boolean result = userService.deleteUser(1L);

        assertTrue(result);
        verify(userMapper).deleteUserRoles(1L);
        verify(userService).removeById(1L);
    }

    @Test
    @DisplayName("测试删除用户-用户不存在")
    void testDeleteUserNotExists() {
        when(userService.getById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.deleteUser(999L);
        });

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试批量删除用户成功")
    void testDeleteUsersSuccess() {
        List<Long> userIds = Arrays.asList(1L, 2L, 3L);
        when(userService.removeByIds(userIds)).thenReturn(true);

        Boolean result = userService.deleteUsers(userIds);

        assertTrue(result);
        verify(userMapper, times(3)).deleteUserRoles(anyLong());
        verify(userService).removeByIds(userIds);
    }

    @Test
    @DisplayName("测试获取用户信息成功")
    void testGetUserByIdSuccess() {
        when(userService.getById(1L)).thenReturn(testUser);

        UserVO result = userService.getUserById(1L);

        assertNotNull(result);
        assertEquals("testuser", result.getUsername());
        assertEquals("测试用户", result.getNickname());
    }

    @Test
    @DisplayName("测试获取用户信息-用户不存在")
    void testGetUserByIdNotExists() {
        when(userService.getById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.getUserById(999L);
        });

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试获取用户角色编码")
    void testGetRoleCodesByUserId() {
        List<String> expectedRoles = Arrays.asList("admin", "user");
        when(userMapper.selectRoleCodesByUserId(1L)).thenReturn(expectedRoles);

        List<String> result = userService.getRoleCodesByUserId(1L);

        assertNotNull(result);
        assertEquals(expectedRoles, result);
        verify(userMapper).selectRoleCodesByUserId(1L);
    }

    @Test
    @DisplayName("测试获取用户权限编码")
    void testGetPermissionCodesByUserId() {
        List<String> expectedPermissions = Arrays.asList("user:query", "user:add");
        when(userMapper.selectPermissionCodesByUserId(1L)).thenReturn(expectedPermissions);

        List<String> result = userService.getPermissionCodesByUserId(1L);

        assertNotNull(result);
        assertEquals(expectedPermissions, result);
        verify(userMapper).selectPermissionCodesByUserId(1L);
    }

    @Test
    @DisplayName("测试重置密码成功")
    void testResetPasswordSuccess() {
        when(userService.getById(1L)).thenReturn(testUser);
        when(passwordEncoder.encode("newpassword")).thenReturn("encodedNewPassword");
        when(userService.updateById(any(User.class))).thenReturn(true);

        Boolean result = userService.resetPassword(1L, "newpassword");

        assertTrue(result);
        verify(passwordEncoder).encode("newpassword");
        verify(userService).updateById(any(User.class));
    }

    @Test
    @DisplayName("测试重置密码-用户不存在")
    void testResetPasswordUserNotExists() {
        when(userService.getById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.resetPassword(999L, "newpassword");
        });

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试修改用户状态成功")
    void testChangeStatusSuccess() {
        when(userService.getById(1L)).thenReturn(testUser);
        when(userService.updateById(any(User.class))).thenReturn(true);

        Boolean result = userService.changeStatus(1L, 0);

        assertTrue(result);
        verify(userService).updateById(any(User.class));
    }

    @Test
    @DisplayName("测试修改用户状态-用户不存在")
    void testChangeStatusUserNotExists() {
        when(userService.getById(999L)).thenReturn(null);

        BusinessException exception = assertThrows(BusinessException.class, () -> {
            userService.changeStatus(999L, 0);
        });

        assertEquals("用户不存在", exception.getMessage());
    }

    @Test
    @DisplayName("测试更新最后登录信息")
    void testUpdateLastLoginInfo() {
        when(userService.updateById(any(User.class))).thenReturn(true);

        assertDoesNotThrow(() -> {
            userService.updateLastLoginInfo(1L, "127.0.0.1");
        });

        verify(userService).updateById(any(User.class));
    }

    @Test
    @DisplayName("测试空用户ID列表批量删除")
    void testDeleteUsersWithEmptyList() {
        Boolean result = userService.deleteUsers(Arrays.asList());

        assertTrue(result);
        // 验证没有调用删除方法
        verify(userMapper, never()).deleteUserRoles(anyLong());
        verify(userService, never()).removeByIds(any());
    }

    @Test
    @DisplayName("测试null用户ID列表批量删除")
    void testDeleteUsersWithNullList() {
        Boolean result = userService.deleteUsers(null);

        assertTrue(result);
        // 验证没有调用删除方法
        verify(userMapper, never()).deleteUserRoles(anyLong());
        verify(userService, never()).removeByIds(any());
    }
}
