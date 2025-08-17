package com.citi.wmp.product.service.impl;

import com.citi.wmp.common.exception.BusinessException;
import com.citi.wmp.product.dto.ProductTagDTO;
import com.citi.wmp.product.dto.request.ProductTagRequest;
import com.citi.wmp.product.entity.ProductTag;
import com.citi.wmp.product.mapper.ProductMapper;
import com.citi.wmp.product.repository.ProductTagRelationRepository;
import com.citi.wmp.product.repository.ProductTagRepository;
import com.citi.wmp.product.service.ProductTagService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.data.jpa.domain.Specification;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.util.StringUtils;

import javax.persistence.criteria.Predicate;
import java.util.ArrayList;
import java.util.List;
import java.util.stream.Collectors;

/**
 * 产品标签服务实现类
 * <p>
 * 实现产品标签相关的业务操作
 * 
 * @author Wealth Management Platform Team
 */
@Service
@Slf4j
@RequiredArgsConstructor
public class ProductTagServiceImpl implements ProductTagService {

    private final ProductTagRepository tagRepository;
    private final ProductTagRelationRepository tagRelationRepository;
    private final ProductMapper productMapper;

    /**
     * 创建产品标签
     *
     * @param request 创建标签请求
     * @return 创建的标签信息
     */
    @Override
    @Transactional
    public ProductTagDTO createTag(ProductTagRequest request) {
        // 检查同一类别下是否已存在相同名称的标签
        if (isTagNameExistsInCategory(request.getName(), request.getCategory())) {
            throw BusinessException.badRequest("同一类别下已存在相同名称的标签: " + request.getName());
        }

        // 创建标签实体
        ProductTag tag = ProductTag.builder()
                .name(request.getName())
                .category(request.getCategory())
                .description(request.getDescription())
                .color(request.getColor())
                .icon(request.getIcon())
                .sortOrder(request.getSortOrder() != null ? request.getSortOrder() : 0)
                .enabled(request.getEnabled() != null ? request.getEnabled() : true)
                .build();

        // 保存标签
        ProductTag savedTag = tagRepository.save(tag);
        log.info("Created tag: {}, category: {}", savedTag.getName(), savedTag.getCategory());

        // 转换为DTO并返回
        return productMapper.toTagDTO(savedTag);
    }

    /**
     * 更新产品标签
     *
     * @param id      标签ID
     * @param request 更新标签请求
     * @return 更新后的标签信息
     */
    @Override
    @Transactional
    @CacheEvict(value = "productTags", key = "#id")
    public ProductTagDTO updateTag(Long id, ProductTagRequest request) {
        // 查询标签
        ProductTag tag = tagRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("标签不存在: " + id));

        // 检查名称和类别是否变更，如果变更则检查是否与现有标签冲突
        if (StringUtils.hasText(request.getName()) && !request.getName().equals(tag.getName()) ||
            StringUtils.hasText(request.getCategory()) && !request.getCategory().equals(tag.getCategory())) {
            String newName = StringUtils.hasText(request.getName()) ? request.getName() : tag.getName();
            String newCategory = StringUtils.hasText(request.getCategory()) ? request.getCategory() : tag.getCategory();
            if (isTagNameExistsInCategory(newName, newCategory)) {
                throw BusinessException.badRequest("同一类别下已存在相同名称的标签: " + newName);
            }
        }

        // 更新标签信息
        if (StringUtils.hasText(request.getName())) {
            tag.setName(request.getName());
        }
        if (StringUtils.hasText(request.getCategory())) {
            tag.setCategory(request.getCategory());
        }
        if (request.getDescription() != null) {
            tag.setDescription(request.getDescription());
        }
        if (StringUtils.hasText(request.getColor())) {
            tag.setColor(request.getColor());
        }
        if (StringUtils.hasText(request.getIcon())) {
            tag.setIcon(request.getIcon());
        }
        if (request.getSortOrder() != null) {
            tag.setSortOrder(request.getSortOrder());
        }
        if (request.getEnabled() != null) {
            tag.setEnabled(request.getEnabled());
        }

        // 保存更新后的标签
        ProductTag updatedTag = tagRepository.save(tag);
        log.info("Updated tag: {}, category: {}", updatedTag.getName(), updatedTag.getCategory());

