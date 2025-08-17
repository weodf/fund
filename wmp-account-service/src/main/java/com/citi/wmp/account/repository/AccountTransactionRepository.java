package com.citi.wmp.account.repository;

import com.citi.wmp.account.entity.AccountTransaction;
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
 * 账户交易记录数据访问接口
 *
 * @author Wealth Management Platform Team
 */
@Repository
public interface AccountTransactionRepository extends JpaRepository<AccountTransaction, Long>, JpaSpecificationExecutor<AccountTransaction> {

    /**
     * 根据交易流水号查找交易
     */
    Optional<AccountTransaction> findByTransactionNo(String transactionNo);

    /**
     * 检查交易流水号是否存在
     */
    boolean existsByTransactionNo(String transactionNo);

    /**
     * 根据账户ID查找交易记录
     */
    List<AccountTransaction> findByAccountIdOrderByTransactionDateDesc(Long accountId);

    /**
     * 根据账户ID分页查找交易记录
     */
    Page<AccountTransaction> findByAccountId(Long accountId, Pageable pageable);

    /**
     * 根据账户ID和交易类型查找交易记录
     */
    List<AccountTransaction> findByAccountIdAndTransactionType(Long accountId, AccountTransaction.TransactionType transactionType);

    /**
     * 根据账户ID和状态查找交易记录
     */
    List<AccountTransaction> findByAccountIdAndStatus(Long accountId, AccountTransaction.TransactionStatus status);

    /**
     * 根据订单ID查找交易记录
     */
    List<AccountTransaction> findByOrderId(Long orderId);

    /**
     * 根据产品ID查找交易记录
     */
    List<AccountTransaction> findByProductId(Long productId);

    /**
     * 根据产品代码查找交易记录
     */
    List<AccountTransaction> findByProductCode(String productCode);

