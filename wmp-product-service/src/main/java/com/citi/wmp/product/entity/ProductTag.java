package com.citi.wmp.product.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 产品标签实体类
 * <p>
 * 用于对产品进行分类和标记，便于：
 * 1. 产品分类：按照不同维度对产品进行分类
 * 2. 产品筛选：客户可以根据标签快速筛选产品
 * 3. 产品推荐：系统可以根据标签进行个性化推荐
 * 
 * @author Wealth Management Platform Team
 */
@Entity
@Table(name = "t_product_tag", indexes = {
        @Index(name = "idx_tag_name", columnList = "tag_name"),
        @Index(name = "idx_tag_category", columnList = "tag_category")
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductTag {

    /**
     * 主键ID
     */
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    /**
     * 标签名称
     * <p>
     * 如："高收益"、"低风险"、"短期"、"长期"、"固定收益"、"浮动收益"等
     */
    @Column(name = "tag_name", nullable = false, length = 50)
    private String tagName;

    /**
     * 标签类别
     * <p>
     * 标签的分类，如："风险等级"、"投资期限"、"收益类型"、"投资策略"、"投资区域"等
     */
    @Column(name = "tag_category", nullable = false, length = 50)
    private String tagCategory;

    /**
     * 标签描述
     * <p>
     * 对标签的详细描述
     */
    @Column(name = "description", length = 500)
    private String description;

    /**
     * 标签颜色
     * <p>
     * 用于前端展示的颜色代码，如："#FF5733"
     */
    @Column(name = "color", length = 20)
    private String color;

    /**
     * 标签图标
     * <p>
     * 用于前端展示的图标代码或URL
     */
    @Column(name = "icon", length = 100)
    private String icon;

    /**
     * 排序序号
     * <p>
     * 用于前端展示时的排序
     */
    @Column(name = "sort_order")
    private Integer sortOrder;

    /**
     * 是否启用
     * <p>
     * 标签是否可用
     */
    @Column(name = "is_enabled", nullable = false)
    private Boolean isEnabled;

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
        if (this.isEnabled == null) {
            this.isEnabled = true;
        }
        if (this.sortOrder == null) {
            this.sortOrder = 0;
        }
    }

    /**
     * 实体更新前的操作
     */
    @PreUpdate
    public void preUpdate() {
        this.updatedAt = LocalDateTime.now();
    }
}