        // 转换为DTO并返回
        return productMapper.toTagDTO(updatedTag);
    }

    /**
     * 根据ID查询标签
     *
     * @param id 标签ID
     * @return 标签信息
     */
    @Override
    @Cacheable(value = "productTags", key = "#id")
    public ProductTagDTO getTagById(Long id) {
        ProductTag tag = tagRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("标签不存在: " + id));
        return productMapper.toTagDTO(tag);
    }

    /**
     * 查询所有标签
     *
     * @param enabled 是否只查询启用的标签，null表示查询所有
     * @return 标签列表
     */
    @Override
    @Cacheable(value = "allProductTags", key = "#enabled")
    public List<ProductTagDTO> getAllTags(Boolean enabled) {
        List<ProductTag> tags;
        if (enabled != null) {
            tags = tagRepository.findByEnabled(enabled, Sort.by(Direction.ASC, "category", "sortOrder", "name"));
        } else {
            tags = tagRepository.findAll(Sort.by(Direction.ASC, "category", "sortOrder", "name"));
        }
        return tags.stream()
                .map(productMapper::toTagDTO)
                .collect(Collectors.toList());
    }

    /**
     * 根据类别查询标签
     *
     * @param category 标签类别
     * @param enabled  是否只查询启用的标签，null表示查询所有
     * @return 标签列表
     */
    @Override
    @Cacheable(value = "productTagsByCategory", key = "#category + '_' + #enabled")
    public List<ProductTagDTO> getTagsByCategory(String category, Boolean enabled) {
        List<ProductTag> tags;
        if (enabled != null) {
            tags = tagRepository.findByCategoryAndEnabled(category, enabled, 
                    Sort.by(Direction.ASC, "sortOrder", "name"));
        } else {
            tags = tagRepository.findByCategory(category, Sort.by(Direction.ASC, "sortOrder", "name"));
        }
        return tags.stream()
                .map(productMapper::toTagDTO)
                .collect(Collectors.toList());
    }

    /**
     * 分页查询标签
     *
     * @param category 标签类别，可为null
     * @param name     标签名称，可为null，支持模糊查询
     * @param enabled  是否启用，可为null
     * @param page     页码，从0开始
     * @param size     每页大小
     * @return 标签分页列表
     */
    @Override
    public Page<ProductTagDTO> queryTags(String category, String name, Boolean enabled, int page, int size) {
        // 构建查询条件
        Specification<ProductTag> spec = (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 标签类别
            if (StringUtils.hasText(category)) {
                predicates.add(cb.equal(root.get("category"), category));
            }

            // 标签名称（模糊查询）
            if (StringUtils.hasText(name)) {
                predicates.add(cb.like(root.get("name"), "%" + name + "%"));
            }

            // 是否启用
            if (enabled != null) {
                predicates.add(cb.equal(root.get("enabled"), enabled));
            }

            return cb.and(predicates.toArray(new Predicate[0]));
        };

        // 构建分页和排序
        Pageable pageable = PageRequest.of(page, size, Sort.by(Direction.ASC, "category", "sortOrder", "name"));

        // 执行查询
        Page<ProductTag> tagPage = tagRepository.findAll(spec, pageable);

        // 转换为DTO并返回
        return tagPage.map(productMapper::toTagDTO);
    }

    /**
     * 删除标签
     *
     * @param id 标签ID
     * @return 是否删除成功
     */
    @Override
    @Transactional
    @CacheEvict(value = {"productTags", "allProductTags", "productTagsByCategory"}, allEntries = true)
    public boolean deleteTag(Long id) {
        // 查询标签
        ProductTag tag = tagRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("标签不存在: " + id));

        // 检查标签是否被产品使用
        long relationCount = tagRelationRepository.countByTagId(id);
        if (relationCount > 0) {
            throw BusinessException.badRequest("标签正在被" + relationCount + "个产品使用，无法删除");
        }

        // 删除标签
        tagRepository.delete(tag);
        log.info("Deleted tag: {}, category: {}", tag.getName(), tag.getCategory());

        return true;
    }

    /**
     * 启用或禁用标签
     *
     * @param id      标签ID
     * @param enabled 是否启用
     * @return 更新后的标签信息
     */
    @Override
    @Transactional
    @CacheEvict(value = {"productTags", "allProductTags", "productTagsByCategory"}, allEntries = true)
    public ProductTagDTO enableTag(Long id, boolean enabled) {
        // 查询标签
        ProductTag tag = tagRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("标签不存在: " + id));

        // 更新启用状态
        tag.setEnabled(enabled);
        ProductTag updatedTag = tagRepository.save(tag);
        log.info("Updated tag enabled status: {}, enabled: {}", tag.getName(), enabled);

        // 转换为DTO并返回
        return productMapper.toTagDTO(updatedTag);
    }

    /**
     * 查询所有标签类别
     *
     * @param enabled 是否只查询启用的标签的类别，null表示查询所有
     * @return 标签类别列表
     */
    @Override
    @Cacheable(value = "productTagCategories", key = "#enabled")
    public List<String> getAllCategories(Boolean enabled) {
        if (enabled != null) {
            return tagRepository.findAllCategoriesByEnabled(enabled);
        } else {
            return tagRepository.findAllCategories();
        }
    }

    /**
     * 查询使用频率最高的标签
     *
     * @param limit 限制数量
     * @return 标签列表
     */
    @Override
    @Cacheable(value = "mostUsedProductTags", key = "#limit")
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
     * 检查标签名称是否已存在于指定类别中
     *
     * @param name     标签名称
     * @param category 标签类别
     * @return 是否存在
     */
    @Override
    public boolean isTagNameExistsInCategory(String name, String category) {
        return tagRepository.existsByNameAndCategory(name, category);
    }
}