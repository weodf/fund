package com.citi.wmp.trading.service.impl;

import com.citi.wmp.common.exception.BusinessException;
import com.citi.wmp.common.utils.IdGenerator;
import com.citi.wmp.trading.dto.OrderRequest;
import com.citi.wmp.trading.dto.OrderResponse;
import com.citi.wmp.trading.dto.TradeOrderDTO;
import com.citi.wmp.trading.model.TradeOrder;
import com.citi.wmp.trading.model.TradeOrder.OrderStatus;
import com.citi.wmp.trading.repository.TradeOrderRepository;
import com.citi.wmp.trading.service.PositionService;
import com.citi.wmp.trading.service.TradeService;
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
 * 交易服务实现类
 */
@Slf4j
@Service
@RequiredArgsConstructor
public class TradeServiceImpl implements TradeService {

    private final TradeOrderRepository tradeOrderRepository;
    private final PositionService positionService;
    private final IdGenerator idGenerator;

    @Override
    @Transactional
    public OrderResponse createOrder(OrderRequest request) {
        // 检查持仓是否充足（针对卖出订单）
        if (request.getOrderType() == TradeOrder.OrderType.SELL
                || request.getOrderType() == TradeOrder.OrderType.REDEEM) {
            boolean sufficient = positionService.checkPositionSufficient(
                    request.getAccountId(),
                    request.getProductId(),
                    request.getQuantity());
            if (!sufficient) {
                throw new BusinessException("insufficient.position", "持仓不足");
            }
        }

        // 创建订单
        TradeOrder order = TradeOrder.builder()
                .orderNo(generateOrderNo())
                .accountId(request.getAccountId())
                .productId(request.getProductId())
                .orderType(request.getOrderType())
                .orderStatus(OrderStatus.PENDING)
                .quantity(request.getQuantity())
                .price(request.getPrice())
                .totalAmount(request.getQuantity().multiply(request.getPrice()))
                .currency(request.getCurrency())
                .channel(request.getChannel())
                .remarks(request.getRemarks())
                .build();

        // 保存订单
        order = tradeOrderRepository.save(order);
        log.info("Created trade order: {}", order.getOrderNo());

        // 冻结持仓（针对卖出订单）
        if (request.getOrderType() == TradeOrder.OrderType.SELL
                || request.getOrderType() == TradeOrder.OrderType.REDEEM) {
            positionService.freezePosition(
                    request.getAccountId(),
                    request.getProductId(),
                    request.getQuantity());
        }

        return buildOrderResponse(order);
    }

    @Override
    @Transactional
    public boolean cancelOrder(String orderNo, String reason) {
        TradeOrder order = tradeOrderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException("order.not.found", "订单不存在"));

        // 检查订单状态
        if (order.getOrderStatus() != OrderStatus.PENDING
                && order.getOrderStatus() != OrderStatus.PROCESSING
                && order.getOrderStatus() != OrderStatus.RISK_CHECKING) {
            throw new BusinessException("invalid.order.status", "订单状态不允许取消");
        }

        // 更新订单状态
        order.setOrderStatus(OrderStatus.CANCELLED);
        order.setCancelTime(LocalDateTime.now());
        order.setCancelReason(reason);
        tradeOrderRepository.save(order);

        // 解冻持仓（针对卖出订单）
        if (order.getOrderType() == TradeOrder.OrderType.SELL
                || order.getOrderType() == TradeOrder.OrderType.REDEEM) {
            positionService.unfreezePosition(
                    order.getAccountId(),
                    order.getProductId(),
                    order.getQuantity());
        }

