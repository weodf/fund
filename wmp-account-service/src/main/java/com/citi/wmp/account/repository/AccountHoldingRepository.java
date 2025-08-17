package com.citi.wmp.account.repository;

import com.citi.wmp.account.entity.AccountHolding;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 账户持仓数据访问接口
 *
 * @author Wealth Management Platform Team
 */
@Repository
public interface AccountHoldingRepository extends JpaRepository<AccountHolding, Long>, JpaSpecificationExecutor<AccountHolding> {

    /**
     * 根据账户ID查找持仓列表
     */
    List<AccountHolding> findByAccountIdOrderByPurchaseDateDesc(Long accountId);

    /**
     * 根据账户ID分页查找持仓
     */
    Page<AccountHolding> findByAccountId(Long accountId, Pageable pageable);

    /**
     * 根据账户ID和产品ID查找持仓
     */
    Optional<AccountHolding> findByAccountIdAndProductId(Long accountId, Long productId);

    /**
     * 根据账户ID和产品代码查找持仓
     */
    Optional<AccountHolding> findByAccountIdAndProductCode(Long accountId, String productCode);

    /**
     * 根据产品ID查找所有持仓
     */
    List<AccountHolding> findByProductId(Long productId);

    /**
     * 根据产品代码查找所有持仓
     */
    List<AccountHolding> findByProductCode(String productCode);

    /**
     * 根据账户ID和状态查找持仓
     */
    List<AccountHolding> findByAccountIdAndStatus(Long accountId, AccountHolding.HoldingStatus status);

    /**
     * 查找活跃持仓
     */
    List<AccountHolding> findByAccountIdAndStatusIn(Long accountId, List<AccountHolding.HoldingStatus> statuses);

    /**
     * 统计账户持仓数量
     */
    long countByAccountId(Long accountId);

    /**
     * 统计产品持仓数量
     */
    long countByProductId(Long productId);

    /**
     * 统计活跃持仓数量
     */
    long countByAccountIdAndStatus(Long accountId, AccountHolding.HoldingStatus status);

    /**
     * 计算账户总市值
     */
    @Query("SELECT COALESCE(SUM(h.marketValue), 0) FROM AccountHolding h WHERE h.accountId = :accountId AND h.status = 'ACTIVE'")
    BigDecimal calculateTotalMarketValueByAccountId(@Param("accountId") Long accountId);

    /**
     * 计算账户总成本
     */
    @Query("SELECT COALESCE(SUM(h.costAmount), 0) FROM AccountHolding h WHERE h.accountId = :accountId AND h.status = 'ACTIVE'")
    BigDecimal calculateTotalCostByAccountId(@Param("accountId") Long accountId);

    /**
     * 计算账户总盈亏
     */
    @Query("SELECT COALESCE(SUM(h.unrealizedPnl), 0) + COALESCE(SUM(h.realizedPnl), 0) " +
           "FROM AccountHolding h WHERE h.accountId = :accountId")
    BigDecimal calculateTotalPnlByAccountId(@Param("accountId") Long accountId);

    /**
     * 更新持仓价格和市值
     */
    @Modifying
    @Query("UPDATE AccountHolding h SET h.currentPrice = :currentPrice, " +
           "h.marketValue = h.quantity * :currentPrice, " +
           "h.unrealizedPnl = (h.quantity * :currentPrice) - h.costAmount, " +
           "h.lastPriceUpdate = :updateTime " +
           "WHERE h.productId = :productId AND h.status = 'ACTIVE'")
    int updateHoldingPrice(@Param("productId") Long productId,
                          @Param("currentPrice") BigDecimal currentPrice,
                          @Param("updateTime") LocalDateTime updateTime);

    /**
     * 更新持仓数量
     */
    @Modifying
    @Query("UPDATE AccountHolding h SET h.quantity = :quantity, " +
           "h.availableQuantity = :availableQuantity, " +
           "h.frozenQuantity = :frozenQuantity " +
           "WHERE h.id = :holdingId")
    int updateHoldingQuantity(@Param("holdingId") Long holdingId,
                             @Param("quantity") BigDecimal quantity,
                             @Param("availableQuantity") BigDecimal availableQuantity,
                             @Param("frozenQuantity") BigDecimal frozenQuantity);

    /**
     * 冻结持仓数量
     */
    @Modifying
    @Query("UPDATE AccountHolding h SET h.availableQuantity = h.availableQuantity - :quantity, " +
           "h.frozenQuantity = h.frozenQuantity + :quantity " +
           "WHERE h.id = :holdingId AND h.availableQuantity >= :quantity")
    int freezeHoldingQuantity(@Param("holdingId") Long holdingId, @Param("quantity") BigDecimal quantity);

