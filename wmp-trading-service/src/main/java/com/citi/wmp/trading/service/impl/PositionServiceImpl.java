package com.citi.wmp.trading.service.impl;

import com.citi.wmp.common.exception.BusinessException;
import com.citi.wmp.trading.dto.PositionDTO;
import com.citi.wmp.trading.model.Position;
import com.citi.wmp.trading.model.Position.PositionStatus;
import com.citi.wmp.trading.repository.PositionRepository;
import com.citi.wmp.trading.service.PositionService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 持仓管理服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class PositionServiceImpl implements PositionService {

    private final PositionRepository positionRepository;

    @Override
    public Page<PositionDTO> getAccountPositions(String accountId, Pageable pageable) {
        Page<Position> positionPage = positionRepository.findByAccountId(accountId, pageable);
        List<PositionDTO> dtoList = positionPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());

        // 计算总市值
        BigDecimal totalValue = positionRepository.calculateAccountTotalValue(accountId);

        // 计算持仓占比
        dtoList.forEach(dto -> {
            dto.calculateReturnRate();
            dto.calculatePositionRatio(totalValue);
        });

        return new PageImpl<>(dtoList, pageable, positionPage.getTotalElements());
    }

    @Override
    public List<PositionDTO> getProductPositions(String productId) {
        return positionRepository.findByProductId(productId, Pageable.unpaged()).stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public PositionDTO updatePosition(String accountId, String productId, BigDecimal quantity) {
        Position position = positionRepository.findByAccountIdAndProductId(accountId, productId)
                .orElseGet(() -> createNewPosition(accountId, productId));

        // 更新持仓数量
        if (position.getQuantity() == null) {
            position.setQuantity(quantity);
        } else {
            position.setQuantity(position.getQuantity().add(quantity));
        }

        // 检查持仓数量是否为零
        if (position.getQuantity().compareTo(BigDecimal.ZERO) == 0) {
            position.setStatus(PositionStatus.CLOSED);
        }

        position.setLastTradeTime(LocalDateTime.now());
        position.updateAvailableQuantity();
        position = positionRepository.save(position);

        log.info("Updated position for account: {}, product: {}, quantity change: {}",
                accountId, productId, quantity);

        return convertToDTO(position);
    }

    @Override
    @Transactional
    public boolean freezePosition(String accountId, String productId, BigDecimal quantity) {
        Position position = positionRepository.findByAccountIdAndProductId(accountId, productId)
                .orElseThrow(() -> new BusinessException("position.not.found", "持仓不存在"));

        // 检查可用数量
        if (position.getAvailableQuantity().compareTo(quantity) < 0) {
            throw new BusinessException("insufficient.available.quantity", "可用数量不足");
        }

        // 更新冻结数量
        position.setLockQuantity(position.getLockQuantity().add(quantity));
        position.updateAvailableQuantity();
        positionRepository.save(position);

        log.info("Frozen position for account: {}, product: {}, quantity: {}",
                accountId, productId, quantity);
        return true;
    }

    @Override
    @Transactional
    public boolean unfreezePosition(String accountId, String productId, BigDecimal quantity) {
        Position position = positionRepository.findByAccountIdAndProductId(accountId, productId)
                .orElseThrow(() -> new BusinessException("position.not.found", "持仓不存在"));

        // 检查冻结数量
        if (position.getLockQuantity().compareTo(quantity) < 0) {
            throw new BusinessException("insufficient.lock.quantity", "冻结数量不足");
        }

        // 更新冻结数量
        position.setLockQuantity(position.getLockQuantity().subtract(quantity));
        position.updateAvailableQuantity();
        positionRepository.save(position);

        log.info("Unfrozen position for account: {}, product: {}, quantity: {}",
                accountId, productId, quantity);
        return true;
    }

    @Override
    @Transactional
    public int updatePositionValue(String productId, BigDecimal marketPrice) {
        List<Position> positions = positionRepository.findByProductId(productId, Pageable.unpaged())
                .getContent();

        positions.forEach(position -> {
            position.setMarketPrice(marketPrice);
            position.updateValuation();
        });

        positionRepository.saveAll(positions);
        log.info("Updated market price for product: {}, price: {}", productId, marketPrice);
        return positions.size();
    }

    @Override
    @Transactional
    public boolean settlePosition(String accountId, String productId) {
        Position position = positionRepository.findByAccountIdAndProductId(accountId, productId)
                .orElseThrow(() -> new BusinessException("position.not.found", "持仓不存在"));

        position.setStatus(PositionStatus.PENDING_SETTLE);
        positionRepository.save(position);

        log.info("Settled position for account: {}, product: {}", accountId, productId);
        return true;
    }

    @Override
    public BigDecimal calculateTotalAssets(String accountId) {
        return positionRepository.calculateAccountTotalValue(accountId);
    }

    @Override
    public List<Position> getHighRiskPositions(Integer minRiskScore) {
        return positionRepository.findHighRiskPositions(minRiskScore);
    }

    @Override
    @Transactional
    public boolean updatePositionStatus(String accountId, String productId, PositionStatus status) {
        Position position = positionRepository.findByAccountIdAndProductId(accountId, productId)
                .orElseThrow(() -> new BusinessException("position.not.found", "持仓不存在"));

        position.setStatus(status);
        positionRepository.save(position);

        log.info("Updated position status for account: {}, product: {}, status: {}",
                accountId, productId, status);
        return true;
    }

    @Override
    @Transactional
    public int batchUpdateValuation(LocalDateTime cutoffTime) {
        List<Position> positions = positionRepository.findPositionsNeedingValuation(cutoffTime);

        positions.forEach(Position::updateValuation);
        positionRepository.saveAll(positions);

        log.info("Batch updated valuation for {} positions", positions.size());
        return positions.size();
    }

    @Override
    public List<Object[]> getPositionStatistics() {
        return positionRepository.getProductHoldingStats();
    }

    @Override
    public boolean checkPositionSufficient(String accountId, String productId, BigDecimal quantity) {
        return positionRepository.findByAccountIdAndProductId(accountId, productId)
                .map(position -> position.getAvailableQuantity().compareTo(quantity) >= 0)
                .orElse(false);
    }

    /**
     * 创建新持仓
     */
    private Position createNewPosition(String accountId, String productId) {
        return Position.builder()
                .accountId(accountId)
                .productId(productId)
                .quantity(BigDecimal.ZERO)
                .lockQuantity(BigDecimal.ZERO)
                .status(PositionStatus.ACTIVE)
                .build();
    }

    /**
     * 转换为DTO
     */
    private PositionDTO convertToDTO(Position position) {
        return PositionDTO.builder()
                .id(position.getId())
                .accountId(position.getAccountId())
                .productId(position.getProductId())
                .quantity(position.getQuantity())
                .averageCost(position.getAverageCost())
                .marketPrice(position.getMarketPrice())
                .marketValue(position.getMarketValue())
                .unrealizedPnL(position.getUnrealizedPnL())
                .realizedPnL(position.getRealizedPnL())
                .currency(position.getCurrency())
                .lockQuantity(position.getLockQuantity())
                .availableQuantity(position.getAvailableQuantity())
                .lastTradeTime(position.getLastTradeTime())
                .lastValuationTime(position.getLastValuationTime())
                .riskLevel(position.getRiskLevel())
                .riskScore(position.getRiskScore())
                .status(position.getStatus())
                .build();
    }
}