package com.citi.wmp.product.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 产品净值历史实体类
 * <p>
 * 记录产品净值的历史变化，用于：
 * 1. 净值走势分析：展示产品净值的历史走势
 * 2. 收益率计算：基于历史净值计算产品的历史收益率
 * 3. 业绩比较：与其他产品或基准进行比较
 * 
 * @author Wealth Management Platform Team
 */
@Entity
@Table(name = "t_product_nav_history", indexes = {
        @Index(name = "idx_product_code_nav_date", columnList = "product_code,nav_date", unique = true)
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductNavHistory {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 产品ID
     */
    @Column(name = "product_id", nullable = false)
    private Long productId;

    /**
     * 产品代码
     */
    @Column(name = "product_code", nullable = false, length = 32)
    private String productCode;

    /**
     * 净值日期
     */
    @Column(name = "nav_date", nullable = false)
    private LocalDate navDate;

    /**
     * 单位净值
     * <p>
     * 当日的单位净值
     */
    @Column(name = "unit_nav", nullable = false, precision = 19, scale = 6)
    private BigDecimal unitNav;

    /**
     * 累计净值
     * <p>
     * 考虑分红等因素的累计净值
     */
    @Column(name = "accumulated_nav", precision = 19, scale = 6)
    private BigDecimal accumulatedNav;

    /**
     * 日涨跌幅
     * <p>
     * 相对于前一日的涨跌幅，百分比
     */
    @Column(name = "daily_return", precision = 10, scale = 4)
    private BigDecimal dailyReturn;

    /**
     * 周涨跌幅
     * <p>
     * 相对于一周前的涨跌幅，百分比
     */
    @Column(name = "weekly_return", precision = 10, scale = 4)
    private BigDecimal weeklyReturn;

    /**
     * 月涨跌幅
     * <p>
     * 相对于一个月前的涨跌幅，百分比
     */
    @Column(name = "monthly_return", precision = 10, scale = 4)
    private BigDecimal monthlyReturn;

    /**
     * 年涨跌幅
     * <p>
     * 相对于一年前的涨跌幅，百分比
     */
    @Column(name = "yearly_return", precision = 10, scale = 4)
    private BigDecimal yearlyReturn;

    /**
     * 成立以来涨跌幅
     * <p>
     * 相对于产品成立日的涨跌幅，百分比
     */
    @Column(name = "since_inception_return", precision = 10, scale = 4)
    private BigDecimal sinceInceptionReturn;

    /**
     * 备注
     * <p>
     * 净值变动的相关说明，如分红、拆分等
     */
    @Column(name = "remarks", length = 500)
    private String remarks;

    /**
     * 创建时间
     */
    @Column(name = "created_at")
    private LocalDateTime createdAt;

    /**
     * 创建人
     */
    @Column(name = "created_by", length = 64)
    private String createdBy;

    /**
     * 更新时间
     */
    @Column(name = "updated_at")
    private LocalDateTime updatedAt;

    /**
     * 更新人
     */
    @Column(name = "updated_by", length = 64)
    private String updatedBy;

    /**
     * 实体创建前的操作
     */
    @PrePersist
    public void prePersist() {
        LocalDateTime now = LocalDateTime.now();
        this.createdAt = now;
        this.updatedAt = now;
    }

    /**
     * 实体更新前的操作
     */
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}