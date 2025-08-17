package com.citi.wmp.product.dto.request;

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

/**
 * 产品净值历史请求对象
 * <p>
 * 用于接收添加或更新产品净值的API请求参数
 * 
 * @author Wealth Management Platform Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductNavHistoryRequest {

    /**
     * 产品代码
     */
    @NotBlank(message = "产品代码不能为空")
    private String productCode;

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
     * 备注
     */
    private String remarks;
}