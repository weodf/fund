package com.citi.wmp.account.service.impl;

import com.citi.wmp.account.dto.AccountDTO;
import com.citi.wmp.account.entity.Account;
import com.citi.wmp.account.repository.AccountRepository;
import com.citi.wmp.account.request.AccountQueryRequest;
import com.citi.wmp.account.request.CreateAccountRequest;
import com.citi.wmp.account.request.UpdateAccountRequest;
import com.citi.wmp.account.service.AccountService;
import com.citi.wmp.common.exception.BusinessException;
import com.citi.wmp.common.exception.ResourceNotFoundException;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Predicate;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.*;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Collectors;

/**
 * 账户服务实现类
 *
 * @author Wealth Management Platform Team
 */
@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private static final AtomicLong accountNumberSequence = new AtomicLong(1);

    @Override
    @Transactional
    public AccountDTO createAccount(CreateAccountRequest request) {
        System.out.println("Creating account for user: " + request.getUserId());
        
        // 验证请求
        validateCreateAccountRequest(request);
        
        // 检查用户是否已有同类型账户
        if (hasAccountOfType(request.getUserId(), request.getAccountType())) {
            throw new BusinessException("用户已存在该类型的账户");
        }
        
        // 创建账户实体
        Account account = request.toEntity();
        account.setAccountNumber(generateAccountNumber(request.getAccountType()));
        account.setOpenTime(LocalDateTime.now());
        
        // 如果是第一个账户，自动设为默认
        if (request.getIsDefault() || !hasAnyAccount(request.getUserId())) {
            account.setIsDefault(true);
        }
        
        // 保存账户
        Account savedAccount = accountRepository.save(account);
        
        System.out.println("Account created successfully: " + savedAccount.getAccountNumber());
        return convertToDTO(savedAccount);
    }

    @Override
    @Cacheable(value = "accounts", key = "#accountId")
    public Optional<AccountDTO> getAccountById(Long accountId) {
        return accountRepository.findById(accountId)
                .map(this::convertToDTO);
    }

    @Override
    @Cacheable(value = "accounts", key = "#accountNumber")
    public Optional<AccountDTO> getAccountByNumber(String accountNumber) {
        return accountRepository.findByAccountNumber(accountNumber)
                .map(this::convertToDTO);
    }

    @Override
    public List<AccountDTO> getAccountsByUserId(Long userId) {
        List<Account> accounts = accountRepository.findByUserIdAndDeletedFalseOrderByIsDefaultDescCreatedAtDesc(userId);
        return accounts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<AccountDTO> getDefaultAccount(Long userId) {
        return accountRepository.findByUserIdAndIsDefaultTrueAndDeletedFalse(userId)
                .map(this::convertToDTO);
    }

    @Override
    public Page<AccountDTO> queryAccounts(AccountQueryRequest request) {
        Specification<Account> spec = buildSpecification(request);
        Pageable pageable = buildPageable(request);
        
        Page<Account> accountPage = accountRepository.findAll(spec, pageable);
        return accountPage.map(this::convertToDTO);
    }

    @Override
    @Transactional
    @CacheEvict(value = "accounts", key = "#accountId")
    public AccountDTO updateAccount(Long accountId, UpdateAccountRequest request) {
        System.out.println("Updating account: " + accountId);
        
        Account account = getAccountEntity(accountId);
        
        // 验证更新请求
        validateUpdateAccountRequest(account, request);
        
        // 应用更新
        request.applyTo(account);
        
        // 处理默认账户设置
        if (request.getIsDefault() != null && request.getIsDefault()) {
            clearOtherDefaultAccounts(account.getUserId(), accountId);
        }
        
        Account updatedAccount = accountRepository.save(account);
        
        System.out.println("Account updated successfully: " + accountId);
        return convertToDTO(updatedAccount);
    }

    @Override
    @Transactional
    @CacheEvict(value = "accounts", key = "#accountId")
    public AccountDTO updateAccountStatus(Long accountId, Account.AccountStatus status, String reason) {
        System.out.println("Updating account status: " + accountId + " to " + status);
        
        Account account = getAccountEntity(accountId);
        
        // 验证状态变更
        validateStatusChange(account.getAccountStatus(), status);
        
        account.setAccountStatus(status);
        if (status == Account.AccountStatus.CLOSED) {
            account.setCloseTime(LocalDateTime.now());
        }
        
        Account updatedAccount = accountRepository.save(account);
        
        System.out.println("Account status updated successfully: " + accountId + " to " + status);
        return convertToDTO(updatedAccount);
    }

    @Override
    @Transactional
    @CacheEvict(value = "accounts", key = "#accountId")
    public AccountDTO setDefaultAccount(Long userId, Long accountId) {
        System.out.println("Setting default account: " + accountId + " for user: " + userId);
        
        Account account = getAccountEntity(accountId);
        
        // 验证账户归属
        if (!account.getUserId().equals(userId)) {
            throw new BusinessException("账户不属于该用户");
        }
        
        // 验证账户状态
        if (!account.isAvailable()) {
            throw new BusinessException("账户状态不可用，无法设为默认账户");
        }
        
        // 清除其他默认账户
        clearOtherDefaultAccounts(userId, accountId);
        
        // 设置为默认
        account.setIsDefault(true);
        Account updatedAccount = accountRepository.save(account);
        
        System.out.println("Default account set successfully: " + accountId);
        return convertToDTO(updatedAccount);
    }

    @Override
    @Transactional
    @CacheEvict(value = "accounts", key = "#accountId")
    public AccountDTO freezeAccount(Long accountId, String reason) {
        return updateAccountStatus(accountId, Account.AccountStatus.FROZEN, reason);
    }

    @Override
    @Transactional
    @CacheEvict(value = "accounts", key = "#accountId")
    public AccountDTO unfreezeAccount(Long accountId, String reason) {
        return updateAccountStatus(accountId, Account.AccountStatus.ACTIVE, reason);
    }

    @Override
    @Transactional
    @CacheEvict(value = "accounts", key = "#accountId")
    public AccountDTO closeAccount(Long accountId, String reason) {
        Account account = getAccountEntity(accountId);
        
        // 检查账户是否可以关闭
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessException("账户余额不为零，无法关闭");
        }
        
        if (account.getFrozenAmount().compareTo(BigDecimal.ZERO) > 0) {
            throw new BusinessException("账户有冻结资金，无法关闭");
        }
        
        return updateAccountStatus(accountId, Account.AccountStatus.CLOSED, reason);
    }

    @Override
    @Transactional
    @CacheEvict(value = "accounts", key = "#accountId")
    public AccountDTO updateBalance(Long accountId, BigDecimal amount, String reason) {
        System.out.println("Updating balance for account: " + accountId + ", amount: " + amount);
        
        Account account = getAccountEntity(accountId);
        
        // 验证账户状态
        if (!account.isAvailable()) {
            throw new BusinessException("账户状态不可用，无法更新余额");
        }
        
        // 计算新余额
        BigDecimal newBalance = account.getBalance().add(amount);
        BigDecimal newAvailableBalance = account.getAvailableBalance().add(amount);
        
        // 验证余额不能为负
        if (newBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("余额不足，无法完成操作");
        }
        
        if (newAvailableBalance.compareTo(BigDecimal.ZERO) < 0) {
            throw new BusinessException("可用余额不足，无法完成操作");
        }
        
        // 更新余额
        account.setBalance(newBalance);
        account.setAvailableBalance(newAvailableBalance);
        account.setLastTransactionTime(LocalDateTime.now());
        
        Account updatedAccount = accountRepository.save(account);
        
        System.out.println("Balance updated successfully for account: " + accountId);
        return convertToDTO(updatedAccount);
    }

    @Override
    @Transactional
    @CacheEvict(value = "accounts", key = "#accountId")
    public AccountDTO freezeAmount(Long accountId, BigDecimal amount, String reason) {
        System.out.println("Freezing amount for account: " + accountId + ", amount: " + amount);
        
        Account account = getAccountEntity(accountId);
        
        // 验证可用余额是否充足
        if (account.getAvailableBalance().compareTo(amount) < 0) {
            throw new BusinessException("可用余额不足，无法冻结");
        }
        
        // 更新冻结金额和可用余额
        account.setFrozenAmount(account.getFrozenAmount().add(amount));
        account.setAvailableBalance(account.getAvailableBalance().subtract(amount));
        
        Account updatedAccount = accountRepository.save(account);
        
        System.out.println("Amount frozen successfully for account: " + accountId);
        return convertToDTO(updatedAccount);
    }

    @Override
    @Transactional
    @CacheEvict(value = "accounts", key = "#accountId")
    public AccountDTO unfreezeAmount(Long accountId, BigDecimal amount, String reason) {
        System.out.println("Unfreezing amount for account: " + accountId + ", amount: " + amount);
        
        Account account = getAccountEntity(accountId);
        
        // 验证冻结金额是否充足
        if (account.getFrozenAmount().compareTo(amount) < 0) {
            throw new BusinessException("冻结金额不足，无法解冻");
        }
        
        // 更新冻结金额和可用余额
        account.setFrozenAmount(account.getFrozenAmount().subtract(amount));
        account.setAvailableBalance(account.getAvailableBalance().add(amount));
        
        Account updatedAccount = accountRepository.save(account);
        
        System.out.println("Amount unfrozen successfully for account: " + accountId);
        return convertToDTO(updatedAccount);
    }

    @Override
    public boolean checkSufficientBalance(Long accountId, BigDecimal amount) {
        Account account = getAccountEntity(accountId);
        return account.hasSufficientBalance(amount);
    }

    @Override
    public boolean isAccountAvailable(Long accountId) {
        Account account = getAccountEntity(accountId);
        return account.isAvailable();
    }

    @Override
    public BigDecimal getTotalAssets(Long accountId) {
        Account account = getAccountEntity(accountId);
        return account.getTotalAssets();
    }

    @Override
    public BigDecimal getUserTotalAssets(Long userId) {
        return accountRepository.calculateTotalAssetsByUserId(userId);
    }

    @Override
    public AccountDTO.AccountStats getAccountStats(Long accountId) {
        // 实现账户统计信息获取逻辑
        // 这里可以调用其他服务获取持仓、交易等信息
        AccountDTO.AccountStats stats = new AccountDTO.AccountStats();
        // TODO: 实现具体统计逻辑
        return stats;
    }

    @Override
    public AccountDTO.AccountStats getUserAccountStats(Long userId) {
        // 实现用户账户统计信息获取逻辑
        AccountDTO.AccountStats stats = new AccountDTO.AccountStats();
        // TODO: 实现具体统计逻辑
        return stats;
    }

    @Override
    public List<AccountDTO.AssetDistribution> getAssetDistribution(Long accountId) {
        // 实现资产分布获取逻辑
        // TODO: 实现具体逻辑
        return new ArrayList<>();
    }

    @Override
    @Transactional
    public int batchUpdateAccountStatus(List<Long> accountIds, Account.AccountStatus status, String reason) {
        return accountRepository.batchUpdateAccountStatus(accountIds, status);
    }

    @Override
    public List<AccountDTO> findInactiveAccounts(int days) {
        LocalDateTime threshold = LocalDateTime.now().minusDays(days);
        List<Account> accounts = accountRepository.findInactiveAccounts(threshold);
        return accounts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountDTO> findHighRiskAccounts() {
        List<Account> accounts = accountRepository.findByRiskLevelInAndDeletedFalse(
                Arrays.asList(Account.RiskLevel.HIGH, Account.RiskLevel.VERY_HIGH));
        return accounts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountDTO> findZeroBalanceAccounts() {
        List<Account> accounts = accountRepository.findByBalanceAndDeletedFalse(BigDecimal.ZERO);
        return accounts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<AccountDTO> findLargeBalanceAccounts(BigDecimal threshold) {
        List<Account> accounts = accountRepository.findByBalanceGreaterThanAndDeletedFalse(threshold);
        return accounts.stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public boolean validateAccountPermission(Long accountId, Long userId, String operation) {
        Account account = getAccountEntity(accountId);
        return account.getUserId().equals(userId);
    }

    @Override
    public String generateAccountNumber(Account.AccountType accountType) {
        String prefix = getAccountTypePrefix(accountType);
        String timestamp = LocalDateTime.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long sequence = accountNumberSequence.getAndIncrement();
        return String.format("%s%s%06d", prefix, timestamp, sequence);
    }

    @Override
    public AccountDTO syncAccountData(Long accountId) {
        // 实现账户数据同步逻辑
        Account account = getAccountEntity(accountId);
        // TODO: 同步持仓、交易等数据
        return convertToDTO(account);
    }

    @Override
    public int calculateRiskScore(Long accountId) {
        Account account = getAccountEntity(accountId);
        // 实现风险评分计算逻辑
        int score = 0;
        
        // 根据风险等级计分
        switch (account.getRiskLevel()) {
            case LOW:
                score += 20;
                break;
            case MEDIUM:
                score += 40;
                break;
            case HIGH:
                score += 60;
                break;
            case VERY_HIGH:
                score += 80;
                break;
        }
        
        // 根据账户余额计分
        if (account.getBalance().compareTo(new BigDecimal("100000")) > 0) {
            score += 20;
        }
        
        return Math.min(score, 100);
    }

    @Override
    public List<String> getAccountOperationHistory(Long accountId, int limit) {
        // 实现操作历史获取逻辑
        // TODO: 从审计日志或操作记录表获取
        return new ArrayList<>();
    }

    @Override
    public byte[] exportAccountData(AccountQueryRequest request) {
        // 实现数据导出逻辑
        // TODO: 生成Excel或CSV文件
        return new byte[0];
    }

    @Override
    @Transactional
    @CacheEvict(value = "accounts", key = "#accountId")
    public boolean deleteAccount(Long accountId, String reason) {
        Account account = getAccountEntity(accountId);
        
        // 检查是否可以删除
        if (account.getBalance().compareTo(BigDecimal.ZERO) != 0) {
            throw new BusinessException("账户余额不为零，无法删除");
        }
        
        account.setDeleted(true);
        accountRepository.save(account);
        
        System.out.println("Account deleted: " + accountId);
        return true;
    }

    @Override
    @Transactional
    @CacheEvict(value = "accounts", key = "#accountId")
    public AccountDTO restoreAccount(Long accountId, String reason) {
        Account account = accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("账户不存在"));
        
        account.setDeleted(false);
        Account restoredAccount = accountRepository.save(account);
        
        System.out.println("Account restored: " + accountId);
        return convertToDTO(restoredAccount);
    }

    // 私有辅助方法
    
    private Account getAccountEntity(Long accountId) {
        return accountRepository.findById(accountId)
                .orElseThrow(() -> new ResourceNotFoundException("账户不存在"));
    }

    private void validateCreateAccountRequest(CreateAccountRequest request) {
        if (!request.isValidTypeRiskCombination()) {
            throw new BusinessException("账户类型与风险等级不匹配");
        }
        
        if (!request.isValidInitialBalance()) {
            throw new BusinessException("初始余额超过限额");
        }
        
        if (!request.isSupportedCurrency()) {
            throw new BusinessException("不支持的币种");
        }
    }

    private void validateUpdateAccountRequest(Account account, UpdateAccountRequest request) {
        if (!request.isValidStatusChange(account.getAccountStatus())) {
            throw new BusinessException("无效的状态变更");
        }
        
        if (!request.isValidRiskLevelChange(account.getAccountType(), account.getRiskLevel())) {
            throw new BusinessException("无效的风险等级变更");
        }
    }

    private void validateStatusChange(Account.AccountStatus currentStatus, Account.AccountStatus newStatus) {
        if (currentStatus == Account.AccountStatus.CLOSED) {
            throw new BusinessException("已关闭的账户无法变更状态");
        }
    }

    private boolean hasAccountOfType(Long userId, Account.AccountType accountType) {
        return accountRepository.existsByUserIdAndAccountTypeAndDeletedFalse(userId, accountType);
    }

    private boolean hasAnyAccount(Long userId) {
        return accountRepository.existsByUserIdAndDeletedFalse(userId);
    }

    private void clearOtherDefaultAccounts(Long userId, Long excludeAccountId) {
        accountRepository.clearDefaultAccountsExcept(userId, excludeAccountId);
    }

    private String getAccountTypePrefix(Account.AccountType accountType) {
        switch (accountType) {
            case CASH:
                return "CASH";
            case INVESTMENT:
                return "INV";
            case MARGIN:
                return "MAR";
            case SAVINGS:
                return "SAV";
            default:
                return "ACC";
        }
    }

    private Specification<Account> buildSpecification(AccountQueryRequest request) {
        return (root, query, criteriaBuilder) -> {
            List<Predicate> predicates = new ArrayList<>();
            
            if (request.getAccountId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("id"), request.getAccountId()));
            }
            
            if (StringUtils.hasText(request.getAccountNumber())) {
                predicates.add(criteriaBuilder.equal(root.get("accountNumber"), request.getAccountNumber()));
            }
            
            if (request.getUserId() != null) {
                predicates.add(criteriaBuilder.equal(root.get("userId"), request.getUserId()));
            }
            
            if (request.getUserIds() != null && !request.getUserIds().isEmpty()) {
                predicates.add(root.get("userId").in(request.getUserIds()));
            }
            
            if (StringUtils.hasText(request.getAccountName())) {
                predicates.add(criteriaBuilder.like(root.get("accountName"), "%" + request.getAccountName() + "%"));
            }
            
            if (request.getAccountType() != null) {
                predicates.add(criteriaBuilder.equal(root.get("accountType"), request.getAccountType()));
            }
            
            if (request.getAccountTypes() != null && !request.getAccountTypes().isEmpty()) {
                predicates.add(root.get("accountType").in(request.getAccountTypes()));
            }
            
            if (request.getAccountStatus() != null) {
                predicates.add(criteriaBuilder.equal(root.get("accountStatus"), request.getAccountStatus()));
            }
            
            if (request.getAccountStatuses() != null && !request.getAccountStatuses().isEmpty()) {
                predicates.add(root.get("accountStatus").in(request.getAccountStatuses()));
            }
            
            if (request.getRiskLevel() != null) {
                predicates.add(criteriaBuilder.equal(root.get("riskLevel"), request.getRiskLevel()));
            }
            
            if (request.getRiskLevels() != null && !request.getRiskLevels().isEmpty()) {
                predicates.add(root.get("riskLevel").in(request.getRiskLevels()));
            }
            
            if (StringUtils.hasText(request.getCurrency())) {
                predicates.add(criteriaBuilder.equal(root.get("currency"), request.getCurrency()));
            }
            
            if (request.getCurrencies() != null && !request.getCurrencies().isEmpty()) {
                predicates.add(root.get("currency").in(request.getCurrencies()));
            }
            
            if (request.getMinBalance() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("balance"), request.getMinBalance()));
            }
            
            if (request.getMaxBalance() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("balance"), request.getMaxBalance()));
            }
            
            if (request.getIsDefault() != null) {
                predicates.add(criteriaBuilder.equal(root.get("isDefault"), request.getIsDefault()));
            }
            
            if (request.getOpenTimeStart() != null) {
                predicates.add(criteriaBuilder.greaterThanOrEqualTo(root.get("openTime"), request.getOpenTimeStart()));
            }
            
            if (request.getOpenTimeEnd() != null) {
                predicates.add(criteriaBuilder.lessThanOrEqualTo(root.get("openTime"), request.getOpenTimeEnd()));
            }
            
            if (!request.getIncludeDeleted()) {
                predicates.add(criteriaBuilder.equal(root.get("deleted"), false));
            }
            
            return criteriaBuilder.and(predicates.toArray(new Predicate[0]));
        };
    }

    private Pageable buildPageable(AccountQueryRequest request) {
        Sort.Direction direction = "DESC".equalsIgnoreCase(request.getSortDirection()) 
                ? Sort.Direction.DESC : Sort.Direction.ASC;
        Sort sort = Sort.by(direction, request.getSortBy());
        return PageRequest.of(request.getPage() - 1, request.getSize(), sort);
    }

    private AccountDTO convertToDTO(Account account) {
        AccountDTO dto = new AccountDTO();
        dto.setId(account.getId());
        dto.setAccountNumber(account.getAccountNumber());
        dto.setUserId(account.getUserId());
        dto.setAccountName(account.getAccountName());
        dto.setAccountType(account.getAccountType());
        dto.setAccountStatus(account.getAccountStatus());
        dto.setBalance(account.getBalance());
        dto.setAvailableBalance(account.getAvailableBalance());
        dto.setFrozenAmount(account.getFrozenAmount());
        dto.setCurrency(account.getCurrency());
        dto.setRiskLevel(account.getRiskLevel());
        dto.setOpenTime(account.getOpenTime());
        dto.setCloseTime(account.getCloseTime());
        dto.setLastTransactionTime(account.getLastTransactionTime());
        dto.setDescription(account.getDescription());
        dto.setIsDefault(account.getIsDefault());
        dto.setCreatedAt(account.getCreatedAt());
        dto.setUpdatedAt(account.getUpdatedAt());
        return dto;
    }
}