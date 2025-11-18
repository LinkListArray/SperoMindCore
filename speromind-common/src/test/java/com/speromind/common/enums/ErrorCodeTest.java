package com.speromind.common.enums;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * ErrorCode 错误码枚举测试
 */
@DisplayName("ErrorCode 错误码枚举测试")
class ErrorCodeTest {

    @Test
    @DisplayName("测试错误码枚举值")
    void testErrorCodeValues() {
        assertEquals(200, ErrorCode.SUCCESS.getCode());
        assertEquals("操作成功", ErrorCode.SUCCESS.getMessage());
        
        assertEquals(400, ErrorCode.BAD_REQUEST.getCode());
        assertEquals("请求参数错误", ErrorCode.BAD_REQUEST.getMessage());
        
        assertEquals(401, ErrorCode.UNAUTHORIZED.getCode());
        assertEquals("未授权访问", ErrorCode.UNAUTHORIZED.getMessage());
        
        assertEquals(403, ErrorCode.FORBIDDEN.getCode());
        assertEquals("禁止访问", ErrorCode.FORBIDDEN.getMessage());
        
        assertEquals(404, ErrorCode.NOT_FOUND.getCode());
        assertEquals("资源不存在", ErrorCode.NOT_FOUND.getMessage());
        
        assertEquals(500, ErrorCode.INTERNAL_SERVER_ERROR.getCode());
        assertEquals("系统内部错误", ErrorCode.INTERNAL_SERVER_ERROR.getMessage());
    }

    @Test
    @DisplayName("测试业务错误码")
    void testBusinessErrorCodes() {
        assertEquals(1001, ErrorCode.USER_NOT_FOUND.getCode());
        assertEquals("用户不存在", ErrorCode.USER_NOT_FOUND.getMessage());
        
        assertEquals(1002, ErrorCode.USER_ALREADY_EXISTS.getCode());
        assertEquals("用户已存在", ErrorCode.USER_ALREADY_EXISTS.getMessage());
        
        assertEquals(1003, ErrorCode.PASSWORD_ERROR.getCode());
        assertEquals("密码错误", ErrorCode.PASSWORD_ERROR.getMessage());
        
        assertEquals(1004, ErrorCode.ACCOUNT_LOCKED.getCode());
        assertEquals("账户已锁定", ErrorCode.ACCOUNT_LOCKED.getMessage());
        
        assertEquals(2001, ErrorCode.ROLE_NOT_FOUND.getCode());
        assertEquals("角色不存在", ErrorCode.ROLE_NOT_FOUND.getMessage());
        
        assertEquals(3001, ErrorCode.MENU_NOT_FOUND.getCode());
        assertEquals("菜单不存在", ErrorCode.MENU_NOT_FOUND.getMessage());
        
        assertEquals(4001, ErrorCode.TOKEN_INVALID.getCode());
        assertEquals("令牌无效", ErrorCode.TOKEN_INVALID.getMessage());
        
        assertEquals(4002, ErrorCode.TOKEN_EXPIRED.getCode());
        assertEquals("令牌已过期", ErrorCode.TOKEN_EXPIRED.getMessage());
    }

    @Test
    @DisplayName("测试枚举查找")
    void testFindByCode() {
        ErrorCode success = ErrorCode.fromCode(200);
        assertEquals(ErrorCode.SUCCESS, success);
        
        ErrorCode userNotFound = ErrorCode.fromCode(1001);
        assertEquals(ErrorCode.USER_NOT_FOUND, userNotFound);
        
        ErrorCode unknown = ErrorCode.fromCode(9999);
        assertNull(unknown);
    }

    @Test
    @DisplayName("测试枚举数量")
    void testEnumSize() {
        ErrorCode[] errorCodes = ErrorCode.values();
        assertTrue(errorCodes.length > 10); // 至少有10个错误码
        
        // 验证包含关键错误码
        boolean hasSuccess = false;
        boolean hasUserNotFound = false;
        boolean hasTokenInvalid = false;
        
        for (ErrorCode code : errorCodes) {
            if (code == ErrorCode.SUCCESS) hasSuccess = true;
            if (code == ErrorCode.USER_NOT_FOUND) hasUserNotFound = true;
            if (code == ErrorCode.TOKEN_INVALID) hasTokenInvalid = true;
        }
        
        assertTrue(hasSuccess);
        assertTrue(hasUserNotFound);
        assertTrue(hasTokenInvalid);
    }

    @Test
    @DisplayName("测试枚举名称")
    void testEnumNames() {
        assertEquals("SUCCESS", ErrorCode.SUCCESS.name());
        assertEquals("USER_NOT_FOUND", ErrorCode.USER_NOT_FOUND.name());
        assertEquals("TOKEN_INVALID", ErrorCode.TOKEN_INVALID.name());
    }

    @Test
    @DisplayName("测试toString方法")
    void testToString() {
        String successString = ErrorCode.SUCCESS.toString();
        assertTrue(successString.contains("200"));
        assertTrue(successString.contains("操作成功"));
        
        String userNotFoundString = ErrorCode.USER_NOT_FOUND.toString();
        assertTrue(userNotFoundString.contains("1001"));
        assertTrue(userNotFoundString.contains("用户不存在"));
    }
}
