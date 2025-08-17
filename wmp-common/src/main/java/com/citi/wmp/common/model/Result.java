package com.citi.wmp.common.model;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;

/**
 * 统一响应结果类
 * <p>
 * 该类用于封装所有API的返回结果，提供统一的响应格式，包括：
 * - 状态码：表示请求处理的结果状态
 * - 消息：对结果的文字描述
 * - 数据：实际返回的业务数据
 * 
 * @param <T> 返回数据的类型
 * @author Wealth Management Platform Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class Result<T> implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 成功状态码
     */
    public static final int SUCCESS_CODE = 200;
    
    /**
     * 通用错误状态码
     */
    public static final int ERROR_CODE = 500;
    
    /**
     * 未授权状态码
     */
    public static final int UNAUTHORIZED_CODE = 401;
    
    /**
     * 禁止访问状态码
     */
    public static final int FORBIDDEN_CODE = 403;
    
    /**
     * 资源不存在状态码
     */
    public static final int NOT_FOUND_CODE = 404;
    
    /**
     * 参数错误状态码
     */
    public static final int PARAM_ERROR_CODE = 400;
    
    /**
     * 业务异常状态码
     */
    public static final int BUSINESS_ERROR_CODE = 600;

    /**
     * 状态码
     */
    private int code;
    
    /**
     * 消息
     */
    private String message;
    
    /**
     * 数据
     */
    private T data;
    
    /**
     * 请求ID，用于追踪
     */
    private String requestId;
    
    /**
     * 时间戳
     */
    private long timestamp;

    /**
     * 创建成功结果，不带数据
     *
     * @param <T> 数据类型
     * @return 成功结果
     */
    public static <T> Result<T> success() {
        return Result.<T>builder()
                .code(SUCCESS_CODE)
                .message("Success")
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * 创建成功结果，带数据
     *
     * @param data 返回数据
     * @param <T>  数据类型
     * @return 成功结果
     */
    public static <T> Result<T> success(T data) {
        return Result.<T>builder()
                .code(SUCCESS_CODE)
                .message("Success")
                .data(data)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * 创建成功结果，带数据和消息
     *
     * @param data    返回数据
     * @param message 成功消息
     * @param <T>     数据类型
     * @return 成功结果
     */
    public static <T> Result<T> success(T data, String message) {
        return Result.<T>builder()
                .code(SUCCESS_CODE)
                .message(message)
                .data(data)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * 创建错误结果
     *
     * @param code    错误码
     * @param message 错误消息
     * @param <T>     数据类型
     * @return 错误结果
     */
    public static <T> Result<T> error(int code, String message) {
        return Result.<T>builder()
                .code(code)
                .message(message)
                .timestamp(System.currentTimeMillis())
                .build();
    }

    /**
     * 创建通用错误结果
     *
     * @param message 错误消息
     * @param <T>     数据类型
     * @return 错误结果
     */
    public static <T> Result<T> error(String message) {
        return error(ERROR_CODE, message);
    }

    /**
     * 创建参数错误结果
     *
     * @param message 错误消息
     * @param <T>     数据类型
     * @return 参数错误结果
     */
    public static <T> Result<T> paramError(String message) {
        return error(PARAM_ERROR_CODE, message);
    }

    /**
     * 创建业务错误结果
     *
     * @param message 错误消息
     * @param <T>     数据类型
     * @return 业务错误结果
     */
    public static <T> Result<T> businessError(String message) {
        return error(BUSINESS_ERROR_CODE, message);
    }

    /**
     * 创建未授权错误结果
     *
     * @param <T> 数据类型
     * @return 未授权错误结果
     */
    public static <T> Result<T> unauthorized() {
        return error(UNAUTHORIZED_CODE, "Unauthorized");
    }

    /**
     * 创建禁止访问错误结果
     *
     * @param <T> 数据类型
     * @return 禁止访问错误结果
     */
    public static <T> Result<T> forbidden() {
        return error(FORBIDDEN_CODE, "Forbidden");
    }

    /**
     * 创建资源不存在错误结果
     *
     * @param <T> 数据类型
     * @return 资源不存在错误结果
     */
    public static <T> Result<T> notFound() {
        return error(NOT_FOUND_CODE, "Resource not found");
    }
}