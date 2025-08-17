package com.citi.wmp.trading.dto;

import com.citi.wmp.trading.model.TradeOrder.OrderStatus;
import com.citi.wmp.trading.model.TradeOrder.OrderType;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDateTime;

/**
 * 订单响应DTO
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class OrderResponse {

    /**
     * 订单号
     */
    private String orderNo;

    /**
     * 账户ID
     */
    private String accountId;

    /**
     * 产品ID
     */
    private String productId;

    /**
     * 订单类型
     */
    private OrderType orderType;

    /**
     * 订单状态
     */
    private OrderStatus orderStatus;

    /**
     * 数量
     */
    private BigDecimal quantity;

    /**
     * 价格
     */
    private BigDecimal price;

    /**
     * 总金额
     */
    private BigDecimal totalAmount;

    /**
     * 手续费
     */
    private BigDecimal feeAmount;

    /**
     * 币种
     */
    private String currency;

    /**
     * 交易时间
     */
    private LocalDateTime tradeTime;

    /**
     * 结算时间
     */
    private LocalDateTime settlementTime;

    /**
     * 风险等级
     */
    private String riskLevel;

    /**
     * 风险分数
     */
    private Integer riskScore;

    /**
     * 交易渠道
     */
    private String channel;

    /**
     * 错误码
     */
    private String errorCode;

    /**
     * 错误信息
     */
    private String errorMessage;

    /**
     * 是否成功
     */
    private boolean success;

    /**
     * 备注
     */
    private String remarks;
}