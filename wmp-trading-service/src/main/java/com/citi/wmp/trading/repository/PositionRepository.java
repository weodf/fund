package com.citi.wmp.trading.repository;

import com.citi.wmp.trading.model.Position;
import com.citi.wmp.trading.model.Position.PositionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import jakarta.persistence.LockModeType;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 持仓数据访问层
 */
@Repository
public interface PositionRepository extends JpaRepository<Position, String>,
        JpaSpecificationExecutor<Position> {

    /**
     * 查询账户的所有持仓
     */
    Page<Position> findByAccountId(String accountId, Pageable pageable);

    /**
     * 查询账户的特定状态持仓
     */
    List<Position> findByAccountIdAndStatus(String accountId, PositionStatus status);

    /**
     * 查询产品的所有持仓
     */
    Page<Position> findByProductId(String productId, Pageable pageable);

    /**
     * 查询账户的特定产品持仓（带悲观锁）
     */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    Optional<Position> findByAccountIdAndProductId(String accountId, String productId);

    /**
     * 查询大于指定市值的持仓
     */
    List<Position> findByMarketValueGreaterThan(BigDecimal threshold);

    /**
     * 查询需要更新估值的持仓
     */
    @Query("SELECT p FROM Position p WHERE p.status = 'ACTIVE' " +
           "AND (p.lastValuationTime IS NULL OR p.lastValuationTime < :cutoffTime)")
    List<Position> findPositionsNeedingValuation(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * 统计账户的总持仓市值
     */
    @Query("SELECT SUM(p.marketValue) FROM Position p WHERE p.accountId = :accountId " +
           "AND p.status = 'ACTIVE'")
    BigDecimal calculateAccountTotalValue(@Param("accountId") String accountId);

    /**
     * 查询高风险持仓
     */
    @Query("SELECT p FROM Position p WHERE p.riskScore >= :minRiskScore " +
           "AND p.status = 'ACTIVE'")
    List<Position> findHighRiskPositions(@Param("minRiskScore") Integer minRiskScore);

    /**
     * 查询产品的总持仓量
     */
    @Query("SELECT SUM(p.quantity) FROM Position p WHERE p.productId = :productId " +
           "AND p.status = 'ACTIVE'")
    BigDecimal getProductTotalHoldings(@Param("productId") String productId);

    /**
     * 查询需要结算的持仓
     */
    List<Position> findByStatusAndLastTradeTimeBefore(
            PositionStatus status,
            LocalDateTime cutoffTime);

    /**
     * 统计产品持仓分布
     */
    @Query("SELECT p.productId, COUNT(p), SUM(p.quantity), SUM(p.marketValue) " +
           "FROM Position p WHERE p.status = 'ACTIVE' GROUP BY p.productId")
    List<Object[]> getProductHoldingStats();
}