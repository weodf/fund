package com.citi.wmp.trading.controller;

import com.citi.wmp.common.model.ApiResponse;
import com.citi.wmp.trading.dto.OrderRequest;
import com.citi.wmp.trading.dto.OrderResponse;
import com.citi.wmp.trading.dto.TradeOrderDTO;
import com.citi.wmp.trading.service.TradeService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 交易服务控制器
 */
@RestController
@RequestMapping("/api/v1/trades")
@RequiredArgsConstructor
public class TradeController {

    private final TradeService tradeService;

    /**
     * 创建交易订单
     */
    @PostMapping("/orders")
    public ApiResponse<OrderResponse> createOrder(@Valid @RequestBody OrderRequest request) {
        OrderResponse response = tradeService.createOrder(request);
        return ApiResponse.success(response);
    }

    /**
     * 取消订单
     */
    @PostMapping("/orders/{orderNo}/cancel")
    public ApiResponse<Boolean> cancelOrder(
            @PathVariable String orderNo,
            @RequestParam(required = false) String reason) {
        boolean result = tradeService.cancelOrder(orderNo, reason);
        return ApiResponse.success(result);
    }

    /**
     * 处理订单
     */
    @PostMapping("/orders/{orderNo}/process")
    public ApiResponse<OrderResponse> processOrder(@PathVariable String orderNo) {
        OrderResponse response = tradeService.processOrder(orderNo);
        return ApiResponse.success(response);
    }

    /**
     * 查询订单
     */
    @GetMapping("/orders/{orderNo}")
    public ApiResponse<TradeOrderDTO> getOrder(@PathVariable String orderNo) {
        TradeOrderDTO order = tradeService.getOrder(orderNo);
        return ApiResponse.success(order);
    }

    /**
     * 查询账户订单
     */
    @GetMapping("/orders/account/{accountId}")
    public ApiResponse<Page<TradeOrderDTO>> getAccountOrders(
            @PathVariable String accountId,
            Pageable pageable) {
        Page<TradeOrderDTO> orders = tradeService.getAccountOrders(accountId, pageable);
        return ApiResponse.success(orders);
    }

    /**
     * 查询产品订单
     */
    @GetMapping("/orders/product/{productId}")
    public ApiResponse<List<TradeOrderDTO>> getProductOrders(
            @PathVariable String productId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<TradeOrderDTO> orders = tradeService.getProductOrders(productId, startTime, endTime);
        return ApiResponse.success(orders);
    }

    /**
     * 更新订单风险评分
     */
    @PostMapping("/orders/{orderNo}/risk-score")
    public ApiResponse<Boolean> updateOrderRiskScore(
            @PathVariable String orderNo,
            @RequestParam Integer riskScore) {
        boolean result = tradeService.updateOrderRiskScore(orderNo, riskScore);
        return ApiResponse.success(result);
    }

    /**
     * 确认订单结算
     */
    @PostMapping("/orders/{orderNo}/settle")
    public ApiResponse<Boolean> confirmOrderSettlement(@PathVariable String orderNo) {
        boolean result = tradeService.confirmOrderSettlement(orderNo);
        return ApiResponse.success(result);
    }

    /**
     * 获取交易统计信息
     */
    @GetMapping("/statistics")
    public ApiResponse<List<Object[]>> getTradingStatistics(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime startTime,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime endTime) {
        List<Object[]> statistics = tradeService.getTradingStatistics(startTime, endTime);
        return ApiResponse.success(statistics);
    }
}