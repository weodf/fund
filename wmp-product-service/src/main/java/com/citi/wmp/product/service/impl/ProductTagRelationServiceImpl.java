package com.citi.wmp.product.service.impl;

import com.citi.wmp.common.exception.BusinessException;
import com.citi.wmp.product.dto.ProductTagDTO;
import com.citi.wmp.product.dto.request.ProductTagRelationRequest;
import com.citi.wmp.product.entity.ProductTag;
import com.citi.wmp.product.entity.ProductTagRelation;
import com.citi.wmp.product.mapper.ProductMapper;
import com.citi.wmp.product.repository.ProductRepository;
import com.citi.wmp.product.repository.ProductTagRelationRepository;
import com.citi.wmp.product.repository.ProductTagRepository;
import com.citi.wmp.product.service.ProductTagRelationService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 产品标签关联服务实现类
 * <p>
 * 实现产品与标签关联的业务操作
 * 
 * @author Wealth Management Platform Team
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ProductTagRelationServiceImpl implements ProductTagRelationService {

    private final ProductTagRelationRepository tagRelationRepository;
    private final ProductTagRepository tagRepository;
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    /**
     * 关联产品与标签
     *
     * @param request 产品标签关联请求
     * @return 关联的标签列表
     */
    @Override
    @Transactional
    @CacheEvict(value = "productTags", key = "#request.productId")
    public List<ProductTagDTO> associateProductTags(ProductTagRelationRequest request) {
        // 检查产品是否存在
        if (!productRepository.existsById(request.getProductId())) {
            throw BusinessException.notFound("产品不存在: " + request.getProductId());
        }

        // 检查标签是否存在
        if (request.getTagIds() == null || request.getTagIds().isEmpty()) {
            throw BusinessException.badRequest("标签ID列表不能为空");
        }

        List<ProductTagRelation> relations = new ArrayList<>();
        for (Long tagId : request.getTagIds()) {
            // 检查标签是否存在
            if (!tagRepository.existsById(tagId)) {
                log.warn("Tag not found: {}", tagId);
                continue;
            }

            // 检查关联是否已存在
            if (tagRelationRepository.existsByProductIdAndTagId(request.getProductId(), tagId)) {
                log.warn("Relation already exists: product={}, tag={}", request.getProductId(), tagId);
                continue;
            }

            // 创建关联关系
            ProductTagRelation relation = ProductTagRelation.builder()
                    .productId(request.getProductId())
                    .tagId(tagId)
                    .weight(1) // 默认权重为1
                    .build();
            relations.add(relation);
        }

        // 批量保存关联关系
        if (!relations.isEmpty()) {
            tagRelationRepository.saveAll(relations);
            log.info("Associated product {} with {} tags", request.getProductId(), relations.size());
        }

        // 查询产品关联的所有标签
        return getProductTags(request.getProductId());
    }

    /**
     * 更新产品标签关联
     *
     * @param request 产品标签关联请求
     * @return 更新后的标签列表
     */
    @Override
    @Transactional
    @CacheEvict(value = "productTags", key = "#request.productId")
    public List<ProductTagDTO> updateProductTagRelations(ProductTagRelationRequest request) {
        // 检查产品是否存在
        if (!productRepository.existsById(request.getProductId())) {
            throw BusinessException.notFound("产品不存在: " + request.getProductId());
        }

        // 删除现有关联
        tagRelationRepository.deleteAllByProductId(request.getProductId());
        log.info("Deleted all tag relations for product {}", request.getProductId());

        // 如果标签ID列表为空，则直接返回空列表
        if (request.getTagIds() == null || request.getTagIds().isEmpty()) {
            return new ArrayList<>();
        }

        // 创建新关联
        List<ProductTagRelation> relations = new ArrayList<>();
        for (Long tagId : request.getTagIds()) {
            // 检查标签是否存在
            if (!tagRepository.existsById(tagId)) {
                log.warn("Tag not found: {}", tagId);
                continue;
            }

            // 创建关联关系
            ProductTagRelation relation = ProductTagRelation.builder()
                    .productId(request.getProductId())
                    .tagId(tagId)
                    .weight(1) // 默认权重为1
                    .build();
            relations.add(relation);
        }

        // 批量保存关联关系
        if (!relations.isEmpty()) {
            tagRelationRepository.saveAll(relations);
            log.info("Updated product {} with {} tags", request.getProductId(), relations.size());
        }

        // 查询产品关联的所有标签
        return getProductTags(request.getProductId());
    }

    /**
     * 获取产品关联的标签列表
     *
     * @param productId 产品ID
     * @return 标签列表
     */
    @Override
    @Cacheable(value = "productTags", key = "#productId")
    public List<ProductTagDTO> getProductTags(Long productId) {
        // 检查产品是否存在
        if (!productRepository.existsById(productId)) {
            throw BusinessException.notFound("产品不存在: " + productId);
        }

        // 查询产品关联的标签ID
        List<ProductTagRelation> relations = tagRelationRepository.findByProductId(productId);
        if (relations.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询标签详细信息
        List<Long> tagIds = relations.stream()
                .map(ProductTagRelation::getTagId)
                .collect(Collectors.toList());
        List<ProductTag> tags = tagRepository.findByIdIn(tagIds);

        // 转换为DTO并设置权重
        return tags.stream()
                .map(tag -> {
                    ProductTagDTO tagDTO = productMapper.toTagDTO(tag);
                    // 查找关联权重
                    Optional<ProductTagRelation> relation = relations.stream()
                            .filter(r -> r.getTagId().equals(tag.getId()))
                            .findFirst();
                    relation.ifPresent(r -> tagDTO.setWeight(r.getWeight()));
                    return tagDTO;
                })
                .collect(Collectors.toList());
    }

    /**
     * 获取标签关联的产品数量
     *
     * @param tagId 标签ID
     * @return 产品数量
     */
    @Override
    public long getTagProductCount(Long tagId) {
        // 检查标签是否存在
        if (!tagRepository.existsById(tagId)) {
            throw BusinessException.notFound("标签不存在: " + tagId);
        }

        // 查询关联数量
        return tagRelationRepository.countByTagId(tagId);
    }

    /**
     * 删除产品与标签的关联
     *
     * @param productId 产品ID
     * @param tagId     标签ID
     * @return 是否删除成功
     */
    @Override
    @Transactional
    @CacheEvict(value = "productTags", key = "#productId")
    public boolean deleteProductTagRelation(Long productId, Long tagId) {
        // 检查关联是否存在
        if (!tagRelationRepository.existsByProductIdAndTagId(productId, tagId)) {
            throw BusinessException.notFound("产品与标签的关联不存在");
        }

        // 删除关联
        tagRelationRepository.deleteByProductIdAndTagId(productId, tagId);
        log.info("Deleted tag relation: product={}, tag={}", productId, tagId);

        return true;
    }

    /**
     * 删除产品的所有标签关联
     *
     * @param productId 产品ID
     * @return 是否删除成功
     */
    @Override
    @Transactional
    @CacheEvict(value = "productTags", key = "#productId")
    public boolean deleteAllProductTagRelations(Long productId) {
        // 检查产品是否存在
        if (!productRepository.existsById(productId)) {
            throw BusinessException.notFound("产品不存在: " + productId);
        }

        // 删除所有关联
        tagRelationRepository.deleteAllByProductId(productId);
        log.info("Deleted all tag relations for product {}", productId);

        return true;
    }

    /**
     * 检查产品与标签是否已关联
     *
     * @param productId 产品ID
     * @param tagId     标签ID
     * @return 是否已关联
     */
    @Override
    public boolean isProductTagRelationExists(Long productId, Long tagId) {
        return tagRelationRepository.existsByProductIdAndTagId(productId, tagId);
    }

    /**
     * 获取使用频率最高的标签列表
     *
     * @param limit 限制数量
     * @return 标签列表
     */
    @Override
    @Cacheable(value = "mostUsedTags", key = "#limit")
    public List<ProductTagDTO> getMostUsedTags(int limit) {
        // 查询使用频率最高的标签ID列表
        List<Long> tagIds = tagRelationRepository.findMostUsedTagIds(limit);
        if (tagIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询标签详细信息
        List<ProductTag> tags = tagRepository.findByIdIn(tagIds);

        // 按照使用频率排序
        List<ProductTag> sortedTags = new ArrayList<>();
        for (Long tagId : tagIds) {
            tags.stream()
                    .filter(tag -> tag.getId().equals(tagId))
                    .findFirst()
                    .ifPresent(sortedTags::add);
        }

        // 转换为DTO并返回
        return sortedTags.stream()
                .map(productMapper::toTagDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据标签ID获取关联的产品ID列表
     *
     * @param tagId 标签ID
     * @return 产品ID列表
     */
    @Override
    public List<Long> getProductIdsByTagId(Long tagId) {
        // 检查标签是否存在
        if (!tagRepository.existsById(tagId)) {
            throw BusinessException.notFound("标签不存在: " + tagId);
        }

        // 查询关联的产品ID
        return tagRelationRepository.findByTagId(tagId).stream()
                .map(ProductTagRelation::getProductId)
                .collect(Collectors.toList());
    }

    /**
     * 根据标签ID列表获取关联的产品ID列表（包含任一标签的产品）
     *
     * @param tagIds 标签ID列表
     * @return 产品ID列表
     */
    @Override
    public List<Long> getProductIdsByTagIds(List<Long> tagIds) {
        if (tagIds == null || tagIds.isEmpty()) {
            return new ArrayList<>();
        }

        // 查询关联的产品ID
        return tagRelationRepository.findByTagIdIn(tagIds).stream()
                .map(ProductTagRelation::getProductId)
                .distinct() // 去重
                .collect(Collectors.toList());
    }
}