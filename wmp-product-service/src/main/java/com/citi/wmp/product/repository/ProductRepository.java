package com.citi.wmp.product.repository;

import com.citi.wmp.product.entity.Product;
import com.citi.wmp.product.entity.Product.ProductStatus;
import com.citi.wmp.product.entity.Product.ProductType;
import com.citi.wmp.product.entity.Product.RiskLevel;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.JpaSpecificationExecutor;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 产品数据访问层接口
 * <p>
 * 提供对产品实体的基本CRUD操作以及自定义查询方法
 * 
 * @author Wealth Management Platform Team
 */
@Repository
public interface ProductRepository extends JpaRepository<Product, Long>, JpaSpecificationExecutor<Product> {

    /**
     * 根据产品代码查询产品
     *
     * @param productCode 产品代码
     * @return 产品信息
     */
    Optional<Product> findByProductCode(String productCode);

    /**
     * 根据产品名称查询产品（模糊匹配）
     *
     * @param productName 产品名称
     * @param pageable    分页参数
     * @return 产品分页列表
     */
    Page<Product> findByProductNameContaining(String productName, Pageable pageable);

    /**
     * 根据产品类型查询产品
     *
     * @param productType 产品类型
     * @param pageable    分页参数
     * @return 产品分页列表
     */
    Page<Product> findByProductType(ProductType productType, Pageable pageable);

    /**
     * 根据风险等级查询产品
     *
     * @param riskLevel 风险等级
     * @param pageable  分页参数
     * @return 产品分页列表
     */
    Page<Product> findByRiskLevel(RiskLevel riskLevel, Pageable pageable);

    /**
     * 根据产品状态查询产品
     *
     * @param status   产品状态
     * @param pageable 分页参数
     * @return 产品分页列表
     */
    Page<Product> findByStatus(ProductStatus status, Pageable pageable);

    /**
     * 查询预期收益率在指定范围内的产品
     *
     * @param minExpectedReturn 最小预期收益率
     * @param maxExpectedReturn 最大预期收益率
     * @param pageable          分页参数
     * @return 产品分页列表
     */
    Page<Product> findByExpectedReturnBetween(BigDecimal minExpectedReturn, BigDecimal maxExpectedReturn, Pageable pageable);

    /**
     * 查询投资期限在指定范围内的产品
     *
     * @param minTerm  最小投资期限（天）
     * @param maxTerm  最大投资期限（天）
     * @param pageable 分页参数
     * @return 产品分页列表
     */
    @Query("SELECT p FROM Product p WHERE p.investmentTerm BETWEEN :minTerm AND :maxTerm")
    Page<Product> findByInvestmentTermBetween(@Param("minTerm") Integer minTerm, @Param("maxTerm") Integer maxTerm, Pageable pageable);

    /**
     * 查询在指定日期范围内发行的产品
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param pageable  分页参数
     * @return 产品分页列表
     */
    Page<Product> findByIssueDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);

    /**
     * 查询在指定日期范围内到期的产品
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param pageable  分页参数
     * @return 产品分页列表
     */
    Page<Product> findByMaturityDateBetween(LocalDate startDate, LocalDate endDate, Pageable pageable);

    /**
     * 查询可赎回的产品
     *
     * @param pageable 分页参数
     * @return 产品分页列表
     */
    Page<Product> findByRedeemableTrue(Pageable pageable);

    /**
     * 查询推荐产品
     *
     * @param pageable 分页参数
     * @return 产品分页列表
     */
    @Query("SELECT p FROM Product p WHERE p.isRecommended = true AND p.status = 'OPEN_FOR_SALE' ORDER BY p.recommendationIndex DESC")
    Page<Product> findRecommendedProducts(Pageable pageable);

    /**
     * 查询热门产品（根据销售额排序）
     *
     * @param limit 限制数量
     * @return 产品列表
     */
    @Query("SELECT p FROM Product p WHERE p.status = 'OPEN_FOR_SALE' ORDER BY p.soldAmount DESC")
    List<Product> findHotProducts(Pageable pageable);

    /**
     * 查询新发行产品（最近30天内发行）
     *
     * @param pageable 分页参数
     * @return 产品分页列表
     */
    @Query("SELECT p FROM Product p WHERE p.issueDate >= :thirtyDaysAgo AND p.status IN ('OPEN_FOR_SALE', 'SUBSCRIPTION_PERIOD')")
    Page<Product> findNewProducts(@Param("thirtyDaysAgo") LocalDate thirtyDaysAgo, Pageable pageable);

    /**
     * 查询即将到期的产品（30天内到期）
     *
     * @param pageable 分页参数
     * @return 产品分页列表
     */
    @Query("SELECT p FROM Product p WHERE p.maturityDate <= :thirtyDaysLater AND p.maturityDate >= :today AND p.status = 'RUNNING'")
    Page<Product> findSoonToMaturityProducts(@Param("today") LocalDate today, @Param("thirtyDaysLater") LocalDate thirtyDaysLater, Pageable pageable);

    /**
     * 根据多个条件组合查询产品
     *
     * @param productType      产品类型
     * @param riskLevel        风险等级
     * @param minExpectedReturn 最小预期收益率
     * @param maxExpectedReturn 最大预期收益率
     * @param minTerm          最小投资期限
     * @param maxTerm          最大投资期限
     * @param redeemable       是否可赎回
     * @param pageable         分页参数
     * @return 产品分页列表
     */
    @Query("SELECT p FROM Product p WHERE " +
            "(:productType IS NULL OR p.productType = :productType) AND " +
            "(:riskLevel IS NULL OR p.riskLevel = :riskLevel) AND " +
            "(:minExpectedReturn IS NULL OR p.expectedReturn >= :minExpectedReturn) AND " +
            "(:maxExpectedReturn IS NULL OR p.expectedReturn <= :maxExpectedReturn) AND " +
            "(:minTerm IS NULL OR p.investmentTerm >= :minTerm) AND " +
            "(:maxTerm IS NULL OR p.investmentTerm <= :maxTerm) AND " +
            "(:redeemable IS NULL OR p.redeemable = :redeemable) AND " +
            "p.status = 'OPEN_FOR_SALE'")
    Page<Product> findProductsByMultipleConditions(
            @Param("productType") ProductType productType,
            @Param("riskLevel") RiskLevel riskLevel,
            @Param("minExpectedReturn") BigDecimal minExpectedReturn,
            @Param("maxExpectedReturn") BigDecimal maxExpectedReturn,
            @Param("minTerm") Integer minTerm,
            @Param("maxTerm") Integer maxTerm,
            @Param("redeemable") Boolean redeemable,
            Pageable pageable);

    /**
     * 检查产品代码是否已存在
     *
     * @param productCode 产品代码
     * @return 是否存在
     */
    boolean existsByProductCode(String productCode);
}