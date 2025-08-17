package com.citi.wmp.product.repository;

import com.citi.wmp.product.entity.ProductNavHistory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

/**
 * 产品净值历史数据访问层接口
 * <p>
 * 提供对产品净值历史实体的基本CRUD操作以及自定义查询方法
 * 
 * @author Wealth Management Platform Team
 */
@Repository
public interface ProductNavHistoryRepository extends JpaRepository<ProductNavHistory, Long> {

    /**
     * 根据产品ID和净值日期查询净值记录
     *
     * @param productId 产品ID
     * @param navDate   净值日期
     * @return 净值记录
     */
    Optional<ProductNavHistory> findByProductIdAndNavDate(Long productId, LocalDate navDate);

    /**
     * 根据产品代码和净值日期查询净值记录
     *
     * @param productCode 产品代码
     * @param navDate     净值日期
     * @return 净值记录
     */
    Optional<ProductNavHistory> findByProductCodeAndNavDate(String productCode, LocalDate navDate);

    /**
     * 根据产品ID查询所有净值历史记录（按日期降序排列）
     *
     * @param productId 产品ID
     * @return 净值历史记录列表
     */
    List<ProductNavHistory> findByProductIdOrderByNavDateDesc(Long productId);

    /**
     * 根据产品代码查询所有净值历史记录（按日期降序排列）
     *
     * @param productCode 产品代码
     * @return 净值历史记录列表
     */
    List<ProductNavHistory> findByProductCodeOrderByNavDateDesc(String productCode);

    /**
     * 根据产品ID和日期范围查询净值历史记录
     *
     * @param productId 产品ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 净值历史记录列表
     */
    List<ProductNavHistory> findByProductIdAndNavDateBetweenOrderByNavDateAsc(Long productId, LocalDate startDate, LocalDate endDate);

    /**
     * 根据产品代码和日期范围查询净值历史记录
     *
     * @param productCode 产品代码
     * @param startDate   开始日期
     * @param endDate     结束日期
     * @return 净值历史记录列表
     */
    List<ProductNavHistory> findByProductCodeAndNavDateBetweenOrderByNavDateAsc(String productCode, LocalDate startDate, LocalDate endDate);

    /**
     * 查询产品最新的净值记录
     *
     * @param productId 产品ID
     * @return 最新净值记录
     */
    @Query("SELECT p FROM ProductNavHistory p WHERE p.productId = :productId ORDER BY p.navDate DESC")
    List<ProductNavHistory> findLatestNavByProductId(@Param("productId") Long productId, Pageable pageable);

    /**
     * 查询产品最新的净值记录
     *
     * @param productCode 产品代码
     * @return 最新净值记录
     */
    @Query("SELECT p FROM ProductNavHistory p WHERE p.productCode = :productCode ORDER BY p.navDate DESC")
    List<ProductNavHistory> findLatestNavByProductCode(@Param("productCode") String productCode, Pageable pageable);

    /**
     * 查询指定日期范围内日涨跌幅最高的产品净值记录
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param pageable  分页参数
     * @return 净值记录分页列表
     */
    @Query("SELECT p FROM ProductNavHistory p WHERE p.navDate BETWEEN :startDate AND :endDate ORDER BY p.dailyReturn DESC")
    Page<ProductNavHistory> findTopDailyReturnProducts(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, Pageable pageable);

    /**
     * 查询指定日期范围内月涨跌幅最高的产品净值记录
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param pageable  分页参数
     * @return 净值记录分页列表
     */
    @Query("SELECT p FROM ProductNavHistory p WHERE p.navDate BETWEEN :startDate AND :endDate ORDER BY p.monthlyReturn DESC")
    Page<ProductNavHistory> findTopMonthlyReturnProducts(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, Pageable pageable);

    /**
     * 查询指定日期范围内年涨跌幅最高的产品净值记录
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param pageable  分页参数
     * @return 净值记录分页列表
     */
    @Query("SELECT p FROM ProductNavHistory p WHERE p.navDate BETWEEN :startDate AND :endDate ORDER BY p.yearlyReturn DESC")
    Page<ProductNavHistory> findTopYearlyReturnProducts(@Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate, Pageable pageable);

    /**
     * 计算产品在指定日期范围内的平均单位净值
     *
     * @param productId 产品ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 平均单位净值
     */
    @Query("SELECT AVG(p.unitNav) FROM ProductNavHistory p WHERE p.productId = :productId AND p.navDate BETWEEN :startDate AND :endDate")
    BigDecimal calculateAverageUnitNav(@Param("productId") Long productId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * 计算产品在指定日期范围内的最高单位净值
     *
     * @param productId 产品ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 最高单位净值
     */
    @Query("SELECT MAX(p.unitNav) FROM ProductNavHistory p WHERE p.productId = :productId AND p.navDate BETWEEN :startDate AND :endDate")
    BigDecimal findMaxUnitNav(@Param("productId") Long productId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * 计算产品在指定日期范围内的最低单位净值
     *
     * @param productId 产品ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 最低单位净值
     */
    @Query("SELECT MIN(p.unitNav) FROM ProductNavHistory p WHERE p.productId = :productId AND p.navDate BETWEEN :startDate AND :endDate")
    BigDecimal findMinUnitNav(@Param("productId") Long productId, @Param("startDate") LocalDate startDate, @Param("endDate") LocalDate endDate);

    /**
     * 检查指定产品在指定日期是否已有净值记录
     *
     * @param productId 产品ID
     * @param navDate   净值日期
     * @return 是否存在
     */
    boolean existsByProductIdAndNavDate(Long productId, LocalDate navDate);

    /**
     * 检查指定产品在指定日期是否已有净值记录
     *
     * @param productCode 产品代码
     * @param navDate     净值日期
     * @return 是否存在
     */
    boolean existsByProductCodeAndNavDate(String productCode, LocalDate navDate);
}