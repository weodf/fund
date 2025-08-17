package com.citi.wmp.risk.repository;

import com.citi.wmp.risk.model.RiskAssessment;
import com.citi.wmp.risk.model.RiskAssessment.AssessmentStatus;
import com.citi.wmp.risk.model.RiskAssessment.AssessmentType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * 风险评估数据访问层
 */
public interface RiskAssessmentRepository extends JpaRepository<RiskAssessment, Long>, JpaSpecificationExecutor<RiskAssessment> {

    /**
     * 根据订单号查询最新的风险评估
     */
    Optional<RiskAssessment> findFirstByOrderNoOrderByAssessmentTimeDesc(String orderNo);

    /**
     * 根据账户ID查询风险评估列表
     */
    List<RiskAssessment> findByAccountIdOrderByAssessmentTimeDesc(String accountId);

    /**
     * 根据产品ID查询风险评估列表
     */
    List<RiskAssessment> findByProductIdOrderByAssessmentTimeDesc(String productId);

    /**
     * 查询指定状态的风险评估列表
     */
    List<RiskAssessment> findByAssessmentStatusOrderByAssessmentTimeAsc(AssessmentStatus status);

    /**
     * 查询指定类型和状态的风险评估列表
     */
    List<RiskAssessment> findByAssessmentTypeAndAssessmentStatusOrderByAssessmentTimeAsc(
            AssessmentType type, AssessmentStatus status);

    /**
     * 查询高风险评估列表
     */
    @Query("SELECT ra FROM RiskAssessment ra WHERE ra.riskScore >= :minScore " +
            "AND ra.assessmentStatus = :status ORDER BY ra.assessmentTime DESC")
    List<RiskAssessment> findHighRiskAssessments(
            @Param("minScore") Integer minScore,
            @Param("status") AssessmentStatus status);

    /**
     * 查询长时间未完成的风险评估
     */
    @Query("SELECT ra FROM RiskAssessment ra WHERE ra.assessmentStatus IN ('PENDING', 'PROCESSING') " +
            "AND ra.assessmentTime < :cutoffTime ORDER BY ra.assessmentTime ASC")
    List<RiskAssessment> findStaleAssessments(@Param("cutoffTime") LocalDateTime cutoffTime);

    /**
     * 统计账户的风险评估分布
     */
    @Query("SELECT ra.riskLevel, COUNT(ra) FROM RiskAssessment ra " +
            "WHERE ra.accountId = :accountId AND ra.assessmentStatus = 'COMPLETED' " +
            "GROUP BY ra.riskLevel")
    List<Object[]> countRiskLevelsByAccount(@Param("accountId") String accountId);

    /**
     * 统计产品的风险评估分布
     */
    @Query("SELECT ra.riskLevel, COUNT(ra) FROM RiskAssessment ra " +
            "WHERE ra.productId = :productId AND ra.assessmentStatus = 'COMPLETED' " +
            "GROUP BY ra.riskLevel")
    List<Object[]> countRiskLevelsByProduct(@Param("productId") String productId);

    /**
     * 查询需要合规检查的评估列表
     */
    @Query("SELECT ra FROM RiskAssessment ra WHERE ra.assessmentType = 'COMPLIANCE_CHECK' " +
            "AND ra.assessmentStatus = 'PENDING' ORDER BY ra.assessmentTime ASC")
    List<RiskAssessment> findPendingComplianceChecks();

    /**
     * 查询账户当日累计交易金额
     */
    @Query("SELECT COALESCE(SUM(ra.orderAmount), 0) FROM RiskAssessment ra " +
            "WHERE ra.accountId = :accountId AND ra.assessmentType = 'ORDER_RISK' " +
            "AND ra.assessmentStatus = 'COMPLETED' AND ra.complianceResult = true " +
            "AND ra.assessmentTime >= :startTime")
    BigDecimal sumDailyOrderAmount(
            @Param("accountId") String accountId,
            @Param("startTime") LocalDateTime startTime);
}