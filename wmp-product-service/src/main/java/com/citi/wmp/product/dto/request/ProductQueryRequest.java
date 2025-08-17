package com.citi.wmp.product.dto.request;

import com.citi.wmp.product.entity.Product.ProductStatus;
import com.citi.wmp.product.entity.Product.ProductType;
import com.citi.wmp.product.entity.Product.RiskLevel;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 产品查询请求对象
 * <p>
 * 用于接收产品查询的API请求参数，支持多条件组合查询
 * 
 * @author Wealth Management Platform Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductQueryRequest {

    /**
     * 产品代码
     */
    private String productCode;

    /**
     * 产品名称（支持模糊查询）
     */
    private String productName;

    /**
     * 产品类型
     */
    private ProductType productType;

    /**
     * 风险等级
     */
    private RiskLevel riskLevel;

    /**
     * 产品状态
     */
    private ProductStatus status;

    /**
     * 发行机构
     */
    private String issuer;

    /**
     * 最小预期收益率
     */
    private BigDecimal minExpectedReturn;

    /**
     * 最大预期收益率
     */
    private BigDecimal maxExpectedReturn;

    /**
     * 最小投资期限（天）
     */
    private Integer minInvestmentTerm;

    /**
     * 最大投资期限（天）
     */
    private Integer maxInvestmentTerm;

    /**
     * 最小起投金额
     */
    private BigDecimal minInvestmentAmount;

    /**
     * 最大起投金额
     */
    private BigDecimal maxInvestmentAmount;

    /**
     * 发行日期起始
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate issueDateStart;

    /**
     * 发行日期结束
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate issueDateEnd;

    /**
     * 到期日期起始
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate maturityDateStart;

    /**
     * 到期日期结束
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate maturityDateEnd;

    /**
     * 是否可赎回
     */
    private Boolean redeemable;

    /**
     * 是否推荐产品
     */
    private Boolean isRecommended;

    /**
     * 标签ID列表（查询包含任一标签的产品）
     */
    private List<Long> tagIds;

    /**
     * 是否查询热门产品
     */
    private Boolean isHot;

    /**
     * 是否查询新产品（最近30天发行）
     */
    private Boolean isNew;

    /**
     * 是否查询即将到期产品（30天内到期）
     */
    private Boolean isSoonToMaturity;

    /**
     * 排序字段
     * <p>
     * 可选值：expectedReturn（预期收益率）、investmentTerm（投资期限）、
     * issueDate（发行日期）、maturityDate（到期日期）、
     * createdAt（创建时间）、soldAmount（已售规模）
     */
    private String sortBy;

    /**
     * 排序方向
     * <p>
     * 可选值：asc（升序）、desc（降序）
     */
    private String sortDirection;

    /**
     * 页码（从0开始）
     */
    private Integer page;

    /**
     * 每页大小
     */
    private Integer size;
}