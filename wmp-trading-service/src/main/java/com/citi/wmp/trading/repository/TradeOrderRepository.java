package com.citi.wmp.trading.repository;

import com.citi.wmp.trading.model.TradeOrder;
import com.citi.wmp.trading.model.TradeOrder.OrderStatus;
import com.citi.wmp.trading.model.TradeOrder.OrderType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 交易订单数据访问层
 */
@Repository
public interface TradeOrderRepository extends JpaRepository<TradeOrder, String>,
        JpaSpecificationExecutor<TradeOrder> {

    /**
     * 根据订单号查询订单
     */
    Optional<TradeOrder> findByOrderNo(String orderNo);

    /**
     * 查询账户的所有订单
     */
    Page<TradeOrder> findByAccountId(String accountId, Pageable pageable);

    /**
     * 查询账户的特定状态订单
     */
    Page<TradeOrder> findByAccountIdAndOrderStatus(String accountId, OrderStatus status, Pageable pageable);

    /**
     * 查询产品的所有订单
     */
    Page<TradeOrder> findByProductId(String productId, Pageable pageable);

    /**
     * 查询特定时间范围内的订单
     */
    List<TradeOrder> findByTradeTimeBetween(LocalDateTime startTime, LocalDateTime endTime);

    /**
     * 查询待处理的订单
     */
    List<TradeOrder> findByOrderStatusOrderByTradeTimeAsc(OrderStatus status);

    /**
     * 统计账户的订单数量
     */
    long countByAccountIdAndOrderStatus(String accountId, OrderStatus status);

    /**
     * 查询账户在指定时间范围内的订单
     */
    @Query("SELECT t FROM TradeOrder t WHERE t.accountId = :accountId " +
           "AND t.tradeTime BETWEEN :startTime AND :endTime " +
           "ORDER BY t.tradeTime DESC")
    List<TradeOrder> findAccountOrders(@Param("accountId") String accountId,
                                      @Param("startTime") LocalDateTime startTime,
                                      @Param("endTime") LocalDateTime endTime);

    /**
     * 统计产品的交易量
     */
    @Query("SELECT t.productId, COUNT(t), SUM(t.totalAmount) FROM TradeOrder t " +
           "WHERE t.orderStatus = 'SETTLED' AND t.orderType = :orderType " +
           "AND t.tradeTime BETWEEN :startTime AND :endTime " +
           "GROUP BY t.productId")
    List<Object[]> getProductTradingStats(@Param("orderType") OrderType orderType,
                                         @Param("startTime") LocalDateTime startTime,
                                         @Param("endTime") LocalDateTime endTime);

    /**
     * 查询需要风控检查的订单
     */
    @Query("SELECT t FROM TradeOrder t WHERE t.orderStatus = 'PENDING' " +
           "AND t.riskScore IS NULL ORDER BY t.tradeTime ASC")
    List<TradeOrder> findOrdersNeedingRiskCheck(Pageable pageable);

    /**
     * 查询长时间未完成的订单
     */
    @Query("SELECT t FROM TradeOrder t WHERE t.orderStatus IN ('PENDING', 'PROCESSING', 'RISK_CHECKING') " +
           "AND t.tradeTime < :cutoffTime")
    List<TradeOrder> findStaleOrders(@Param("cutoffTime") LocalDateTime cutoffTime);
}