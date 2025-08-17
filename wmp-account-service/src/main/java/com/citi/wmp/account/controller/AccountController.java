package com.citi.wmp.account.controller;

import com.citi.wmp.account.dto.AccountDTO;
import com.citi.wmp.account.entity.Account;
import com.citi.wmp.account.request.AccountQueryRequest;
import com.citi.wmp.account.request.CreateAccountRequest;
import com.citi.wmp.account.request.UpdateAccountRequest;
import com.citi.wmp.account.service.AccountService;
import com.citi.wmp.common.response.ApiResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

/**
 * 账户管理控制器
 *
 * @author Wealth Management Platform Team
 */
@RestController
@RequestMapping("/api/v1/accounts")
@RequiredArgsConstructor
@Validated
@Tag(name = "账户管理", description = "账户相关API")
public class AccountController {

    private final AccountService accountService;

    @PostMapping
    @Operation(summary = "创建账户", description = "为用户创建新的账户")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO>> createAccount(
            @Valid @RequestBody CreateAccountRequest request) {
        System.out.println("Creating account for user: {}", request.getUserId());
        
        AccountDTO account = accountService.createAccount(request);
        
        return ResponseEntity.status(HttpStatus.CREATED)
                .body(ApiResponse.success(account, "账户创建成功"));
    }

