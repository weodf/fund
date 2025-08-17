package com.citi.wmp.account.service;

import com.citi.wmp.account.dto.AccountDTO;
import com.citi.wmp.account.entity.Account;
import com.citi.wmp.account.request.AccountQueryRequest;
import com.citi.wmp.account.request.CreateAccountRequest;
import com.citi.wmp.account.request.UpdateAccountRequest;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;

/**
 * 账户服务接口
 *
 * @author Wealth Management Platform Team
 */
public interface AccountService {

    /**
     * 创建账户
     *
     * @param request 创建账户请求
     * @return 账户DTO
     */
    AccountDTO createAccount(CreateAccountRequest request);

    /**
     * 根据ID获取账户
     *
     * @param accountId 账户ID
     * @return 账户DTO
     */
    Optional<AccountDTO> getAccountById(Long accountId);

    /**
     * 根据账户编号获取账户
     *
     * @param accountNumber 账户编号
     * @return 账户DTO
     */
    Optional<AccountDTO> getAccountByNumber(String accountNumber);

    /**
     * 根据用户ID获取账户列表
     *
     * @param userId 用户ID
     * @return 账户DTO列表
     */
    List<AccountDTO> getAccountsByUserId(Long userId);

    /**
     * 获取用户的默认账户
     *
     * @param userId 用户ID
     * @return 默认账户DTO
     */
    Optional<AccountDTO> getDefaultAccount(Long userId);

    /**
     * 分页查询账户
     *
     * @param request 查询请求
     * @return 分页结果
     */
    Page<AccountDTO> queryAccounts(AccountQueryRequest request);

    /**
     * 更新账户信息
     *
     * @param accountId 账户ID
     * @param request   更新请求
     * @return 更新后的账户DTO
     */
    AccountDTO updateAccount(Long accountId, UpdateAccountRequest request);

    /**
     * 更新账户状态
     *
     * @param accountId 账户ID
     * @param status    新状态
     * @param reason    变更原因
     * @return 更新后的账户DTO
     */
    AccountDTO updateAccountStatus(Long accountId, Account.AccountStatus status, String reason);

    /**
     * 设置默认账户
     *
     * @param userId    用户ID
     * @param accountId 账户ID
     * @return 设置后的账户DTO
     */
    AccountDTO setDefaultAccount(Long userId, Long accountId);

    /**
     * 冻结账户
     *
     * @param accountId 账户ID
     * @param reason    冻结原因
     * @return 冻结后的账户DTO
     */
    AccountDTO freezeAccount(Long accountId, String reason);

    /**
     * 解冻账户
     *
     * @param accountId 账户ID
     * @param reason    解冻原因
     * @return 解冻后的账户DTO
     */
    AccountDTO unfreezeAccount(Long accountId, String reason);

    /**
     * 关闭账户
     *
     * @param accountId 账户ID
     * @param reason    关闭原因
     * @return 关闭后的账户DTO
     */
    AccountDTO closeAccount(Long accountId, String reason);

    /**
     * 更新账户余额
     *
     * @param accountId 账户ID
     * @param amount    变更金额（正数为增加，负数为减少）
     * @param reason    变更原因
     * @return 更新后的账户DTO
     */
    AccountDTO updateBalance(Long accountId, BigDecimal amount, String reason);

    /**
     * 冻结资金
     *
     * @param accountId 账户ID
     * @param amount    冻结金额
     * @param reason    冻结原因
     * @return 更新后的账户DTO
     */
    AccountDTO freezeAmount(Long accountId, BigDecimal amount, String reason);

    /**
     * 解冻资金
     *
     * @param accountId 账户ID
     * @param amount    解冻金额
     * @param reason    解冻原因
     * @return 更新后的账户DTO
     */
    AccountDTO unfreezeAmount(Long accountId, BigDecimal amount, String reason);

    /**
     * 检查账户余额是否充足
     *
     * @param accountId 账户ID
     * @param amount    所需金额
     * @return 是否充足
     */
    boolean checkSufficientBalance(Long accountId, BigDecimal amount);

    /**
     * 检查账户是否可用
     *
     * @param accountId 账户ID
     * @return 是否可用
     */
    boolean isAccountAvailable(Long accountId);

    /**
     * 获取账户总资产
     *
     * @param accountId 账户ID
     * @return 总资产
     */
    BigDecimal getTotalAssets(Long accountId);

    /**
     * 获取用户总资产
     *
     * @param userId 用户ID
     * @return 总资产
     */
    BigDecimal getUserTotalAssets(Long userId);

    /**
     * 获取账户统计信息
     *
     * @param accountId 账户ID
     * @return 统计信息
     */
    AccountDTO.AccountStats getAccountStats(Long accountId);

    /**
     * 获取用户账户统计信息
     *
     * @param userId 用户ID
     * @return 统计信息
     */
    AccountDTO.AccountStats getUserAccountStats(Long userId);

    /**
     * 获取账户资产分布
     *
     * @param accountId 账户ID
     * @return 资产分布
     */
    List<AccountDTO.AssetDistribution> getAssetDistribution(Long accountId);

    /**
     * 批量更新账户状态
     *
     * @param accountIds 账户ID列表
     * @param status     新状态
     * @param reason     变更原因
     * @return 更新数量
     */
    int batchUpdateAccountStatus(List<Long> accountIds, Account.AccountStatus status, String reason);

    /**
     * 查找不活跃账户
     *
     * @param days 天数阈值
     * @return 不活跃账户列表
     */
    List<AccountDTO> findInactiveAccounts(int days);

    /**
     * 查找高风险账户
     *
     * @return 高风险账户列表
     */
    List<AccountDTO> findHighRiskAccounts();

    /**
     * 查找零余额账户
     *
     * @return 零余额账户列表
     */
    List<AccountDTO> findZeroBalanceAccounts();

    /**
     * 查找大额账户
     *
     * @param threshold 金额阈值
     * @return 大额账户列表
     */
    List<AccountDTO> findLargeBalanceAccounts(BigDecimal threshold);

    /**
     * 验证账户操作权限
     *
     * @param accountId 账户ID
     * @param userId    用户ID
     * @param operation 操作类型
     * @return 是否有权限
     */
    boolean validateAccountPermission(Long accountId, Long userId, String operation);

    /**
     * 生成账户编号
     *
     * @param accountType 账户类型
     * @return 账户编号
     */
    String generateAccountNumber(Account.AccountType accountType);

    /**
     * 同步账户数据
     *
     * @param accountId 账户ID
     * @return 同步后的账户DTO
     */
    AccountDTO syncAccountData(Long accountId);

    /**
     * 计算账户风险评分
     *
     * @param accountId 账户ID
     * @return 风险评分
     */
    int calculateRiskScore(Long accountId);

    /**
     * 获取账户操作历史
     *
     * @param accountId 账户ID
     * @param limit     限制数量
     * @return 操作历史列表
     */
    List<String> getAccountOperationHistory(Long accountId, int limit);

    /**
     * 导出账户数据
     *
     * @param request 查询请求
     * @return 导出数据
     */
    byte[] exportAccountData(AccountQueryRequest request);

    /**
     * 删除账户（软删除）
     *
     * @param accountId 账户ID
     * @param reason    删除原因
     * @return 是否成功
     */
    boolean deleteAccount(Long accountId, String reason);

    /**
     * 恢复已删除的账户
     *
     * @param accountId 账户ID
     * @param reason    恢复原因
     * @return 恢复后的账户DTO
     */
    AccountDTO restoreAccount(Long accountId, String reason);
}