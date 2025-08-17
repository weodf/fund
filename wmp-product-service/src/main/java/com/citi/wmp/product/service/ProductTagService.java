package com.citi.wmp.product.service;

import com.citi.wmp.product.dto.ProductTagDTO;
import com.citi.wmp.product.dto.request.ProductTagRequest;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 产品标签服务接口
 * <p>
 * 提供产品标签相关的业务操作
 * 
 * @author Wealth Management Platform Team
 */
public interface ProductTagService {

    /**
     * 创建产品标签
     *
     * @param request 创建标签请求
     * @return 创建的标签信息
     */
    ProductTagDTO createTag(ProductTagRequest request);

    /**
     * 更新产品标签
     *
     * @param id      标签ID
     * @param request 更新标签请求
     * @return 更新后的标签信息
     */
    ProductTagDTO updateTag(Long id, ProductTagRequest request);

    /**
     * 根据ID查询标签
     *
     * @param id 标签ID
     * @return 标签信息
     */
    ProductTagDTO getTagById(Long id);

    /**
     * 查询所有标签
     *
     * @param enabled 是否只查询启用的标签，null表示查询所有
     * @return 标签列表
     */
    List<ProductTagDTO> getAllTags(Boolean enabled);

    /**
     * 根据类别查询标签
     *
     * @param category 标签类别
     * @param enabled  是否只查询启用的标签，null表示查询所有
     * @return 标签列表
     */
    List<ProductTagDTO> getTagsByCategory(String category, Boolean enabled);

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
    Page<ProductTagDTO> queryTags(String category, String name, Boolean enabled, int page, int size);

    /**
     * 删除标签
     *
     * @param id 标签ID
     * @return 是否删除成功
     */
    boolean deleteTag(Long id);

    /**
     * 启用或禁用标签
     *
     * @param id      标签ID
     * @param enabled 是否启用
     * @return 更新后的标签信息
     */
    ProductTagDTO enableTag(Long id, boolean enabled);

    /**
     * 查询所有标签类别
     *
     * @param enabled 是否只查询启用的标签的类别，null表示查询所有
     * @return 标签类别列表
     */
    List<String> getAllCategories(Boolean enabled);

    /**
     * 查询使用频率最高的标签
     *
     * @param limit 限制数量
     * @return 标签列表
     */
    List<ProductTagDTO> getMostUsedTags(int limit);

    /**
     * 检查标签名称是否已存在于指定类别中
     *
     * @param name     标签名称
     * @param category 标签类别
     * @return 是否存在
     */
    boolean isTagNameExistsInCategory(String name, String category);
}