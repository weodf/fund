package com.citi.wmp.product.dto;

import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.Size;
import java.time.LocalDateTime;

/**
 * 产品标签数据传输对象
 * <p>
 * 用于API接口的请求和响应，包含产品标签的基本信息
 * 
 * @author Wealth Management Platform Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductTagDTO {

    /**
     * 标签ID
     */
    private Long id;

    /**
     * 标签名称
     */
    @NotBlank(message = "标签名称不能为空")
    @Size(min = 1, max = 50, message = "标签名称长度应在1-50个字符之间")
    private String tagName;

    /**
     * 标签类别
     */
    @NotBlank(message = "标签类别不能为空")
    @Size(min = 1, max = 50, message = "标签类别长度应在1-50个字符之间")
    private String tagCategory;

    /**
     * 标签描述
     */
    @Size(max = 500, message = "标签描述不能超过500个字符")
    private String description;

    /**
     * 标签颜色
     */
    @Size(max = 20, message = "标签颜色不能超过20个字符")
    private String color;

    /**
     * 标签图标
     */
    @Size(max = 100, message = "标签图标不能超过100个字符")
    private String icon;

    /**
     * 排序序号
     */
    private Integer sortOrder;

    /**
     * 是否启用
     */
    private Boolean isEnabled;

    /**
     * 关联权重（仅在产品-标签关联中使用）
     */
    private Integer weight;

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