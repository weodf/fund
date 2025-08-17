package com.citi.wmp.trading.service;

import com.citi.wmp.trading.dto.PositionDTO;
import com.citi.wmp.trading.model.Position;
import com.citi.wmp.trading.model.Position.PositionStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

/**
 * 持仓管理服务接口
 */
public interface PositionService {

    /**
     * 获取账户持仓
     *
     * @param accountId 账户ID
     * @param pageable 分页参数
     * @return 持仓列表
     */
    Page<PositionDTO> getAccountPositions(String accountId, Pageable pageable);

    /**
     * 获取产品持仓
     *
     * @param productId 产品ID
     * @return 持仓列表
     */
    List<PositionDTO> getProductPositions(String productId);

    /**
     * 更新持仓数量
     *
     * @param accountId 账户ID
     * @param productId 产品ID
     * @param quantity 数量变化（正数增加，负数减少）
     * @return 更新后的持仓
     */
    PositionDTO updatePosition(String accountId, String productId, BigDecimal quantity);

    /**
     * 冻结持仓
     *
     * @param accountId 账户ID
     * @param productId 产品ID
     * @param quantity 冻结数量
     * @return 是否成功
     */
    boolean freezePosition(String accountId, String productId, BigDecimal quantity);

    /**
     * 解冻持仓
     *
     * @param accountId 账户ID
     * @param productId 产品ID
     * @param quantity 解冻数量
     * @return 是否成功
     */
    boolean unfreezePosition(String accountId, String productId, BigDecimal quantity);

    /**
     * 更新持仓市值
     *
     * @param productId 产品ID
     * @param marketPrice 市场价格
     * @return 更新的持仓数量
     */
    int updatePositionValue(String productId, BigDecimal marketPrice);

    /**
     * 结算持仓
     *
     * @param accountId 账户ID
     * @param productId 产品ID
     * @return 是否成功
     */
    boolean settlePosition(String accountId, String productId);

    /**
     * 计算账户总资产
     *
     * @param accountId 账户ID
     * @return 总资产值
     */
    BigDecimal calculateTotalAssets(String accountId);

    /**
     * 获取高风险持仓
     *
     * @param minRiskScore 最小风险分数
     * @return 持仓列表
     */
    List<Position> getHighRiskPositions(Integer minRiskScore);

    /**
     * 更新持仓状态
     *
     * @param accountId 账户ID
     * @param productId 产品ID
     * @param status 新状态
     * @return 是否成功
     */
    boolean updatePositionStatus(String accountId, String productId, PositionStatus status);

    /**
     * 批量更新持仓估值
     *
     * @param cutoffTime 截止时间
     * @return 更新的持仓数量
     */
    int batchUpdateValuation(LocalDateTime cutoffTime);

    /**
     * 获取持仓统计信息
     *
     * @return 统计信息
     */
    List<Object[]> getPositionStatistics();

    /**
     * 检查持仓是否充足
     *
     * @param accountId 账户ID
     * @param productId 产品ID
     * @param quantity 所需数量
     * @return 是否充足
     */
    boolean checkPositionSufficient(String accountId, String productId, BigDecimal quantity);
}