package com.speromind.common.exception;

import com.speromind.common.enums.ErrorCode;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.DisplayName;

import static org.junit.jupiter.api.Assertions.*;

/**
 * BusinessException 业务异常测试
 */
@DisplayName("BusinessException 业务异常测试")
class BusinessExceptionTest {

    @Test
    @DisplayName("测试使用错误码创建异常")
    void testCreateWithErrorCode() {
        ErrorCode errorCode = ErrorCode.USER_NOT_FOUND;
        BusinessException exception = new BusinessException(errorCode);
        
        assertEquals(errorCode.getCode(), exception.getCode());
        assertEquals(errorCode.getMessage(), exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    @DisplayName("测试使用错误码和自定义消息创建异常")
    void testCreateWithErrorCodeAndCustomMessage() {
        ErrorCode errorCode = ErrorCode.USER_NOT_FOUND;
        String customMessage = "用户不存在或已被删除";
        BusinessException exception = new BusinessException(errorCode, customMessage);
        
        assertEquals(errorCode.getCode(), exception.getCode());
        assertEquals(customMessage, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    @DisplayName("测试使用字符串消息创建异常")
    void testCreateWithStringMessage() {
        String message = "自定义业务异常";
        BusinessException exception = new BusinessException(message);
        
        assertEquals(500, exception.getCode());
        assertEquals(message, exception.getMessage());
        assertNull(exception.getCause());
    }

    @Test
    @DisplayName("测试使用字符串消息和原因创建异常")
    void testCreateWithStringMessageAndCause() {
        String message = "业务异常";
        RuntimeException cause = new RuntimeException("底层异常");
        BusinessException exception = new BusinessException(message, cause);
        
        assertEquals(500, exception.getCode());
        assertEquals(message, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    @DisplayName("测试使用错误码、自定义消息和原因创建异常")
    void testCreateWithErrorCodeMessageAndCause() {
        ErrorCode errorCode = ErrorCode.PASSWORD_ERROR;
        String customMessage = "密码格式不正确";
        IllegalArgumentException cause = new IllegalArgumentException("密码长度不足");
        BusinessException exception = new BusinessException(errorCode, customMessage, cause);
        
        assertEquals(errorCode.getCode(), exception.getCode());
        assertEquals(customMessage, exception.getMessage());
        assertEquals(cause, exception.getCause());
    }

    @Test
    @DisplayName("测试异常类型")
    void testExceptionType() {
        BusinessException exception = new BusinessException(ErrorCode.USER_NOT_FOUND);
        
        assertTrue(exception instanceof RuntimeException);
        assertTrue(exception instanceof BusinessException);
    }

    @Test
    @DisplayName("测试异常链")
    void testExceptionChain() {
        RuntimeException rootCause = new RuntimeException("根本原因");
        BusinessException exception = new BusinessException("业务异常", rootCause);
        
        assertEquals(rootCause, exception.getCause());
        assertEquals(rootCause, exception.getCause().getCause());
    }

    @Test
    @DisplayName("测试toString方法")
    void testToString() {
        BusinessException exception = new BusinessException(ErrorCode.USER_NOT_FOUND);
        String exceptionString = exception.toString();
        
        assertTrue(exceptionString.contains("BusinessException"));
        assertTrue(exceptionString.contains("1001"));
        assertTrue(exceptionString.contains("用户不存在"));
    }

    @Test
    @DisplayName("测试获取错误码")
    void testGetErrorCode() {
        ErrorCode errorCode = ErrorCode.TOKEN_INVALID;
        BusinessException exception = new BusinessException(errorCode);
        
        assertEquals(errorCode, exception.getErrorCode());
    }

    @Test
    @DisplayName("测试静态工厂方法")
    void testStaticFactoryMethods() {
        // 测试使用错误码
        BusinessException exception1 = BusinessException.of(ErrorCode.USER_NOT_FOUND);
        assertEquals(ErrorCode.USER_NOT_FOUND.getCode(), exception1.getCode());
        
        // 测试使用错误码和自定义消息
        BusinessException exception2 = BusinessException.of(ErrorCode.USER_NOT_FOUND, "自定义消息");
        assertEquals(ErrorCode.USER_NOT_FOUND.getCode(), exception2.getCode());
        assertEquals("自定义消息", exception2.getMessage());
        
        // 测试使用字符串消息
        BusinessException exception3 = BusinessException.of("测试消息");
        assertEquals(500, exception3.getCode());
        assertEquals("测试消息", exception3.getMessage());
    }
}