    /**
     * 解冻持仓数量
     */
    @Modifying
    @Query("UPDATE AccountHolding h SET h.availableQuantity = h.availableQuantity + :quantity, " +
           "h.frozenQuantity = h.frozenQuantity - :quantity " +
           "WHERE h.id = :holdingId AND h.frozenQuantity >= :quantity")
    int unfreezeHoldingQuantity(@Param("holdingId") Long holdingId, @Param("quantity") BigDecimal quantity);

    /**
     * 查找盈利最多的持仓
     */
    @Query("SELECT h FROM AccountHolding h WHERE h.accountId = :accountId AND h.status = 'ACTIVE' " +
           "ORDER BY (h.unrealizedPnl + h.realizedPnl) DESC")
    List<AccountHolding> findTopProfitableHoldings(@Param("accountId") Long accountId, Pageable pageable);

    /**
     * 查找亏损最多的持仓
     */
    @Query("SELECT h FROM AccountHolding h WHERE h.accountId = :accountId AND h.status = 'ACTIVE' " +
           "ORDER BY (h.unrealizedPnl + h.realizedPnl) ASC")
    List<AccountHolding> findTopLossHoldings(@Param("accountId") Long accountId, Pageable pageable);

    /**
     * 查找指定时间范围内购买的持仓
     */
    List<AccountHolding> findByAccountIdAndPurchaseDateBetween(Long accountId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 查找市值超过指定金额的持仓
     */
    List<AccountHolding> findByAccountIdAndMarketValueGreaterThan(Long accountId, BigDecimal amount);

    /**
     * 查找长期未更新价格的持仓
     */
    @Query("SELECT h FROM AccountHolding h WHERE h.status = 'ACTIVE' AND " +
           "(h.lastPriceUpdate < :cutoffDate OR h.lastPriceUpdate IS NULL)")
    List<AccountHolding> findStaleHoldings(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * 按产品分组统计持仓
     */
    @Query("SELECT h.productCode, h.productName, COUNT(h), COALESCE(SUM(h.quantity), 0), COALESCE(SUM(h.marketValue), 0) " +
           "FROM AccountHolding h WHERE h.status = 'ACTIVE' GROUP BY h.productCode, h.productName")
    List<Object[]> getHoldingStatsByProduct();

    /**
     * 按账户分组统计持仓
     */
    @Query("SELECT h.accountId, COUNT(h), COALESCE(SUM(h.marketValue), 0), COALESCE(SUM(h.unrealizedPnl + h.realizedPnl), 0) " +
           "FROM AccountHolding h WHERE h.status = 'ACTIVE' GROUP BY h.accountId")
    List<Object[]> getHoldingStatsByAccount();

    /**
     * 查找零持仓记录
     */
    @Query("SELECT h FROM AccountHolding h WHERE h.quantity = 0 AND h.availableQuantity = 0 AND h.frozenQuantity = 0")
    List<AccountHolding> findZeroHoldings();

    /**
     * 删除零持仓记录
     */
    @Modifying
    @Query("DELETE FROM AccountHolding h WHERE h.quantity = 0 AND h.availableQuantity = 0 AND h.frozenQuantity = 0")
    int deleteZeroHoldings();

    /**
     * 更新已实现盈亏
     */
    @Modifying
    @Query("UPDATE AccountHolding h SET h.realizedPnl = h.realizedPnl + :pnl WHERE h.id = :holdingId")
    int updateRealizedPnl(@Param("holdingId") Long holdingId, @Param("pnl") BigDecimal pnl);

    /**
     * 批量更新持仓状态
     */
    @Modifying
    @Query("UPDATE AccountHolding h SET h.status = :newStatus WHERE h.status = :oldStatus")
    int batchUpdateHoldingStatus(@Param("oldStatus") AccountHolding.HoldingStatus oldStatus,
                                @Param("newStatus") AccountHolding.HoldingStatus newStatus);

    /**
     * 查找需要重新计算的持仓（价格已更新但市值未更新）
     */
    @Query("SELECT h FROM AccountHolding h WHERE h.status = 'ACTIVE' AND h.currentPrice IS NOT NULL AND " +
           "(h.marketValue IS NULL OR h.marketValue != h.quantity * h.currentPrice)")
    List<AccountHolding> findHoldingsNeedRecalculation();
}