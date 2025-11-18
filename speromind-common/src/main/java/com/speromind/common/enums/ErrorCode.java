package com.speromind.common.enums;

/**
 * 统一错误码枚举
 * 约定：0 成功；A01xx 参数错误；A03xx 权限不足；A04xx 鉴权失败；A05xx 业务冲突；A09xx 系统异常
 */
public enum ErrorCode {
    
    SUCCESS(0, "OK"),
    
    // 参数错误 A01xx
    INVALID_PARAMETER(1001, "参数错误"),
    MISSING_PARAMETER(1002, "缺少必要参数"),
    PARAMETER_FORMAT_ERROR(1003, "参数格式错误"),
    
    // 权限不足 A03xx
    ACCESS_DENIED(3001, "权限不足"),
    FORBIDDEN_OPERATION(3002, "禁止操作"),
    
    // 鉴权失败 A04xx
    UNAUTHORIZED(4001, "未认证"),
    TOKEN_EXPIRED(4002, "令牌已过期"),
    TOKEN_INVALID(4003, "令牌无效"),
    LOGIN_FAILED(4004, "登录失败"),
    USER_NOT_FOUND(4005, "用户不存在"),
    PASSWORD_ERROR(4006, "密码错误"),
    ACCOUNT_LOCKED(4007, "账户已锁定"),
    
    // 业务冲突 A05xx
    DATA_CONFLICT(5001, "数据冲突"),
    DATA_EXISTS(5002, "数据已存在"),
    DATA_NOT_EXISTS(5003, "数据不存在"),
    BUSINESS_ERROR(5004, "业务错误"),
    
    // 系统异常 A09xx
    SYSTEM_ERROR(9001, "系统异常"),
    DATABASE_ERROR(9002, "数据库异常"),
    NETWORK_ERROR(9003, "网络异常"),
    SERVER_ERROR(9004, "服务器内部错误");

    private final Integer code;
    private final String message;

    ErrorCode(Integer code, String message) {
        this.code = code;
        this.message = message;
    }

    public Integer getCode() {
        return code;
    }

    public String getMessage() {
        return message;
    }
}