        log.info("Cancelled trade order: {}, reason: {}", orderNo, reason);
        return true;
    }

    @Override
    @Transactional
    public OrderResponse processOrder(String orderNo) {
        TradeOrder order = tradeOrderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException("order.not.found", "订单不存在"));

        // 检查订单状态
        if (order.getOrderStatus() != OrderStatus.PENDING) {
            throw new BusinessException("invalid.order.status", "订单状态不正确");
        }

        try {
            // 更新订单状态
            order.setOrderStatus(OrderStatus.PROCESSING);
            order = tradeOrderRepository.save(order);

            // 更新持仓
            BigDecimal quantity = order.getQuantity();
            if (order.getOrderType() == TradeOrder.OrderType.SELL
                    || order.getOrderType() == TradeOrder.OrderType.REDEEM) {
                quantity = quantity.negate();
            }

            positionService.updatePosition(
                    order.getAccountId(),
                    order.getProductId(),
                    quantity);

            // 更新订单状态为已结算
            order.setOrderStatus(OrderStatus.SETTLED);
            order.setSettlementTime(LocalDateTime.now());
            order = tradeOrderRepository.save(order);

            log.info("Processed trade order successfully: {}", orderNo);
            return buildOrderResponse(order);

        } catch (Exception e) {
            log.error("Failed to process trade order: {}", orderNo, e);
            order.setOrderStatus(OrderStatus.FAILED);
            tradeOrderRepository.save(order);
            throw new BusinessException("process.order.failed", "处理订单失败");
        }
    }

    @Override
    public TradeOrderDTO getOrder(String orderNo) {
        return tradeOrderRepository.findByOrderNo(orderNo)
                .map(this::convertToDTO)
                .orElseThrow(() -> new BusinessException("order.not.found", "订单不存在"));
    }

    @Override
    public Page<TradeOrderDTO> getAccountOrders(String accountId, Pageable pageable) {
        Page<TradeOrder> orderPage = tradeOrderRepository.findByAccountId(accountId, pageable);
        List<TradeOrderDTO> dtoList = orderPage.getContent().stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
        return new PageImpl<>(dtoList, pageable, orderPage.getTotalElements());
    }

    @Override
    public List<TradeOrderDTO> getProductOrders(String productId,
            LocalDateTime startTime, LocalDateTime endTime) {
        return tradeOrderRepository.findByTradeTimeBetween(startTime, endTime).stream()
                .filter(order -> order.getProductId().equals(productId))
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public int processPendingOrders() {
        List<TradeOrder> pendingOrders = tradeOrderRepository
                .findByOrderStatusOrderByTradeTimeAsc(OrderStatus.PENDING);

        int processedCount = 0;
        for (TradeOrder order : pendingOrders) {
            try {
                processOrder(order.getOrderNo());
                processedCount++;
            } catch (Exception e) {
                log.error("Failed to process pending order: {}", order.getOrderNo(), e);
            }
        }

        log.info("Processed {} pending orders", processedCount);
        return processedCount;
    }

    @Override
    @Transactional
    public int cleanupStaleOrders(LocalDateTime cutoffTime) {
        List<TradeOrder> staleOrders = tradeOrderRepository.findStaleOrders(cutoffTime);

        int cleanedCount = 0;
        for (TradeOrder order : staleOrders) {
            try {
                cancelOrder(order.getOrderNo(), "系统自动取消超时订单");
                cleanedCount++;
            } catch (Exception e) {
                log.error("Failed to cleanup stale order: {}", order.getOrderNo(), e);
            }
        }

        log.info("Cleaned up {} stale orders", cleanedCount);
        return cleanedCount;
    }

    @Override
    @Transactional
    public boolean updateOrderRiskScore(String orderNo, Integer riskScore) {
        TradeOrder order = tradeOrderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException("order.not.found", "订单不存在"));

        order.setRiskScore(riskScore);
        if (riskScore >= 80) {
            order.setRiskLevel("HIGH");
        } else if (riskScore >= 50) {
            order.setRiskLevel("MEDIUM");
        } else {
            order.setRiskLevel("LOW");
        }

        tradeOrderRepository.save(order);
        log.info("Updated risk score for order: {}, score: {}", orderNo, riskScore);
        return true;
    }

    @Override
    @Transactional
    public boolean confirmOrderSettlement(String orderNo) {
        TradeOrder order = tradeOrderRepository.findByOrderNo(orderNo)
                .orElseThrow(() -> new BusinessException("order.not.found", "订单不存在"));

        if (order.getOrderStatus() != OrderStatus.PROCESSING) {
            throw new BusinessException("invalid.order.status", "订单状态不正确");
        }

        order.setOrderStatus(OrderStatus.SETTLED);
        order.setSettlementTime(LocalDateTime.now());
        tradeOrderRepository.save(order);

        log.info("Confirmed settlement for order: {}", orderNo);
        return true;
    }

    @Override
    public List<TradeOrder> getOrdersNeedingRiskCheck(int limit) {
        return tradeOrderRepository.findOrdersNeedingRiskCheck(
                org.springframework.data.domain.PageRequest.of(0, limit));
    }

    @Override
    public List<Object[]> getTradingStatistics(LocalDateTime startTime, LocalDateTime endTime) {
        return tradeOrderRepository.getProductTradingStats(
                TradeOrder.OrderType.BUY, startTime, endTime);
    }

    /**
     * 生成订单号
     */
    private String generateOrderNo() {
        return "T" + idGenerator.generateId();
    }

    /**
     * 构建订单响应
     */
    private OrderResponse buildOrderResponse(TradeOrder order) {
        return OrderResponse.builder()
                .orderNo(order.getOrderNo())
                .accountId(order.getAccountId())
                .productId(order.getProductId())
                .orderType(order.getOrderType())
                .orderStatus(order.getOrderStatus())
                .quantity(order.getQuantity())
                .price(order.getPrice())
                .totalAmount(order.getTotalAmount())
                .feeAmount(order.getFeeAmount())
                .currency(order.getCurrency())
                .tradeTime(order.getTradeTime())
                .settlementTime(order.getSettlementTime())
                .riskLevel(order.getRiskLevel())
                .riskScore(order.getRiskScore())
                .channel(order.getChannel())
                .remarks(order.getRemarks())
                .success(true)
                .build();
    }

    /**
     * 转换为DTO
     */
    private TradeOrderDTO convertToDTO(TradeOrder order) {
        return TradeOrderDTO.builder()
                .orderNo(order.getOrderNo())
                .accountId(order.getAccountId())
                .productId(order.getProductId())
                .orderType(order.getOrderType())
                .orderStatus(order.getOrderStatus())
                .quantity(order.getQuantity())
                .price(order.getPrice())
                .totalAmount(order.getTotalAmount())
                .feeAmount(order.getFeeAmount())
                .currency(order.getCurrency())
                .tradeTime(order.getTradeTime())
                .settlementTime(order.getSettlementTime())
                .cancelTime(order.getCancelTime())
                .cancelReason(order.getCancelReason())
                .riskLevel(order.getRiskLevel())
                .riskScore(order.getRiskScore())
                .channel(order.getChannel())
                .remarks(order.getRemarks())
                .build();
    }
}