package com.speromind.server.testutil;

import com.speromind.api.dto.LoginDTO;
import com.speromind.api.dto.UserCreateDTO;
import com.speromind.api.dto.UserQueryDTO;
import com.speromind.api.dto.UserUpdateDTO;
import com.speromind.api.vo.LoginVO;
import com.speromind.api.vo.UserInfoVO;
import com.speromind.api.vo.UserVO;
import com.speromind.system.entity.User;
import com.speromind.system.entity.Role;
import com.speromind.system.entity.Menu;

import java.time.LocalDateTime;
import java.util.Arrays;
import java.util.List;

/**
 * 测试数据构建器
 */
public class TestDataBuilder {

    /**
     * 构建测试用户
     */
    public static User buildTestUser() {
        User user = new User();
        user.setId(1L);
        user.setUsername("testuser");
        user.setPassword("$2a$10$encodedPassword");
        user.setNickname("测试用户");
        user.setEmail("test@example.com");
        user.setPhone("13800138000");
        user.setSex(1);
        user.setDeptId(100L);
        user.setPositionId(1L);
        user.setStatus(1);
        user.setLastLoginTime(LocalDateTime.now());
        user.setLastLoginIp("127.0.0.1");
        user.setRemark("测试用户");
        user.setCreateTime(LocalDateTime.now());
        user.setUpdateTime(LocalDateTime.now());
        user.setCreateBy(1L);
        user.setUpdateBy(1L);
        user.setDeleted(0);
        user.setVersion(1);
        return user;
    }

    /**
     * 构建测试管理员用户
     */
    public static User buildAdminUser() {
        User user = buildTestUser();
        user.setId(1L);
        user.setUsername("admin");
        user.setNickname("超级管理员");
        user.setEmail("admin@example.com");
        return user;
    }

    /**
     * 构建测试角色
     */
    public static Role buildTestRole() {
        Role role = new Role();
        role.setId(1L);
        role.setRoleCode("TEST_ROLE");
        role.setRoleName("测试角色");
        role.setDescription("测试角色描述");
        role.setOrderNum(1);
        role.setStatus(1);
        role.setRemark("测试角色");
        role.setCreateTime(LocalDateTime.now());
        role.setUpdateTime(LocalDateTime.now());
        role.setCreateBy(1L);
        role.setUpdateBy(1L);
        role.setDeleted(0);
        role.setVersion(1);
        return role;
    }

    /**
     * 构建测试菜单
     */
    public static Menu buildTestMenu() {
        Menu menu = new Menu();
        menu.setId(1L);
        menu.setParentId(0L);
        menu.setName("测试菜单");
        menu.setPath("/test");
        menu.setComponent("/test/index");
        menu.setMenuType(1);
        menu.setPermissionCode("test:view");
        menu.setIcon("test-icon");
        menu.setTitle("测试菜单");
        menu.setOrderNo(1);
        menu.setHideMenu(0);
        menu.setIgnoreKeepAlive(0);
        menu.setAffix(0);
        menu.setStatus(1);
        menu.setRemark("测试菜单");
        menu.setCreateTime(LocalDateTime.now());
        menu.setUpdateTime(LocalDateTime.now());
        menu.setCreateBy(1L);
        menu.setUpdateBy(1L);
        menu.setDeleted(0);
        menu.setVersion(1);
        return menu;
    }