    /**
     * 查找指定时间范围内的交易记录
     */
    List<AccountTransaction> findByAccountIdAndTransactionDateBetween(Long accountId, LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 查找指定时间范围内的交易记录（分页）
     */
    Page<AccountTransaction> findByAccountIdAndTransactionDateBetween(Long accountId, LocalDateTime startDate, LocalDateTime endDate, Pageable pageable);

    /**
     * 查找金额大于指定值的交易记录
     */
    List<AccountTransaction> findByAccountIdAndAmountGreaterThan(Long accountId, BigDecimal amount);

    /**
     * 查找金额在指定范围内的交易记录
     */
    List<AccountTransaction> findByAccountIdAndAmountBetween(Long accountId, BigDecimal minAmount, BigDecimal maxAmount);

    /**
     * 统计账户交易数量
     */
    long countByAccountId(Long accountId);

    /**
     * 统计指定状态的交易数量
     */
    long countByAccountIdAndStatus(Long accountId, AccountTransaction.TransactionStatus status);

    /**
     * 统计指定类型的交易数量
     */
    long countByAccountIdAndTransactionType(Long accountId, AccountTransaction.TransactionType transactionType);

    /**
     * 计算账户总流入金额
     */
    @Query("SELECT COALESCE(SUM(t.netAmount), 0) FROM AccountTransaction t " +
           "WHERE t.accountId = :accountId AND t.status = 'SUCCESS' AND t.netAmount > 0")
    BigDecimal calculateTotalInflowByAccountId(@Param("accountId") Long accountId);

    /**
     * 计算账户总流出金额
     */
    @Query("SELECT COALESCE(SUM(ABS(t.netAmount)), 0) FROM AccountTransaction t " +
           "WHERE t.accountId = :accountId AND t.status = 'SUCCESS' AND t.netAmount < 0")
    BigDecimal calculateTotalOutflowByAccountId(@Param("accountId") Long accountId);

    /**
     * 计算指定时间范围内的交易金额
     */
    @Query("SELECT COALESCE(SUM(t.netAmount), 0) FROM AccountTransaction t " +
           "WHERE t.accountId = :accountId AND t.status = 'SUCCESS' AND " +
           "t.transactionDate BETWEEN :startDate AND :endDate")
    BigDecimal calculateTransactionAmountInPeriod(@Param("accountId") Long accountId,
                                                 @Param("startDate") LocalDateTime startDate,
                                                 @Param("endDate") LocalDateTime endDate);

    /**
     * 计算指定类型的交易总金额
     */
    @Query("SELECT COALESCE(SUM(t.netAmount), 0) FROM AccountTransaction t " +
           "WHERE t.accountId = :accountId AND t.transactionType = :transactionType AND t.status = 'SUCCESS'")
    BigDecimal calculateTransactionAmountByType(@Param("accountId") Long accountId,
                                               @Param("transactionType") AccountTransaction.TransactionType transactionType);

    /**
     * 计算总手续费
     */
    @Query("SELECT COALESCE(SUM(t.fee), 0) FROM AccountTransaction t " +
           "WHERE t.accountId = :accountId AND t.status = 'SUCCESS'")
    BigDecimal calculateTotalFeeByAccountId(@Param("accountId") Long accountId);

    /**
     * 查找最近的交易记录
     */
    @Query("SELECT t FROM AccountTransaction t WHERE t.accountId = :accountId " +
           "ORDER BY t.transactionDate DESC")
    List<AccountTransaction> findRecentTransactions(@Param("accountId") Long accountId, Pageable pageable);

    /**
     * 查找最后一笔成功的交易
     */
    @Query("SELECT t FROM AccountTransaction t WHERE t.accountId = :accountId AND t.status = 'SUCCESS' " +
           "ORDER BY t.transactionDate DESC")
    Optional<AccountTransaction> findLastSuccessfulTransaction(@Param("accountId") Long accountId, Pageable pageable);

    /**
     * 查找待处理的交易
     */
    List<AccountTransaction> findByStatusOrderByCreatedAtAsc(AccountTransaction.TransactionStatus status);

    /**
     * 查找超时的待处理交易
     */
    @Query("SELECT t FROM AccountTransaction t WHERE t.status IN ('PENDING', 'PROCESSING') " +
           "AND t.createdAt < :cutoffTime")
    List<AccountTransaction> findTimeoutTransactions(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * 更新交易状态
     */
    @Modifying
    @Query("UPDATE AccountTransaction t SET t.status = :status WHERE t.id = :transactionId")
    int updateTransactionStatus(@Param("transactionId") Long transactionId,
                               @Param("status") AccountTransaction.TransactionStatus status);

    /**
     * 批量更新交易状态
     */
    @Modifying
    @Query("UPDATE AccountTransaction t SET t.status = :newStatus WHERE t.status = :oldStatus")
    int batchUpdateTransactionStatus(@Param("oldStatus") AccountTransaction.TransactionStatus oldStatus,
                                    @Param("newStatus") AccountTransaction.TransactionStatus newStatus);

    /**
     * 更新结算日期
     */
    @Modifying
    @Query("UPDATE AccountTransaction t SET t.settlementDate = :settlementDate WHERE t.id = :transactionId")
    int updateSettlementDate(@Param("transactionId") Long transactionId,
                            @Param("settlementDate") LocalDateTime settlementDate);

    /**
     * 按交易类型分组统计
     */
    @Query("SELECT t.transactionType, COUNT(t), COALESCE(SUM(t.netAmount), 0) " +
           "FROM AccountTransaction t WHERE t.accountId = :accountId AND t.status = 'SUCCESS' " +
           "GROUP BY t.transactionType")
    List<Object[]> getTransactionStatsByType(@Param("accountId") Long accountId);

    /**
     * 按月份分组统计交易
     */
    @Query("SELECT YEAR(t.transactionDate), MONTH(t.transactionDate), COUNT(t), COALESCE(SUM(t.netAmount), 0) " +
           "FROM AccountTransaction t WHERE t.accountId = :accountId AND t.status = 'SUCCESS' " +
           "GROUP BY YEAR(t.transactionDate), MONTH(t.transactionDate) " +
           "ORDER BY YEAR(t.transactionDate) DESC, MONTH(t.transactionDate) DESC")
    List<Object[]> getMonthlyTransactionStats(@Param("accountId") Long accountId);

    /**
     * 按渠道分组统计交易
     */
    @Query("SELECT t.channel, COUNT(t), COALESCE(SUM(t.netAmount), 0) " +
           "FROM AccountTransaction t WHERE t.accountId = :accountId AND t.status = 'SUCCESS' " +
           "GROUP BY t.channel")
    List<Object[]> getTransactionStatsByChannel(@Param("accountId") Long accountId);

    /**
     * 查找大额交易
     */
    @Query("SELECT t FROM AccountTransaction t WHERE ABS(t.netAmount) > :threshold " +
           "AND t.status = 'SUCCESS' ORDER BY t.transactionDate DESC")
    List<AccountTransaction> findLargeTransactions(@Param("threshold") BigDecimal threshold, Pageable pageable);

    /**
     * 查找异常交易（失败次数较多的交易）
     */
    @Query("SELECT t.accountId, COUNT(t) as failCount FROM AccountTransaction t " +
           "WHERE t.status = 'FAILED' AND t.transactionDate > :startDate " +
           "GROUP BY t.accountId HAVING COUNT(t) > :threshold")
    List<Object[]> findAccountsWithFrequentFailures(@Param("startDate") LocalDateTime startDate,
                                                   @Param("threshold") Long threshold);

    /**
     * 查找关联交易
     */
    List<AccountTransaction> findByRelatedTransactionId(Long relatedTransactionId);

    /**
     * 删除指定时间之前的交易记录
     */
    @Modifying
    @Query("DELETE FROM AccountTransaction t WHERE t.transactionDate < :cutoffDate")
    int deleteOldTransactions(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * 查找需要归档的交易记录
     */
    @Query("SELECT t FROM AccountTransaction t WHERE t.transactionDate < :cutoffDate AND t.status IN ('SUCCESS', 'FAILED', 'CANCELLED')")
    List<AccountTransaction> findTransactionsToArchive(@Param("cutoffDate") LocalDateTime cutoffDate, Pageable pageable);
}