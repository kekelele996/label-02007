package com.smart.accounting.common;

import lombok.Getter;
import lombok.RequiredArgsConstructor;

/**
 * 统一错误码枚举
 */
@Getter
@RequiredArgsConstructor
public enum ErrorCode {
    
    // 通用错误 1xxx
    SUCCESS(200, "操作成功"),
    SYSTEM_ERROR(1000, "系统繁忙，请稍后重试"),
    PARAM_ERROR(1001, "参数校验失败"),
    
    // 认证错误 2xxx
    UNAUTHORIZED(2001, "未登录或登录已过期"),
    TOKEN_INVALID(2002, "Token无效"),
    TOKEN_EXPIRED(2003, "Token已过期"),
    USERNAME_OR_PASSWORD_ERROR(2004, "用户名或密码错误"),
    USERNAME_EXISTS(2005, "用户名已存在"),
    USER_NOT_FOUND(2006, "用户不存在"),
    
    // 业务错误 3xxx
    CATEGORY_NOT_FOUND(3001, "分类不存在"),
    CATEGORY_IN_USE(3002, "分类下存在记录，无法删除"),
    RECORD_NOT_FOUND(3003, "记录不存在"),
    NO_PERMISSION(3004, "无权限操作此资源"),
    BUDGET_NOT_FOUND(3005, "预算不存在"),
    BUDGET_ALREADY_EXISTS(3006, "该月份已存在相同类型的预算");
    
    private final int code;
    private final String message;
}