    /**
     * 构建登录DTO
     */
    public static LoginDTO buildLoginDTO() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("testuser");
        loginDTO.setPassword("password123");
        loginDTO.setCaptcha("123456");
        loginDTO.setCaptchaKey("test-key");
        return loginDTO;
    }

    /**
     * 构建管理员登录DTO
     */
    public static LoginDTO buildAdminLoginDTO() {
        LoginDTO loginDTO = buildLoginDTO();
        loginDTO.setUsername("admin");
        loginDTO.setPassword("admin123");
        return loginDTO;
    }

    /**
     * 构建用户查询DTO
     */
    public static UserQueryDTO buildUserQueryDTO() {
        UserQueryDTO queryDTO = new UserQueryDTO();
        queryDTO.setPageNo(1);
        queryDTO.setPageSize(10);
        queryDTO.setUsername("test");
        queryDTO.setNickname("测试");
        queryDTO.setEmail("test@example.com");
        queryDTO.setStatus(1);
        queryDTO.setDeptId(100L);
        queryDTO.setPositionId(1L);
        return queryDTO;
    }

    /**
     * 构建用户创建DTO
     */
    public static UserCreateDTO buildUserCreateDTO() {
        UserCreateDTO createDTO = new UserCreateDTO();
        createDTO.setUsername("newuser");
        createDTO.setPassword("password123");
        createDTO.setNickname("新用户");
        createDTO.setEmail("new@example.com");
        createDTO.setPhone("13800138001");
        createDTO.setSex(1);
        createDTO.setDeptId(100L);
        createDTO.setPositionId(1L);
        createDTO.setRoleIds(Arrays.asList(1L, 2L));
        return createDTO;
    }

    /**
     * 构建用户更新DTO
     */
    public static UserUpdateDTO buildUserUpdateDTO() {
        UserUpdateDTO updateDTO = new UserUpdateDTO();
        updateDTO.setId(1L);
        updateDTO.setUsername("updateduser");
        updateDTO.setNickname("更新的用户");
        updateDTO.setEmail("updated@example.com");
        updateDTO.setPhone("13800138002");
        updateDTO.setSex(2);
        updateDTO.setDeptId(101L);
        updateDTO.setPositionId(2L);
        updateDTO.setRoleIds(Arrays.asList(2L, 3L));
        return updateDTO;
    }

    /**
     * 构建用户VO
     */
    public static UserVO buildUserVO() {
        UserVO userVO = new UserVO();
        userVO.setId("1");
        userVO.setUsername("testuser");
        userVO.setNickname("测试用户");
        userVO.setEmail("test@example.com");
        userVO.setPhone("13800138000");
        userVO.setSex(1);
        userVO.setDeptId("100");
        userVO.setPositionId("1");
        userVO.setStatus(1);
        userVO.setLastLoginTime(LocalDateTime.now().toString());
        userVO.setLastLoginIp("127.0.0.1");
        userVO.setCreateTime(LocalDateTime.now().toString());
        userVO.setUpdateTime(LocalDateTime.now().toString());
        return userVO;
    }

    /**
     * 构建登录VO
     */
    public static LoginVO buildLoginVO() {
        LoginVO loginVO = new LoginVO();
        loginVO.setAccessToken("access-token");
        loginVO.setRefreshToken("refresh-token");
        loginVO.setExpiresIn(7200L);
        return loginVO;
    }

    /**
     * 构建用户信息VO
     */
    public static UserInfoVO buildUserInfoVO() {
        UserInfoVO userInfoVO = new UserInfoVO();
        userInfoVO.setUserId("1");
        userInfoVO.setUsername("admin");
        userInfoVO.setNickname("超级管理员");
        userInfoVO.setEmail("admin@example.com");
        userInfoVO.setPhone("13800138000");
        userInfoVO.setSex(1);
        userInfoVO.setDeptId("100");
        userInfoVO.setPositionId("1");
        userInfoVO.setStatus(1);
        userInfoVO.setRoles(Arrays.asList("admin", "user"));
        userInfoVO.setPermCodes(Arrays.asList("user:query", "user:add", "user:edit"));
        return userInfoVO;
    }

    /**
     * 构建用户列表
     */
    public static List<UserVO> buildUserVOList() {
        return Arrays.asList(
            buildUserVO(),
            buildUserVO2()
        );
    }

    /**
     * 构建第二个用户VO
     */
    public static UserVO buildUserVO2() {
        UserVO userVO = buildUserVO();
        userVO.setId("2");
        userVO.setUsername("testuser2");
        userVO.setNickname("测试用户2");
        return userVO;
    }

    /**
     * 构建角色列表
     */
    public static List<String> buildRoleList() {
        return Arrays.asList("admin", "user", "manager");
    }

    /**
     * 构建权限列表
     */
    public static List<String> buildPermissionList() {
        return Arrays.asList(
            "user:query", "user:add", "user:edit", "user:delete",
            "role:query", "role:add", "role:edit", "role:delete",
            "menu:query", "menu:add", "menu:edit", "menu:delete"
        );
    }

    /**
     * 构建无效的登录DTO
     */
    public static LoginDTO buildInvalidLoginDTO() {
        LoginDTO loginDTO = new LoginDTO();
        loginDTO.setUsername("");  // 空用户名
        loginDTO.setPassword("");  // 空密码
        return loginDTO;
    }

    /**
     * 构建无效的用户创建DTO
     */
    public static UserCreateDTO buildInvalidUserCreateDTO() {
        UserCreateDTO createDTO = new UserCreateDTO();
        createDTO.setUsername("");  // 空用户名
        createDTO.setPassword("");  // 空密码
        return createDTO;
    }
}
