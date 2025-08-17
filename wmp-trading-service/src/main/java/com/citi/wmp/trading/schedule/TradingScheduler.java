package com.citi.wmp.trading.schedule;

import com.citi.wmp.trading.service.PositionService;
import com.citi.wmp.trading.service.TradeService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Component;

import java.time.LocalDateTime;

/**
 * 交易服务定时任务
 */
@Slf4j
@Component
@EnableScheduling
@RequiredArgsConstructor
public class TradingScheduler {

    private final TradeService tradeService;
    private final PositionService positionService;

    /**
     * 处理待处理订单
     * 每5分钟执行一次
     */
    @Scheduled(fixedRate = 300000)
    public void processPendingOrders() {
        log.info("Start processing pending orders");
        try {
            int count = tradeService.processPendingOrders();
            log.info("Processed {} pending orders", count);
        } catch (Exception e) {
            log.error("Failed to process pending orders", e);
        }
    }

    /**
     * 清理过期订单
     * 每小时执行一次
     */
    @Scheduled(cron = "0 0 * * * *")
    public void cleanupStaleOrders() {
        log.info("Start cleaning up stale orders");
        try {
            LocalDateTime cutoffTime = LocalDateTime.now().minusHours(24);
            int count = tradeService.cleanupStaleOrders(cutoffTime);
            log.info("Cleaned up {} stale orders", count);
        } catch (Exception e) {
            log.error("Failed to cleanup stale orders", e);
        }
    }

    /**
     * 批量更新持仓估值
     * 每15分钟执行一次
     */
    @Scheduled(fixedRate = 900000)
    public void updatePositionValuation() {
        log.info("Start updating position valuation");
        try {
            LocalDateTime cutoffTime = LocalDateTime.now().minusMinutes(15);
            int count = positionService.batchUpdateValuation(cutoffTime);
            log.info("Updated valuation for {} positions", count);
        } catch (Exception e) {
            log.error("Failed to update position valuation", e);
        }
    }

    /**
     * 检查高风险持仓
     * 每30分钟执行一次
     */
    @Scheduled(fixedRate = 1800000)
    public void checkHighRiskPositions() {
        log.info("Start checking high risk positions");
        try {
            var positions = positionService.getHighRiskPositions(80);
            log.info("Found {} high risk positions", positions.size());
            // TODO: 发送高风险持仓通知
        } catch (Exception e) {
            log.error("Failed to check high risk positions", e);
        }
    }

    /**
     * 处理待风控检查的订单
     * 每分钟执行一次
     */
    @Scheduled(fixedRate = 60000)
    public void processRiskCheckOrders() {
        log.info("Start processing orders needing risk check");
        try {
            var orders = tradeService.getOrdersNeedingRiskCheck(100);
            log.info("Found {} orders needing risk check", orders.size());
            // TODO: 发送风控检查请求
        } catch (Exception e) {
            log.error("Failed to process risk check orders", e);
        }
    }
}