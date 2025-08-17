package com.citi.wmp.product.entity;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.persistence.*;
import java.time.LocalDateTime;

/**
 * 产品标签关联实体类
 * <p>
 * 用于建立产品和标签之间的多对多关系，一个产品可以有多个标签，一个标签也可以被多个产品使用
 * 
 * @author Wealth Management Platform Team
 */
@Entity
@Table(name = "t_product_tag_relation", indexes = {
        @Index(name = "idx_product_id", columnList = "product_id"),
        @Index(name = "idx_tag_id", columnList = "tag_id"),
        @Index(name = "idx_product_tag", columnList = "product_id,tag_id", unique = true)
})
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductTagRelation {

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
     * 标签ID
     */
    @Column(name = "tag_id", nullable = false)
    private Long tagId;

    /**
     * 关联权重
     * <p>
     * 表示该标签对该产品的重要程度，用于排序和推荐算法
     */
    @Column(name = "weight")
    private Integer weight;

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
        if (this.weight == null) {
            this.weight = 1;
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