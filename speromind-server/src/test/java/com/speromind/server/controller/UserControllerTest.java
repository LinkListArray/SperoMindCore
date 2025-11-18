package com.speromind.server.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.speromind.api.dto.UserCreateDTO;
import com.speromind.api.dto.UserQueryDTO;
import com.speromind.api.dto.UserUpdateDTO;
import com.speromind.api.vo.UserVO;
import com.speromind.auth.utils.JwtUtils;
import com.speromind.common.model.PageResult;
import com.speromind.system.service.UserService;
import com.baomidou.mybatisplus.core.metadata.IPage;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.util.Arrays;
import java.util.List;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * 用户控制器测试
 */
@WebMvcTest(UserController.class)
@DisplayName("用户控制器测试")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockBean
    private UserService userService;

    @MockBean
    private JwtUtils jwtUtils;

    @Autowired
    private ObjectMapper objectMapper;

    private UserQueryDTO userQueryDTO;
    private UserCreateDTO userCreateDTO;
    private UserUpdateDTO userUpdateDTO;
    private UserVO mockUserVO;

    @BeforeEach
    void setUp() {
        userQueryDTO = new UserQueryDTO();
        userQueryDTO.setPageNo(1);
        userQueryDTO.setPageSize(10);
        userQueryDTO.setUsername("test");

        userCreateDTO = new UserCreateDTO();
        userCreateDTO.setUsername("newuser");
        userCreateDTO.setPassword("password123");
        userCreateDTO.setNickname("新用户");
        userCreateDTO.setEmail("new@example.com");

        userUpdateDTO = new UserUpdateDTO();
        userUpdateDTO.setId(1L);
        userUpdateDTO.setNickname("更新的用户");
        userUpdateDTO.setEmail("updated@example.com");

        mockUserVO = new UserVO();
        mockUserVO.setId("1");
        mockUserVO.setUsername("testuser");
        mockUserVO.setNickname("测试用户");
        mockUserVO.setEmail("test@example.com");
    }

    @Test
    @DisplayName("测试分页查询用户成功")
    void testGetUserPageSuccess() throws Exception {
        IPage<UserVO> mockPage = mock(IPage.class);
        when(mockPage.getRecords()).thenReturn(Arrays.asList(mockUserVO));
        when(mockPage.getTotal()).thenReturn(25L);
        when(mockPage.getCurrent()).thenReturn(1);
        when(mockPage.getSize()).thenReturn(10);
        when(mockPage.getPages()).thenReturn(3);

        when(userService.selectUserPage(any(UserQueryDTO.class))).thenReturn(mockPage);

        mockMvc.perform(get("/api/v1/user/list")
                .param("pageNo", "1")
                .param("pageSize", "10")
                .param("username", "test"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.records").isArray())
                .andExpect(jsonPath("$.data.records[0].username").value("testuser"))
                .andExpect(jsonPath("$.data.total").value(25));

        verify(userService).selectUserPage(any(UserQueryDTO.class));
    }

    @Test
    @DisplayName("测试获取用户详情成功")
    void testGetUserByIdSuccess() throws Exception {
        when(userService.getUserById(1L)).thenReturn(mockUserVO);

        mockMvc.perform(get("/api/v1/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.id").value("1"))
                .andExpect(jsonPath("$.data.username").value("testuser"));

        verify(userService).getUserById(1L);
    }

    @Test
    @DisplayName("测试创建用户成功")
    void testCreateUserSuccess() throws Exception {
        Long userId = 2L;
        when(userService.createUser(any(UserCreateDTO.class))).thenReturn(userId);

        mockMvc.perform(post("/api/v1/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userCreateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data").value(2));

        verify(userService).createUser(any(UserCreateDTO.class));
    }

    @Test
    @DisplayName("测试更新用户成功")
    void testUpdateUserSuccess() throws Exception {
        when(userService.updateUser(any(UserUpdateDTO.class))).thenReturn(true);

        mockMvc.perform(put("/api/v1/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userUpdateDTO)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userService).updateUser(any(UserUpdateDTO.class));
    }

    @Test
    @DisplayName("测试删除用户成功")
    void testDeleteUserSuccess() throws Exception {
        when(userService.deleteUser(1L)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/user/1"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userService).deleteUser(1L);
    }

    @Test
    @DisplayName("测试批量删除用户成功")
    void testDeleteUsersSuccess() throws Exception {
        List<Long> userIds = Arrays.asList(1L, 2L, 3L);
        when(userService.deleteUsers(userIds)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/user/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userIds)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userService).deleteUsers(userIds);
    }

    @Test
    @DisplayName("测试修改用户状态成功")
    void testChangeUserStatusSuccess() throws Exception {
        when(userService.changeStatus(1L, 0)).thenReturn(true);

        mockMvc.perform(put("/api/v1/user/1/status")
                .param("status", "0"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userService).changeStatus(1L, 0);
    }

    @Test
    @DisplayName("测试重置用户密码成功")
    void testResetUserPasswordSuccess() throws Exception {
        when(userService.resetPassword(1L, "newpassword")).thenReturn(true);

        mockMvc.perform(put("/api/v1/user/1/password")
                .param("password", "newpassword"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userService).resetPassword(1L, "newpassword");
    }

    @Test
    @DisplayName("测试获取当前用户信息成功")
    void testGetCurrentUserInfoSuccess() throws Exception {
        when(jwtUtils.getUserId(anyString())).thenReturn(1L);
        when(userService.getUserById(1L)).thenReturn(mockUserVO);

        mockMvc.perform(get("/api/v1/user/info")
                .header("Authorization", "Bearer access-token"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200))
                .andExpect(jsonPath("$.data.username").value("testuser"));

        verify(jwtUtils).getUserId(anyString());
        verify(userService).getUserById(1L);
    }

    @Test
    @DisplayName("测试分页查询参数验证")
    void testGetUserPageParameterValidation() throws Exception {
        mockMvc.perform(get("/api/v1/user/list"))
                .andExpect(status().isOk());
        
        mockMvc.perform(get("/api/v1/user/list")
                .param("pageNo", "0"))
                .andExpect(status().isOk());
        
        mockMvc.perform(get("/api/v1/user/list")
                .param("pageSize", "0"))
                .andExpect(status().isOk());
    }

    @Test
    @DisplayName("测试创建用户参数验证")
    void testCreateUserParameterValidation() throws Exception {
        // 测试空参数
        UserCreateDTO emptyDTO = new UserCreateDTO();
        mockMvc.perform(post("/api/v1/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emptyDTO)))
                .andExpect(status().isBadRequest());

        // 测试用户名为空
        userCreateDTO.setUsername("");
        mockMvc.perform(post("/api/v1/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(userCreateDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("测试更新用户参数验证")
    void testUpdateUserParameterValidation() throws Exception {
        // 测试缺少ID
        UserUpdateDTO invalidDTO = new UserUpdateDTO();
        invalidDTO.setNickname("测试");
        
        mockMvc.perform(put("/api/v1/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(invalidDTO)))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("测试业务异常处理")
    void testBusinessExceptionHandling() throws Exception {
        when(userService.getUserById(999L))
                .thenThrow(new RuntimeException("用户不存在"));

        mockMvc.perform(get("/api/v1/user/999"))
                .andExpect(status().isInternalServerError());
    }

    @Test
    @DisplayName("测试JSON格式错误处理")
    void testInvalidJsonFormat() throws Exception {
        String invalidJson = "{ invalid json }";

        mockMvc.perform(post("/api/v1/user")
                .contentType(MediaType.APPLICATION_JSON)
                .content(invalidJson))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("测试HTTP方法不支持")
    void testMethodNotAllowed() throws Exception {
        mockMvc.perform(patch("/api/v1/user/1"))
                .andExpect(status().isMethodNotAllowed());
    }

    @Test
    @DisplayName("测试路径参数类型错误")
    void testInvalidPathParameter() throws Exception {
        mockMvc.perform(get("/api/v1/user/abc"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("测试批量删除空列表")
    void testDeleteUsersEmptyList() throws Exception {
        List<Long> emptyList = Arrays.asList();
        when(userService.deleteUsers(emptyList)).thenReturn(true);

        mockMvc.perform(delete("/api/v1/user/batch")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(emptyList)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.code").value(200));

        verify(userService).deleteUsers(emptyList);
    }

    @Test
    @DisplayName("测试缺少Authorization头")
    void testMissingAuthorizationHeader() throws Exception {
        mockMvc.perform(get("/api/v1/user/info"))
                .andExpect(status().isBadRequest());
    }

    @Test
    @DisplayName("测试无效Authorization头格式")
    void testInvalidAuthorizationHeaderFormat() throws Exception {
        mockMvc.perform(get("/api/v1/user/info")
                .header("Authorization", "InvalidFormat token"))
                .andExpect(status().isBadRequest());
    }
}
