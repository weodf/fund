package com.citi.wmp.product.repository;

import com.citi.wmp.product.entity.ProductTagRelation;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

/**
 * 产品标签关联数据访问层接口
 * <p>
 * 提供对产品标签关联实体的基本CRUD操作以及自定义查询方法
 * 
 * @author Wealth Management Platform Team
 */
@Repository
public interface ProductTagRelationRepository extends JpaRepository<ProductTagRelation, Long> {

    /**
     * 根据产品ID查询所有关联的标签关系
     *
     * @param productId 产品ID
     * @return 标签关联关系列表
     */
    List<ProductTagRelation> findByProductId(Long productId);

    /**
     * 根据标签ID查询所有关联的产品关系
     *
     * @param tagId 标签ID
     * @return 产品关联关系列表
     */
    List<ProductTagRelation> findByTagId(Long tagId);

    /**
     * 根据产品ID和标签ID查询关联关系
     *
     * @param productId 产品ID
     * @param tagId     标签ID
     * @return 关联关系
     */
    Optional<ProductTagRelation> findByProductIdAndTagId(Long productId, Long tagId);

    /**
     * 根据产品ID列表查询所有关联的标签关系
     *
     * @param productIds 产品ID列表
     * @return 标签关联关系列表
     */
    List<ProductTagRelation> findByProductIdIn(List<Long> productIds);

    /**
     * 根据标签ID列表查询所有关联的产品关系
     *
     * @param tagIds 标签ID列表
     * @return 产品关联关系列表
     */
    List<ProductTagRelation> findByTagIdIn(List<Long> tagIds);

    /**
     * 根据产品ID和标签ID列表查询关联关系
     *
     * @param productId 产品ID
     * @param tagIds    标签ID列表
     * @return 关联关系列表
     */
    List<ProductTagRelation> findByProductIdAndTagIdIn(Long productId, List<Long> tagIds);

    /**
     * 根据产品ID列表和标签ID查询关联关系
     *
     * @param productIds 产品ID列表
     * @param tagId      标签ID
     * @return 关联关系列表
     */
    List<ProductTagRelation> findByProductIdInAndTagId(List<Long> productIds, Long tagId);

    /**
     * 删除产品的所有标签关联
     *
     * @param productId 产品ID
     * @return 删除的记录数
     */
    @Modifying
    @Query("DELETE FROM ProductTagRelation ptr WHERE ptr.productId = :productId")
    int deleteAllByProductId(@Param("productId") Long productId);

    /**
     * 删除标签的所有产品关联
     *
     * @param tagId 标签ID
     * @return 删除的记录数
     */
    @Modifying
    @Query("DELETE FROM ProductTagRelation ptr WHERE ptr.tagId = :tagId")
    int deleteAllByTagId(@Param("tagId") Long tagId);

    /**
     * 删除产品与指定标签列表的关联
     *
     * @param productId 产品ID
     * @param tagIds    标签ID列表
     * @return 删除的记录数
     */
    @Modifying
    @Query("DELETE FROM ProductTagRelation ptr WHERE ptr.productId = :productId AND ptr.tagId IN :tagIds")
    int deleteByProductIdAndTagIdIn(@Param("productId") Long productId, @Param("tagIds") List<Long> tagIds);

    /**
     * 检查产品和标签是否已关联
     *
     * @param productId 产品ID
     * @param tagId     标签ID
     * @return 是否已关联
     */
    boolean existsByProductIdAndTagId(Long productId, Long tagId);

    /**
     * 查询与指定标签关联的产品数量
     *
     * @param tagId 标签ID
     * @return 产品数量
     */
    @Query("SELECT COUNT(DISTINCT ptr.productId) FROM ProductTagRelation ptr WHERE ptr.tagId = :tagId")
    long countProductsByTagId(@Param("tagId") Long tagId);

    /**
     * 查询与指定产品关联的标签数量
     *
     * @param productId 产品ID
     * @return 标签数量
     */
    @Query("SELECT COUNT(DISTINCT ptr.tagId) FROM ProductTagRelation ptr WHERE ptr.productId = :productId")
    long countTagsByProductId(@Param("productId") Long productId);

    /**
     * 查询标签使用频率（按标签ID分组计数）
     *
     * @return 标签ID及其使用次数的列表
     */
    @Query("SELECT ptr.tagId, COUNT(ptr.productId) as count FROM ProductTagRelation ptr GROUP BY ptr.tagId ORDER BY count DESC")
    List<Object[]> findTagUsageFrequency();
}