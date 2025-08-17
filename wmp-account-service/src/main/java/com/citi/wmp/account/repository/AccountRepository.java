package com.citi.wmp.account.repository;

import com.citi.wmp.account.entity.Account;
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
 * 账户数据访问接口
 *
 * @author Wealth Management Platform Team
 */
@Repository
public interface AccountRepository extends JpaRepository<Account, Long>, JpaSpecificationExecutor<Account> {

    /**
     * 根据账户编号查找账户
     */
    Optional<Account> findByAccountNumber(String accountNumber);

    /**
     * 检查账户编号是否存在
     */
    boolean existsByAccountNumber(String accountNumber);

    /**
     * 根据用户ID查找账户列表
     */
    List<Account> findByUserIdOrderByCreatedAtDesc(Long userId);

    /**
     * 根据用户ID分页查找账户
     */
    Page<Account> findByUserId(Long userId, Pageable pageable);

    /**
     * 根据用户ID和账户类型查找账户
     */
    List<Account> findByUserIdAndAccountType(Long userId, Account.AccountType accountType);

    /**
     * 根据用户ID和状态查找账户
     */
    List<Account> findByUserIdAndStatus(Long userId, Account.AccountStatus status);

    /**
     * 根据用户ID查找默认账户
     */
    Optional<Account> findByUserIdAndIsDefaultTrue(Long userId);

    /**
     * 根据账户类型查找账户
     */
    Page<Account> findByAccountType(Account.AccountType accountType, Pageable pageable);

    /**
     * 根据状态查找账户
     */
    Page<Account> findByStatus(Account.AccountStatus status, Pageable pageable);

    /**
     * 根据风险等级查找账户
     */
    List<Account> findByRiskLevel(Account.RiskLevel riskLevel);

    /**
     * 查找指定时间范围内开户的账户
     */
    List<Account> findByOpenedAtBetween(LocalDateTime startDate, LocalDateTime endDate);

    /**
     * 查找余额大于指定金额的账户
     */
    List<Account> findByBalanceGreaterThan(BigDecimal amount);

    /**
     * 查找余额在指定范围内的账户
     */
    List<Account> findByBalanceBetween(BigDecimal minAmount, BigDecimal maxAmount);

