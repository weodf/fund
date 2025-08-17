package com.citi.wmp.trading.controller;

import com.citi.wmp.common.model.ApiResponse;
import com.citi.wmp.trading.dto.PositionDTO;
import com.citi.wmp.trading.model.Position;
import com.citi.wmp.trading.model.Position.PositionStatus;
import com.citi.wmp.trading.service.PositionService;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 持仓管理控制器
 */
@RestController
@RequestMapping("/api/v1/positions")
@RequiredArgsConstructor
public class PositionController {

    private final PositionService positionService;

    /**
     * 获取账户持仓
     */
    @GetMapping("/account/{accountId}")
    public ApiResponse<Page<PositionDTO>> getAccountPositions(
            @PathVariable String accountId,
            Pageable pageable) {
        Page<PositionDTO> positions = positionService.getAccountPositions(accountId, pageable);
        return ApiResponse.success(positions);
    }

    /**
     * 获取产品持仓
     */
    @GetMapping("/product/{productId}")
    public ApiResponse<List<PositionDTO>> getProductPositions(@PathVariable String productId) {
        List<PositionDTO> positions = positionService.getProductPositions(productId);
        return ApiResponse.success(positions);
    }

    /**
     * 更新持仓市值
     */
    @PostMapping("/product/{productId}/market-price")
    public ApiResponse<Integer> updatePositionValue(
            @PathVariable String productId,
            @RequestParam BigDecimal marketPrice) {
        int count = positionService.updatePositionValue(productId, marketPrice);
        return ApiResponse.success(count);
    }

    /**
     * 结算持仓
     */
    @PostMapping("/{accountId}/{productId}/settle")
    public ApiResponse<Boolean> settlePosition(
            @PathVariable String accountId,
            @PathVariable String productId) {
        boolean result = positionService.settlePosition(accountId, productId);
        return ApiResponse.success(result);
    }

    /**
     * 计算账户总资产
     */
    @GetMapping("/account/{accountId}/total-assets")
    public ApiResponse<BigDecimal> calculateTotalAssets(@PathVariable String accountId) {
        BigDecimal totalAssets = positionService.calculateTotalAssets(accountId);
        return ApiResponse.success(totalAssets);
    }

    /**
     * 获取高风险持仓
     */
    @GetMapping("/high-risk")
    public ApiResponse<List<Position>> getHighRiskPositions(
            @RequestParam(defaultValue = "80") Integer minRiskScore) {
        List<Position> positions = positionService.getHighRiskPositions(minRiskScore);
        return ApiResponse.success(positions);
    }

    /**
     * 更新持仓状态
     */
    @PostMapping("/{accountId}/{productId}/status")
    public ApiResponse<Boolean> updatePositionStatus(
            @PathVariable String accountId,
            @PathVariable String productId,
            @RequestParam PositionStatus status) {
        boolean result = positionService.updatePositionStatus(accountId, productId, status);
        return ApiResponse.success(result);
    }

    /**
     * 批量更新持仓估值
     */
    @PostMapping("/batch-valuation")
    public ApiResponse<Integer> batchUpdateValuation(
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE_TIME) LocalDateTime cutoffTime) {
        int count = positionService.batchUpdateValuation(cutoffTime);
        return ApiResponse.success(count);
    }

    /**
     * 获取持仓统计信息
     */
    @GetMapping("/statistics")
    public ApiResponse<List<Object[]>> getPositionStatistics() {
        List<Object[]> statistics = positionService.getPositionStatistics();
        return ApiResponse.success(statistics);
    }

    /**
     * 检查持仓是否充足
     */
    @GetMapping("/{accountId}/{productId}/check-sufficient")
    public ApiResponse<Boolean> checkPositionSufficient(
            @PathVariable String accountId,
            @PathVariable String productId,
            @RequestParam BigDecimal quantity) {
        boolean sufficient = positionService.checkPositionSufficient(accountId, productId, quantity);
        return ApiResponse.success(sufficient);
    }
}