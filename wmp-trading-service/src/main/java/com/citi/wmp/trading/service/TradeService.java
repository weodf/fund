package com.citi.wmp.trading.service;

import com.citi.wmp.trading.dto.OrderRequest;
import com.citi.wmp.trading.dto.OrderResponse;
import com.citi.wmp.trading.dto.TradeOrderDTO;
import com.citi.wmp.trading.model.TradeOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.time.LocalDateTime;
import java.util.List;

/**
 * 交易服务接口
 */
public interface TradeService {

    /**
     * 创建交易订单
     *
     * @param request 订单请求
     * @return 订单响应
     */
    OrderResponse createOrder(OrderRequest request);

    /**
     * 取消订单
     *
     * @param orderNo 订单号
     * @param reason 取消原因
     * @return 是否成功
     */
    boolean cancelOrder(String orderNo, String reason);

    /**
     * 处理订单
     *
     * @param orderNo 订单号
     * @return 处理结果
     */
    OrderResponse processOrder(String orderNo);

    /**
     * 查询订单
     *
     * @param orderNo 订单号
     * @return 订单信息
     */
    TradeOrderDTO getOrder(String orderNo);

    /**
     * 查询账户订单
     *
     * @param accountId 账户ID
     * @param pageable 分页参数
     * @return 订单列表
     */
    Page<TradeOrderDTO> getAccountOrders(String accountId, Pageable pageable);

    /**
     * 查询产品订单
     *
     * @param productId 产品ID
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 订单列表
     */
    List<TradeOrderDTO> getProductOrders(String productId, LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 批量处理待处理订单
     *
     * @return 处理的订单数量
     */
    int processPendingOrders();

    /**
     * 清理过期订单
     *
     * @param cutoffTime 截止时间
     * @return 清理的订单数量
     */
    int cleanupStaleOrders(LocalDateTime cutoffTime);

    /**
     * 更新订单风险评分
     *
     * @param orderNo 订单号
     * @param riskScore 风险评分
     * @return 是否成功
     */
    boolean updateOrderRiskScore(String orderNo, Integer riskScore);

    /**
     * 确认订单结算
     *
     * @param orderNo 订单号
     * @return 是否成功
     */
    boolean confirmOrderSettlement(String orderNo);

    /**
     * 查询待风控检查的订单
     *
     * @param limit 限制数量
     * @return 订单列表
     */
    List<TradeOrder> getOrdersNeedingRiskCheck(int limit);

    /**
     * 获取交易统计信息
     *
     * @param startTime 开始时间
     * @param endTime 结束时间
     * @return 统计信息
     */
    List<Object[]> getTradingStatistics(LocalDateTime startTime, LocalDateTime endTime);
}