package com.citi.wmp.product.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.DecimalMin;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

/**
 * 产品净值历史数据传输对象
 * <p>
 * 用于API接口的请求和响应，包含产品净值历史的基本信息
 * 
 * @author Wealth Management Platform Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductNavHistoryDTO {

    /**
     * 主键ID
     */
    private Long id;

    /**
     * 产品ID
     */
    private Long productId;

    /**
     * 产品代码
     */
    @NotBlank(message = "产品代码不能为空")
    private String productCode;

    /**
     * 产品名称（非持久化字段，仅用于展示）
     */
    private String productName;

    /**
     * 净值日期
     */
    @NotNull(message = "净值日期不能为空")
    @JsonFormat(pattern = "yyyy-MM-dd")
    private LocalDate navDate;

    /**
     * 单位净值
     */
    @NotNull(message = "单位净值不能为空")
    @DecimalMin(value = "0.0", message = "单位净值不能小于0")
    private BigDecimal unitNav;

    /**
     * 累计净值
     */
    @DecimalMin(value = "0.0", message = "累计净值不能小于0")
    private BigDecimal accumulatedNav;

    /**
     * 日涨跌幅
     */
    private BigDecimal dailyReturn;

    /**
     * 周涨跌幅
     */
    private BigDecimal weeklyReturn;

    /**
     * 月涨跌幅
     */
    private BigDecimal monthlyReturn;

    /**
     * 年涨跌幅
     */
    private BigDecimal yearlyReturn;

    /**
     * 成立以来涨跌幅
     */
    private BigDecimal sinceInceptionReturn;

    /**
     * 备注
     */
    private String remarks;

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