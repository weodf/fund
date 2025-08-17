package com.citi.wmp.product.dto.request;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import javax.validation.constraints.Min;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 产品标签关联请求对象
 * <p>
 * 用于接收管理产品与标签关联关系的API请求参数
 * 
 * @author Wealth Management Platform Team
 */
@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class ProductTagRelationRequest {

    /**
     * 产品ID
     */
    @NotNull(message = "产品ID不能为空")
    private Long productId;

    /**
     * 标签ID列表
     */
    @NotNull(message = "标签ID列表不能为空")
    private List<TagRelationItem> tagItems;

    /**
     * 标签关联项
     * <p>
     * 包含标签ID和关联权重
     */
    @Data
    @Builder
    @NoArgsConstructor
    @AllArgsConstructor
    public static class TagRelationItem {
        
        /**
         * 标签ID
         */
        @NotNull(message = "标签ID不能为空")
        private Long tagId;
        
        /**
         * 关联权重
         */
        @Min(value = 0, message = "关联权重不能小于0")
        private Integer weight;
    }
}