    @GetMapping("/{accountId}")
    @Operation(summary = "获取账户详情", description = "根据账户ID获取账户详细信息")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO>> getAccount(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId) {
        log.info("Getting account: {}", accountId);
        
        return accountService.getAccountById(accountId)
                .map(account -> ResponseEntity.ok(ApiResponse.success(account)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/number/{accountNumber}")
    @Operation(summary = "根据账户编号获取账户", description = "根据账户编号获取账户详细信息")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO>> getAccountByNumber(
            @Parameter(description = "账户编号", required = true)
            @PathVariable String accountNumber) {
        log.info("Getting account by number: {}", accountNumber);
        
        return accountService.getAccountByNumber(accountNumber)
                .map(account -> ResponseEntity.ok(ApiResponse.success(account)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping("/user/{userId}")
    @Operation(summary = "获取用户账户列表", description = "获取指定用户的所有账户")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<AccountDTO>>> getUserAccounts(
            @Parameter(description = "用户ID", required = true)
            @PathVariable @Positive Long userId) {
        log.info("Getting accounts for user: {}", userId);
        
        List<AccountDTO> accounts = accountService.getAccountsByUserId(userId);
        
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }

    @GetMapping("/user/{userId}/default")
    @Operation(summary = "获取用户默认账户", description = "获取指定用户的默认账户")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO>> getDefaultAccount(
            @Parameter(description = "用户ID", required = true)
            @PathVariable @Positive Long userId) {
        log.info("Getting default account for user: {}", userId);
        
        return accountService.getDefaultAccount(userId)
                .map(account -> ResponseEntity.ok(ApiResponse.success(account)))
                .orElse(ResponseEntity.notFound().build());
    }

    @GetMapping
    @Operation(summary = "查询账户", description = "根据条件分页查询账户")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')")
    public ResponseEntity<ApiResponse<Page<AccountDTO>>> queryAccounts(
            @Valid @ModelAttribute AccountQueryRequest request) {
        log.info("Querying accounts with conditions: {}", request.getQuerySummary());
        
        Page<AccountDTO> accounts = accountService.queryAccounts(request);
        
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }

    @PutMapping("/{accountId}")
    @Operation(summary = "更新账户信息", description = "更新账户的基本信息")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO>> updateAccount(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId,
            @Valid @RequestBody UpdateAccountRequest request) {
        log.info("Updating account: {}", accountId);
        
        AccountDTO account = accountService.updateAccount(accountId, request);
        
        return ResponseEntity.ok(ApiResponse.success(account, "账户更新成功"));
    }

    @PutMapping("/{accountId}/status")
    @Operation(summary = "更新账户状态", description = "更新账户的状态")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')")
    public ResponseEntity<ApiResponse<AccountDTO>> updateAccountStatus(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId,
            @Parameter(description = "新状态", required = true)
            @RequestParam Account.AccountStatus status,
            @Parameter(description = "变更原因")
            @RequestParam(required = false) String reason) {
        log.info("Updating account status: {} to {}", accountId, status);
        
        AccountDTO account = accountService.updateAccountStatus(accountId, status, reason);
        
        return ResponseEntity.ok(ApiResponse.success(account, "账户状态更新成功"));
    }

    @PutMapping("/user/{userId}/default/{accountId}")
    @Operation(summary = "设置默认账户", description = "将指定账户设为用户的默认账户")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO>> setDefaultAccount(
            @Parameter(description = "用户ID", required = true)
            @PathVariable @Positive Long userId,
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId) {
        log.info("Setting default account: {} for user: {}", accountId, userId);
        
        AccountDTO account = accountService.setDefaultAccount(userId, accountId);
        
        return ResponseEntity.ok(ApiResponse.success(account, "默认账户设置成功"));
    }

    @PutMapping("/{accountId}/freeze")
    @Operation(summary = "冻结账户", description = "冻结指定账户")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RISK_MANAGER')")
    public ResponseEntity<ApiResponse<AccountDTO>> freezeAccount(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId,
            @Parameter(description = "冻结原因")
            @RequestParam(required = false) String reason) {
        log.info("Freezing account: {}", accountId);
        
        AccountDTO account = accountService.freezeAccount(accountId, reason);
        
        return ResponseEntity.ok(ApiResponse.success(account, "账户冻结成功"));
    }

    @PutMapping("/{accountId}/unfreeze")
    @Operation(summary = "解冻账户", description = "解冻指定账户")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RISK_MANAGER')")
    public ResponseEntity<ApiResponse<AccountDTO>> unfreezeAccount(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId,
            @Parameter(description = "解冻原因")
            @RequestParam(required = false) String reason) {
        log.info("Unfreezing account: {}", accountId);
        
        AccountDTO account = accountService.unfreezeAccount(accountId, reason);
        
        return ResponseEntity.ok(ApiResponse.success(account, "账户解冻成功"));
    }

    @PutMapping("/{accountId}/close")
    @Operation(summary = "关闭账户", description = "关闭指定账户")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO>> closeAccount(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId,
            @Parameter(description = "关闭原因")
            @RequestParam(required = false) String reason) {
        log.info("Closing account: {}", accountId);
        
        AccountDTO account = accountService.closeAccount(accountId, reason);
        
        return ResponseEntity.ok(ApiResponse.success(account, "账户关闭成功"));
    }

    @PutMapping("/{accountId}/balance")
    @Operation(summary = "更新账户余额", description = "更新账户余额（内部接口）")
    @PreAuthorize("hasRole('SYSTEM') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO>> updateBalance(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId,
            @Parameter(description = "变更金额", required = true)
            @RequestParam @NotNull BigDecimal amount,
            @Parameter(description = "变更原因")
            @RequestParam(required = false) String reason) {
        log.info("Updating balance for account: {}, amount: {}", accountId, amount);
        
        AccountDTO account = accountService.updateBalance(accountId, amount, reason);
        
        return ResponseEntity.ok(ApiResponse.success(account, "余额更新成功"));
    }

    @PutMapping("/{accountId}/freeze-amount")
    @Operation(summary = "冻结资金", description = "冻结账户中的指定金额")
    @PreAuthorize("hasRole('SYSTEM') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO>> freezeAmount(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId,
            @Parameter(description = "冻结金额", required = true)
            @RequestParam @NotNull @Positive BigDecimal amount,
            @Parameter(description = "冻结原因")
            @RequestParam(required = false) String reason) {
        log.info("Freezing amount for account: {}, amount: {}", accountId, amount);
        
        AccountDTO account = accountService.freezeAmount(accountId, amount, reason);
        
        return ResponseEntity.ok(ApiResponse.success(account, "资金冻结成功"));
    }

    @PutMapping("/{accountId}/unfreeze-amount")
    @Operation(summary = "解冻资金", description = "解冻账户中的指定金额")
    @PreAuthorize("hasRole('SYSTEM') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO>> unfreezeAmount(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId,
            @Parameter(description = "解冻金额", required = true)
            @RequestParam @NotNull @Positive BigDecimal amount,
            @Parameter(description = "解冻原因")
            @RequestParam(required = false) String reason) {
        log.info("Unfreezing amount for account: {}, amount: {}", accountId, amount);
        
        AccountDTO account = accountService.unfreezeAmount(accountId, amount, reason);
        
        return ResponseEntity.ok(ApiResponse.success(account, "资金解冻成功"));
    }

    @GetMapping("/{accountId}/balance/check")
    @Operation(summary = "检查余额是否充足", description = "检查账户余额是否满足指定金额")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Boolean>> checkSufficientBalance(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId,
            @Parameter(description = "所需金额", required = true)
            @RequestParam @NotNull @Positive BigDecimal amount) {
        log.info("Checking sufficient balance for account: {}, amount: {}", accountId, amount);
        
        boolean sufficient = accountService.checkSufficientBalance(accountId, amount);
        
        return ResponseEntity.ok(ApiResponse.success(sufficient));
    }

    @GetMapping("/{accountId}/available")
    @Operation(summary = "检查账户是否可用", description = "检查账户状态是否可用")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Boolean>> isAccountAvailable(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId) {
        log.info("Checking account availability: {}", accountId);
        
        boolean available = accountService.isAccountAvailable(accountId);
        
        return ResponseEntity.ok(ApiResponse.success(available));
    }

    @GetMapping("/{accountId}/assets/total")
    @Operation(summary = "获取账户总资产", description = "获取账户的总资产价值")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BigDecimal>> getTotalAssets(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId) {
        log.info("Getting total assets for account: {}", accountId);
        
        BigDecimal totalAssets = accountService.getTotalAssets(accountId);
        
        return ResponseEntity.ok(ApiResponse.success(totalAssets));
    }

    @GetMapping("/user/{userId}/assets/total")
    @Operation(summary = "获取用户总资产", description = "获取用户所有账户的总资产价值")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<BigDecimal>> getUserTotalAssets(
            @Parameter(description = "用户ID", required = true)
            @PathVariable @Positive Long userId) {
        log.info("Getting total assets for user: {}", userId);
        
        BigDecimal totalAssets = accountService.getUserTotalAssets(userId);
        
        return ResponseEntity.ok(ApiResponse.success(totalAssets));
    }

    @GetMapping("/{accountId}/stats")
    @Operation(summary = "获取账户统计信息", description = "获取账户的统计信息")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO.AccountStats>> getAccountStats(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId) {
        log.info("Getting stats for account: {}", accountId);
        
        AccountDTO.AccountStats stats = accountService.getAccountStats(accountId);
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/user/{userId}/stats")
    @Operation(summary = "获取用户账户统计信息", description = "获取用户所有账户的统计信息")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO.AccountStats>> getUserAccountStats(
            @Parameter(description = "用户ID", required = true)
            @PathVariable @Positive Long userId) {
        log.info("Getting account stats for user: {}", userId);
        
        AccountDTO.AccountStats stats = accountService.getUserAccountStats(userId);
        
        return ResponseEntity.ok(ApiResponse.success(stats));
    }

    @GetMapping("/{accountId}/assets/distribution")
    @Operation(summary = "获取资产分布", description = "获取账户的资产分布情况")
    @PreAuthorize("hasRole('USER') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<List<AccountDTO.AssetDistribution>>> getAssetDistribution(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId) {
        log.info("Getting asset distribution for account: {}", accountId);
        
        List<AccountDTO.AssetDistribution> distribution = accountService.getAssetDistribution(accountId);
        
        return ResponseEntity.ok(ApiResponse.success(distribution));
    }

    @GetMapping("/inactive")
    @Operation(summary = "查找不活跃账户", description = "查找指定天数内无交易的账户")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')")
    public ResponseEntity<ApiResponse<List<AccountDTO>>> findInactiveAccounts(
            @Parameter(description = "天数阈值", required = true)
            @RequestParam @Positive int days) {
        log.info("Finding inactive accounts with {} days threshold", days);
        
        List<AccountDTO> accounts = accountService.findInactiveAccounts(days);
        
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }

    @GetMapping("/high-risk")
    @Operation(summary = "查找高风险账户", description = "查找高风险等级的账户")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RISK_MANAGER')")
    public ResponseEntity<ApiResponse<List<AccountDTO>>> findHighRiskAccounts() {
        log.info("Finding high risk accounts");
        
        List<AccountDTO> accounts = accountService.findHighRiskAccounts();
        
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }

    @GetMapping("/zero-balance")
    @Operation(summary = "查找零余额账户", description = "查找余额为零的账户")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')")
    public ResponseEntity<ApiResponse<List<AccountDTO>>> findZeroBalanceAccounts() {
        log.info("Finding zero balance accounts");
        
        List<AccountDTO> accounts = accountService.findZeroBalanceAccounts();
        
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }

    @GetMapping("/large-balance")
    @Operation(summary = "查找大额账户", description = "查找余额超过指定阈值的账户")
    @PreAuthorize("hasRole('ADMIN') or hasRole('OPERATOR')")
    public ResponseEntity<ApiResponse<List<AccountDTO>>> findLargeBalanceAccounts(
            @Parameter(description = "金额阈值", required = true)
            @RequestParam @NotNull @Positive BigDecimal threshold) {
        log.info("Finding large balance accounts with threshold: {}", threshold);
        
        List<AccountDTO> accounts = accountService.findLargeBalanceAccounts(threshold);
        
        return ResponseEntity.ok(ApiResponse.success(accounts));
    }

    @GetMapping("/{accountId}/risk-score")
    @Operation(summary = "计算账户风险评分", description = "计算账户的风险评分")
    @PreAuthorize("hasRole('ADMIN') or hasRole('RISK_MANAGER')")
    public ResponseEntity<ApiResponse<Integer>> calculateRiskScore(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId) {
        log.info("Calculating risk score for account: {}", accountId);
        
        int riskScore = accountService.calculateRiskScore(accountId);
        
        return ResponseEntity.ok(ApiResponse.success(riskScore));
    }

    @PostMapping("/{accountId}/sync")
    @Operation(summary = "同步账户数据", description = "同步账户相关数据")
    @PreAuthorize("hasRole('SYSTEM') or hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO>> syncAccountData(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId) {
        log.info("Syncing data for account: {}", accountId);
        
        AccountDTO account = accountService.syncAccountData(accountId);
        
        return ResponseEntity.ok(ApiResponse.success(account, "账户数据同步成功"));
    }

    @DeleteMapping("/{accountId}")
    @Operation(summary = "删除账户", description = "软删除指定账户")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<Boolean>> deleteAccount(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId,
            @Parameter(description = "删除原因")
            @RequestParam(required = false) String reason) {
        log.info("Deleting account: {}", accountId);
        
        boolean deleted = accountService.deleteAccount(accountId, reason);
        
        return ResponseEntity.ok(ApiResponse.success(deleted, "账户删除成功"));
    }

    @PostMapping("/{accountId}/restore")
    @Operation(summary = "恢复账户", description = "恢复已删除的账户")
    @PreAuthorize("hasRole('ADMIN')")
    public ResponseEntity<ApiResponse<AccountDTO>> restoreAccount(
            @Parameter(description = "账户ID", required = true)
            @PathVariable @Positive Long accountId,
            @Parameter(description = "恢复原因")
            @RequestParam(required = false) String reason) {
        log.info("Restoring account: {}", accountId);
        
        AccountDTO account = accountService.restoreAccount(accountId, reason);
        
        return ResponseEntity.ok(ApiResponse.success(account, "账户恢复成功"));
    }
}