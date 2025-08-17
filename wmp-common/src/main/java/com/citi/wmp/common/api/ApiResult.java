package com.citi.wmp.common.api;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.Instant;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ApiResult<T> {
    
    private int code;
    private String message;
    private T data;
    private String timestamp;
    private String requestId;
    
    public static <T> ApiResult<T> success() {
        return success(null);
    }
    
    public static <T> ApiResult<T> success(T data) {
        return ApiResult.<T>builder()
                .code(200)
                .message("Success")
                .data(data)
                .timestamp(Instant.now().toString())
                .requestId(RequestContextHolder.getRequestId())
                .build();
    }
    
    public static <T> ApiResult<T> error(int code, String message) {
        return ApiResult.<T>builder()
                .code(code)
                .message(message)
                .timestamp(Instant.now().toString())
                .requestId(RequestContextHolder.getRequestId())
                .build();
    }
}