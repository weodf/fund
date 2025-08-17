package com.citi.wmp.common.event;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.io.Serializable;
import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 产品事件
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductEvent implements Serializable {

    private static final long serialVersionUID = 1L;

    /**
     * 产品ID
     */
    private Long productId;

    /**
     * 产品代码
     */
    private String productCode;

    /**
     * 事件类型
     */
    private EventType eventType;

    /**
     * 事件时间
     */
    private LocalDateTime eventTime;

    /**
     * 事件数据
     */
    private String eventData;

    /**
     * 事件类型枚举
     */
    public enum EventType {
        CREATED,        // 产品创建
        UPDATED,        // 产品更新
        STATUS_CHANGED, // 状态变更
        NAV_UPDATED,    // 净值更新
        SALES_UPDATED   // 销售情况更新
    }
}