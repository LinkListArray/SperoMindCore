package com.speromind.common.model;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;
import static org.junit.jupiter.api.Assertions.*;

/**
 * Result 统一响应测试
 */
@DisplayName("Result 统一响应测试")
class ResultTest {

    @Test
    @DisplayName("测试成功响应")
    void testSuccess() {
        String data = "success";
        Result<String> result = Result.success(data);
        
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertEquals(data, result.getData());
        assertTrue(result.isSuccess());
        assertFalse(result.isError());
    }

    @Test
    @DisplayName("测试成功响应-无数据")
    void testSuccessNoData() {
        Result<Void> result = Result.success();
        
        assertEquals(200, result.getCode());
        assertEquals("操作成功", result.getMessage());
        assertNull(result.getData());
        assertTrue(result.isSuccess());
        assertFalse(result.isError());
    }

    @Test
    @DisplayName("测试成功响应-自定义消息")
    void testSuccessWithMessage() {
        String message = "自定义成功消息";
        Result<String> result = Result.success("data", message);
        
        assertEquals(200, result.getCode());
        assertEquals(message, result.getMessage());
        assertEquals("data", result.getData());
    }

    @Test
    @DisplayName("测试错误响应-错误码")
    void testErrorWithErrorCode() {
        ErrorCode errorCode = ErrorCode.USER_NOT_FOUND;
        Result<Void> result = Result.error(errorCode);
        
        assertEquals(errorCode.getCode(), result.getCode());
        assertEquals(errorCode.getMessage(), result.getMessage());
        assertNull(result.getData());
        assertFalse(result.isSuccess());
        assertTrue(result.isError());
    }

    @Test
    @DisplayName("测试错误响应-错误码和自定义消息")
    void testErrorWithErrorCodeAndMessage() {
        ErrorCode errorCode = ErrorCode.USER_NOT_FOUND;
        String customMessage = "用户不存在";
        Result<Void> result = Result.error(errorCode.getCode(), customMessage);
        
        assertEquals(errorCode.getCode(), result.getCode());
        assertEquals(customMessage, result.getMessage());
        assertFalse(result.isSuccess());
        assertTrue(result.isError());
    }

    @Test
    @DisplayName("测试错误响应-字符串消息")
    void testErrorWithStringMessage() {
        String message = "业务错误";
        Result<Void> result = Result.error(message);
        
        assertEquals(500, result.getCode());
        assertEquals(message, result.getMessage());
        assertFalse(result.isSuccess());
        assertTrue(result.isError());
    }

    @Test
    @DisplayName("测试条件判断")
    void testConditionalMethods() {
        Result<String> successResult = Result.success("data");
        Result<Void> errorResult = Result.error("error");
        
        assertTrue(successResult.isSuccess());
        assertFalse(successResult.isError());
        
        assertFalse(errorResult.isSuccess());
        assertTrue(errorResult.isError());
    }

    @Test
    @DisplayName("测试toString方法")
    void testToString() {
        Result<String> result = Result.success("test");
        String resultString = result.toString();
        
        assertTrue(resultString.contains("code=200"));
        assertTrue(resultString.contains("message=操作成功"));
        assertTrue(resultString.contains("data=test"));
    }
}
