package com.citi.wmp.product.dto.request;

import com.citi.wmp.product.entity.Product.ProductStatus;
import com.citi.wmp.product.entity.Product.ProductType;
import com.citi.wmp.product.entity.Product.RiskLevel;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.*;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 更新产品请求对象
 * <p>
 * 用于接收更新产品的API请求参数
 * 
 * @author Wealth Management Platform Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class UpdateProductRequest {

    /**
     * 产品ID
     */
    @NotNull(message = "产品ID不能为空")
    private Long id;

    /**
     * 产品名称
     */
    @Size(min = 2, max = 100, message = "产品名称长度应在2-100个字符之间")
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
     * 产品简介
     */
    @Size(max = 500, message = "产品简介不能超过500个字符")
    private String summary;

    /**
     * 产品详情
     */
    private String description;

    /**
     * 发行机构
     */
    private String issuer;

    /**
     * 管理人
     */
    private String manager;

    /**
     * 托管人
     */
    private String custodian;

    /**
     * 预期收益率（百分比）
     */
    @DecimalMin(value = "0.0", message = "预期收益率不能小于0")
    @DecimalMax(value = "100.0", message = "预期收益率不能大于100")
    private BigDecimal expectedReturn;

    /**
     * 单位净值
     */
    @DecimalMin(value = "0.0", message = "单位净值不能小于0")
    private BigDecimal unitNav;

    /**
     * 累计净值
     */
    @DecimalMin(value = "0.0", message = "累计净值不能小于0")
    private BigDecimal accumulatedNav;

    /**
     * 投资期限（天）
     */
    @Min(value = 0, message = "投资期限不能小于0")
    private Integer investmentTerm;

    /**
     * 起投金额
     */
    @DecimalMin(value = "0.0", message = "起投金额不能小于0")
    private BigDecimal minInvestmentAmount;

    /**
     * 递增金额
     */
    @DecimalMin(value = "0.0", message = "递增金额不能小于0")
    private BigDecimal incrementalAmount;

    /**
     * 发行规模
     */
    @DecimalMin(value = "0.0", message = "发行规模不能小于0")
    private BigDecimal issueSize;

    /**
     * 已售规模
     */
    @DecimalMin(value = "0.0", message = "已售规模不能小于0")
    private BigDecimal soldAmount;

    /**
     * 发行日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate issueDate;

    /**
     * 认购起始日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate subscriptionStartDate;

    /**
     * 认购结束日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate subscriptionEndDate;

    /**
     * 产品成立日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate establishmentDate;

    /**
     * 产品到期日期
     */
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate maturityDate;

    /**
     * 是否可赎回
     */
    private Boolean redeemable;

    /**
     * 赎回规则
     */
    private String redemptionRules;

    /**
     * 收益分配方式
     */
    private String distributionMethod;

    /**
     * 费率结构
     */
    private String feeStructure;

    /**
     * 是否推荐产品
     */
    private Boolean isRecommended;

    /**
     * 推荐指数（1-100）
     */
    @Min(value = 0, message = "推荐指数不能小于0")
    @Max(value = 100, message = "推荐指数不能大于100")
    private Integer recommendationIndex;

    /**
     * 产品标签ID列表
     * <p>
     * 如果提供，将替换现有的标签关联
     */
    private List<Long> tagIds;
}