    /**
     * 查找长期未交易的账户
     */
    @Query("SELECT a FROM Account a WHERE a.lastTransactionAt < :cutoffDate OR a.lastTransactionAt IS NULL")
    List<Account> findInactiveAccounts(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * 统计用户账户数量
     */
    long countByUserId(Long userId);

    /**
     * 统计指定状态的账户数量
     */
    long countByStatus(Account.AccountStatus status);

    /**
     * 统计指定账户类型的数量
     */
    long countByAccountType(Account.AccountType accountType);

    /**
     * 计算用户总资产
     */
    @Query("SELECT COALESCE(SUM(a.balance), 0) FROM Account a WHERE a.userId = :userId AND a.status = 'ACTIVE'")
    BigDecimal calculateTotalAssetsByUserId(@Param("userId") Long userId);

    /**
     * 计算指定币种的总资产
     */
    @Query("SELECT COALESCE(SUM(a.balance), 0) FROM Account a WHERE a.currency = :currency AND a.status = 'ACTIVE'")
    BigDecimal calculateTotalAssetsByCurrency(@Param("currency") String currency);

    /**
     * 更新账户余额
     */
    @Modifying
    @Query("UPDATE Account a SET a.balance = :balance, a.availableBalance = :availableBalance, " +
           "a.frozenAmount = :frozenAmount, a.lastTransactionAt = :lastTransactionAt " +
           "WHERE a.id = :accountId")
    int updateAccountBalance(@Param("accountId") Long accountId,
                           @Param("balance") BigDecimal balance,
                           @Param("availableBalance") BigDecimal availableBalance,
                           @Param("frozenAmount") BigDecimal frozenAmount,
                           @Param("lastTransactionAt") LocalDateTime lastTransactionAt);

    /**
     * 更新账户状态
     */
    @Modifying
    @Query("UPDATE Account a SET a.status = :status WHERE a.id = :accountId")
    int updateAccountStatus(@Param("accountId") Long accountId, @Param("status") Account.AccountStatus status);

    /**
     * 批量更新账户状态
     */
    @Modifying
    @Query("UPDATE Account a SET a.status = :newStatus WHERE a.status = :oldStatus")
    int batchUpdateAccountStatus(@Param("oldStatus") Account.AccountStatus oldStatus,
                               @Param("newStatus") Account.AccountStatus newStatus);

    /**
     * 冻结指定金额
     */
    @Modifying
    @Query("UPDATE Account a SET a.availableBalance = a.availableBalance - :amount, " +
           "a.frozenAmount = a.frozenAmount + :amount " +
           "WHERE a.id = :accountId AND a.availableBalance >= :amount")
    int freezeAmount(@Param("accountId") Long accountId, @Param("amount") BigDecimal amount);

    /**
     * 解冻指定金额
     */
    @Modifying
    @Query("UPDATE Account a SET a.availableBalance = a.availableBalance + :amount, " +
           "a.frozenAmount = a.frozenAmount - :amount " +
           "WHERE a.id = :accountId AND a.frozenAmount >= :amount")
    int unfreezeAmount(@Param("accountId") Long accountId, @Param("amount") BigDecimal amount);

    /**
     * 查找需要关闭的账户（余额为0且长期未使用）
     */
    @Query("SELECT a FROM Account a WHERE a.balance = 0 AND a.availableBalance = 0 AND " +
           "a.frozenAmount = 0 AND a.status = 'INACTIVE' AND " +
           "(a.lastTransactionAt < :cutoffDate OR a.lastTransactionAt IS NULL)")
    List<Account> findAccountsToClose(@Param("cutoffDate") LocalDateTime cutoffDate);

    /**
     * 查找高风险账户（余额超过阈值的激进型账户）
     */
    @Query("SELECT a FROM Account a WHERE a.riskLevel = 'SPECULATIVE' AND a.balance > :threshold")
    List<Account> findHighRiskAccounts(@Param("threshold") BigDecimal threshold);

    /**
     * 按币种分组统计账户数量和总资产
     */
    @Query("SELECT a.currency, COUNT(a), COALESCE(SUM(a.balance), 0) " +
           "FROM Account a WHERE a.status = 'ACTIVE' GROUP BY a.currency")
    List<Object[]> getAccountStatsByCurrency();

    /**
     * 按账户类型分组统计
     */
    @Query("SELECT a.accountType, COUNT(a), COALESCE(SUM(a.balance), 0) " +
           "FROM Account a WHERE a.status = 'ACTIVE' GROUP BY a.accountType")
    List<Object[]> getAccountStatsByType();

    /**
     * 按风险等级分组统计
     */
    @Query("SELECT a.riskLevel, COUNT(a), COALESCE(SUM(a.balance), 0) " +
           "FROM Account a WHERE a.status = 'ACTIVE' GROUP BY a.riskLevel")
    List<Object[]> getAccountStatsByRiskLevel();

    /**
     * 查找资产排名前N的账户
     */
    @Query("SELECT a FROM Account a WHERE a.status = 'ACTIVE' ORDER BY a.balance DESC")
    List<Account> findTopAccountsByBalance(Pageable pageable);

    /**
     * 清除用户的默认账户标记
     */
    @Modifying
    @Query("UPDATE Account a SET a.isDefault = false WHERE a.userId = :userId")
    int clearDefaultAccountFlag(@Param("userId") Long userId);

    /**
     * 设置默认账户
     */
    @Modifying
    @Query("UPDATE Account a SET a.isDefault = :isDefault WHERE a.id = :accountId")
    int setDefaultAccount(@Param("accountId") Long accountId, @Param("isDefault") Boolean isDefault);
}