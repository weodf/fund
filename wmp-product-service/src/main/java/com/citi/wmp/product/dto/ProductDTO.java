package com.citi.wmp.product.dto;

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
import java.time.LocalDateTime;
import java.util.List;

/**
 * 产品数据传输对象
 * <p>
 * 用于API接口的请求和响应，包含产品的基本信息
 * 
 * @author Wealth Management Platform Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductDTO {

    /**
     * 产品ID
     */
    private Long id;

    /**
     * 产品代码
     * <p>
     * 产品的唯一标识符，格式如：WMP2023001
     */
    @NotBlank(message = "产品代码不能为空")
    @Pattern(regexp = "^[A-Za-z0-9]{5,32}$", message = "产品代码格式不正确，应为5-32位字母数字组合")
    private String productCode;

    /**
     * 产品名称
     */
    @NotBlank(message = "产品名称不能为空")
    @Size(min = 2, max = 100, message = "产品名称长度应在2-100个字符之间")
    private String productName;

    /**
     * 产品类型
     */
    @NotNull(message = "产品类型不能为空")
    private ProductType productType;

    /**
     * 风险等级
     */
    @NotNull(message = "风险等级不能为空")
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
    @NotBlank(message = "发行机构不能为空")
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
     * 最新单位净值
     */
    @DecimalMin(value = "0.0", message = "单位净值不能小于0")
    private BigDecimal unitNav;

    /**
     * 最新累计净值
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
     * 产品标签列表
     */
    private List<ProductTagDTO> tags;

    /**
     * 创建时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime createdAt;

    /**
     * 更新时间
     */
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")
    private LocalDateTime updatedAt;
}