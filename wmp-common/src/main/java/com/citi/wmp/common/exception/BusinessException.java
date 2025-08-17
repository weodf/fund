package com.citi.wmp.common.exception;

import lombok.Getter;

/**
 * 业务异常类
 * <p>
 * 该异常用于表示业务逻辑错误，如参数校验失败、业务规则冲突等。
 * 与系统异常不同，业务异常通常是可预期的，需要明确告知用户具体的错误原因。
 * 
 * @author Wealth Management Platform Team
 */
@Getter
public class BusinessException extends RuntimeException {

    /**
     * 错误码
     */
    private final int code;

    /**
     * 错误消息
     */
    private final String message;

    /**
     * 构造函数
     *
     * @param code    错误码
     * @param message 错误消息
     */
    public BusinessException(int code, String message) {
        super(message);
        this.code = code;
        this.message = message;
    }

    /**
     * 构造函数
     *
     * @param code    错误码
     * @param message 错误消息
     * @param cause   异常原因
     */
    public BusinessException(int code, String message, Throwable cause) {
        super(message, cause);
        this.code = code;
        this.message = message;
    }

    /**
     * 使用默认业务错误码构造异常
     *
     * @param message 错误消息
     * @return 业务异常
     */
    public static BusinessException of(String message) {
        return new BusinessException(600, message);
    }

    /**
     * 使用指定错误码构造异常
     *
     * @param code    错误码
     * @param message 错误消息
     * @return 业务异常
     */
    public static BusinessException of(int code, String message) {
        return new BusinessException(code, message);
    }

    /**
     * 参数错误异常
     *
     * @param message 错误消息
     * @return 参数错误异常
     */
    public static BusinessException paramError(String message) {
        return new BusinessException(400, message);
    }

    /**
     * 资源不存在异常
     *
     * @param message 错误消息
     * @return 资源不存在异常
     */
    public static BusinessException notFound(String message) {
        return new BusinessException(404, message);
    }

    /**
     * 权限不足异常
     *
     * @param message 错误消息
     * @return 权限不足异常
     */
    public static BusinessException forbidden(String message) {
        return new BusinessException(403, message);
    }

    /**
     * 资源冲突异常
     *
     * @param message 错误消息
     * @return 资源冲突异常
     */
    public static BusinessException conflict(String message) {
        return new BusinessException(409, message);
    }
}