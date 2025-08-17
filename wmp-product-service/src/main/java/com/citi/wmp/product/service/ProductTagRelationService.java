package com.citi.wmp.product.service;

import com.citi.wmp.product.dto.ProductTagDTO;
import com.citi.wmp.product.dto.request.ProductTagRelationRequest;

import java.util.List;

/**
 * 产品标签关联服务接口
 * <p>
 * 提供产品与标签关联的业务操作
 * 
 * @author Wealth Management Platform Team
 */
public interface ProductTagRelationService {

    /**
     * 关联产品与标签
     *
     * @param request 产品标签关联请求
     * @return 关联的标签列表
     */
    List<ProductTagDTO> associateProductTags(ProductTagRelationRequest request);

    /**
     * 更新产品标签关联
     *
     * @param request 产品标签关联请求
     * @return 更新后的标签列表
     */
    List<ProductTagDTO> updateProductTagRelations(ProductTagRelationRequest request);

    /**
     * 获取产品关联的标签列表
     *
     * @param productId 产品ID
     * @return 标签列表
     */
    List<ProductTagDTO> getProductTags(Long productId);

    /**
     * 获取标签关联的产品数量
     *
     * @param tagId 标签ID
     * @return 产品数量
     */
    long getTagProductCount(Long tagId);

    /**
     * 删除产品与标签的关联
     *
     * @param productId 产品ID
     * @param tagId     标签ID
     * @return 是否删除成功
     */
    boolean deleteProductTagRelation(Long productId, Long tagId);

    /**
     * 删除产品的所有标签关联
     *
     * @param productId 产品ID
     * @return 是否删除成功
     */
    boolean deleteAllProductTagRelations(Long productId);

    /**
     * 检查产品与标签是否已关联
     *
     * @param productId 产品ID
     * @param tagId     标签ID
     * @return 是否已关联
     */
    boolean isProductTagRelationExists(Long productId, Long tagId);

    /**
     * 获取使用频率最高的标签列表
     *
     * @param limit 限制数量
     * @return 标签列表
     */
    List<ProductTagDTO> getMostUsedTags(int limit);

    /**
     * 根据标签ID获取关联的产品ID列表
     *
     * @param tagId 标签ID
     * @return 产品ID列表
     */
    List<Long> getProductIdsByTagId(Long tagId);

    /**
     * 根据标签ID列表获取关联的产品ID列表（包含任一标签的产品）
     *
     * @param tagIds 标签ID列表
     * @return 产品ID列表
     */
    List<Long> getProductIdsByTagIds(List<Long> tagIds);
}