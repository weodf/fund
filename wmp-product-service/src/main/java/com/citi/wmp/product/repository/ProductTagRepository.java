package com.citi.wmp.product.repository;

import com.citi.wmp.product.entity.ProductTag;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 产品标签数据访问层接口
 * <p>
 * 提供对产品标签实体的基本CRUD操作以及自定义查询方法
 * 
 * @author Wealth Management Platform Team
 */
@Repository
public interface ProductTagRepository extends JpaRepository<ProductTag, Long> {

    /**
     * 根据标签名称查询标签
     *
     * @param tagName 标签名称
     * @return 标签信息
     */
    Optional<ProductTag> findByTagName(String tagName);

    /**
     * 根据标签名称（模糊匹配）查询标签
     *
     * @param tagName  标签名称
     * @param pageable 分页参数
     * @return 标签分页列表
     */
    Page<ProductTag> findByTagNameContaining(String tagName, Pageable pageable);

    /**
     * 根据标签类别查询标签
     *
     * @param tagCategory 标签类别
     * @return 标签列表
     */
    List<ProductTag> findByTagCategory(String tagCategory);

    /**
     * 根据标签类别查询标签（分页）
     *
     * @param tagCategory 标签类别
     * @param pageable    分页参数
     * @return 标签分页列表
     */
    Page<ProductTag> findByTagCategory(String tagCategory, Pageable pageable);

    /**
     * 根据标签类别（模糊匹配）查询标签
     *
     * @param tagCategory 标签类别
     * @param pageable    分页参数
     * @return 标签分页列表
     */
    Page<ProductTag> findByTagCategoryContaining(String tagCategory, Pageable pageable);

    /**
     * 查询所有启用的标签
     *
     * @return 标签列表
     */
    List<ProductTag> findByIsEnabledTrue();

    /**
     * 查询所有启用的标签（分页）
     *
     * @param pageable 分页参数
     * @return 标签分页列表
     */
    Page<ProductTag> findByIsEnabledTrue(Pageable pageable);

    /**
     * 根据标签类别查询所有启用的标签
     *
     * @param tagCategory 标签类别
     * @return 标签列表
     */
    List<ProductTag> findByTagCategoryAndIsEnabledTrue(String tagCategory);

    /**
     * 查询所有标签类别
     *
     * @return 标签类别列表
     */
    @Query("SELECT DISTINCT p.tagCategory FROM ProductTag p")
    List<String> findAllTagCategories();

    /**
     * 查询所有启用的标签类别
     *
     * @return 标签类别列表
     */
    @Query("SELECT DISTINCT p.tagCategory FROM ProductTag p WHERE p.isEnabled = true")
    List<String> findAllEnabledTagCategories();

    /**
     * 根据多个标签ID查询标签
     *
     * @param tagIds 标签ID列表
     * @return 标签列表
     */
    List<ProductTag> findByIdIn(List<Long> tagIds);

    /**
     * 根据标签名称和类别查询标签
     *
     * @param tagName     标签名称
     * @param tagCategory 标签类别
     * @return 标签信息
     */
    Optional<ProductTag> findByTagNameAndTagCategory(String tagName, String tagCategory);

    /**
     * 检查标签名称是否已存在
     *
     * @param tagName 标签名称
     * @return 是否存在
     */
    boolean existsByTagName(String tagName);

    /**
     * 检查标签名称和类别组合是否已存在
     *
     * @param tagName     标签名称
     * @param tagCategory 标签类别
     * @return 是否存在
     */
    boolean existsByTagNameAndTagCategory(String tagName, String tagCategory);

    /**
     * 根据标签名称列表查询标签
     *
     * @param tagNames 标签名称列表
     * @return 标签列表
     */
    List<ProductTag> findByTagNameIn(List<String> tagNames);

    /**
     * 根据标签类别和名称列表查询标签
     *
     * @param tagCategory 标签类别
     * @param tagNames    标签名称列表
     * @return 标签列表
     */
    List<ProductTag> findByTagCategoryAndTagNameIn(String tagCategory, List<String> tagNames);

    /**
     * 查询使用频率最高的标签
     *
     * @param limit 限制数量
     * @return 标签列表
     */
    @Query(value = "SELECT pt.* FROM t_product_tag pt " +
            "JOIN (SELECT tag_id, COUNT(*) as usage_count FROM t_product_tag_relation GROUP BY tag_id) ptr " +
            "ON pt.id = ptr.tag_id " +
            "WHERE pt.is_enabled = true " +
            "ORDER BY ptr.usage_count DESC LIMIT :limit", nativeQuery = true)
    List<ProductTag> findMostUsedTags(@Param("limit") int limit);
}