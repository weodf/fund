package com.citi.wmp.product.controller;

import com.citi.wmp.common.api.ApiResult;
import com.citi.wmp.common.api.PageResult;
import com.citi.wmp.product.dto.ProductTagDTO;
import com.citi.wmp.product.dto.request.ProductTagRequest;
import com.citi.wmp.product.service.ProductTagService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 产品标签控制器
 * <p>
 * 提供产品标签的创建、查询、更新、删除等API接口
 *
 * @author Wealth Management Platform Team
 */
@RestController
@RequestMapping("/api/v1/product-tags")
@Tag(name = "产品标签管理", description = "产品标签的创建、查询、更新、删除等操作")
@Validated
@Slf4j
@RequiredArgsConstructor
public class ProductTagController {

    private final ProductTagService tagService;

    /**
     * 创建产品标签
     *
     * @param request 创建标签请求
     * @return 创建的标签信息
     */
    @PostMapping
    @Operation(summary = "创建产品标签", description = "创建新的产品标签")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_CREATE')")
    public ApiResult<ProductTagDTO> createTag(@Valid @RequestBody ProductTagRequest request) {
        log.info("Creating product tag: {}", request.getName());
        ProductTagDTO tag = tagService.createTag(request);
        return ApiResult.success(tag);
    }

    /**
     * 更新产品标签
     *
     * @param id      标签ID
     * @param request 更新标签请求
     * @return 更新后的标签信息
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新产品标签", description = "根据ID更新产品标签信息")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_UPDATE')")
    public ApiResult<ProductTagDTO> updateTag(
            @PathVariable("id") @NotNull(message = "标签ID不能为空") Long id,
            @Valid @RequestBody ProductTagRequest request) {
        log.info("Updating product tag: {}", id);
        request.setId(id); // 确保ID一致
        ProductTagDTO tag = tagService.updateTag(request);
        return ApiResult.success(tag);
    }

    /**
     * 根据ID查询产品标签
     *
     * @param id 标签ID
     * @return 标签信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询产品标签", description = "根据ID查询产品标签详细信息")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_READ')")
    public ApiResult<ProductTagDTO> getTag(
            @PathVariable("id") @NotNull(message = "标签ID不能为空") Long id) {
        log.info("Getting product tag: {}", id);
        ProductTagDTO tag = tagService.getTagById(id);
        return ApiResult.success(tag);
    }

    /**
     * 获取所有产品标签
     *
     * @return 标签列表
     */
    @GetMapping
    @Operation(summary = "获取所有产品标签", description = "获取所有产品标签列表")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_READ')")
    public ApiResult<List<ProductTagDTO>> getAllTags() {
        log.info("Getting all product tags");
        List<ProductTagDTO> tags = tagService.getAllTags();
        return ApiResult.success(tags);
    }

    /**
     * 根据类别获取产品标签
     *
     * @param category 标签类别
     * @return 标签列表
     */
    @GetMapping("/category/{category}")
    @Operation(summary = "根据类别获取产品标签", description = "根据标签类别获取产品标签列表")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_READ')")
    public ApiResult<List<ProductTagDTO>> getTagsByCategory(
            @PathVariable("category") @NotBlank(message = "标签类别不能为空") String category) {
        log.info("Getting product tags by category: {}", category);
        List<ProductTagDTO> tags = tagService.getTagsByCategory(category);
        return ApiResult.success(tags);
    }

    /**
     * 分页查询产品标签
     *
     * @param pageNum  页码
     * @param pageSize 每页大小
     * @param name     标签名称（可选）
     * @param category 标签类别（可选）
     * @param enabled  是否启用（可选）
     * @return 标签列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询产品标签", description = "分页查询产品标签列表")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_READ')")
    public ApiResult<PageResult<ProductTagDTO>> getTagsByPage(
            @RequestParam(value = "pageNum", defaultValue = "1")
            @Parameter(description = "页码") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10")
            @Parameter(description = "每页大小") Integer pageSize,
            @RequestParam(value = "name", required = false)
            @Parameter(description = "标签名称") String name,
            @RequestParam(value = "category", required = false)
            @Parameter(description = "标签类别") String category,
            @RequestParam(value = "enabled", required = false)
            @Parameter(description = "是否启用") Boolean enabled) {
        log.info("Getting product tags by page: pageNum={}, pageSize={}, name={}, category={}, enabled={}",
                pageNum, pageSize, name, category, enabled);
        PageResult<ProductTagDTO> tags = tagService.getTagsByPage(pageNum, pageSize, name, category, enabled);
        return ApiResult.success(tags);
    }

    /**
     * 删除产品标签
     *
     * @param id 标签ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除产品标签", description = "根据ID删除产品标签")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_DELETE')")
    public ApiResult<Boolean> deleteTag(
            @PathVariable("id") @NotNull(message = "标签ID不能为空") Long id) {
        log.info("Deleting product tag: {}", id);
        boolean result = tagService.deleteTag(id);
        return ApiResult.success(result);
    }

    /**
     * 启用产品标签
     *
     * @param id 标签ID
     * @return 更新后的标签信息
     */
    @PutMapping("/{id}/enable")
    @Operation(summary = "启用产品标签", description = "根据ID启用产品标签")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_UPDATE')")
    public ApiResult<ProductTagDTO> enableTag(
            @PathVariable("id") @NotNull(message = "标签ID不能为空") Long id) {
        log.info("Enabling product tag: {}", id);
        ProductTagDTO tag = tagService.enableTag(id);
        return ApiResult.success(tag);
    }

    /**
     * 禁用产品标签
     *
     * @param id 标签ID
     * @return 更新后的标签信息
     */
    @PutMapping("/{id}/disable")
    @Operation(summary = "禁用产品标签", description = "根据ID禁用产品标签")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_UPDATE')")
    public ApiResult<ProductTagDTO> disableTag(
            @PathVariable("id") @NotNull(message = "标签ID不能为空") Long id) {
        log.info("Disabling product tag: {}", id);
        ProductTagDTO tag = tagService.disableTag(id);
        return ApiResult.success(tag);
    }

    /**
     * 获取所有标签类别
     *
     * @return 类别列表
     */
    @GetMapping("/categories")
    @Operation(summary = "获取所有标签类别", description = "获取所有产品标签类别列表")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_READ')")
    public ApiResult<List<String>> getAllCategories() {
        log.info("Getting all product tag categories");
        List<String> categories = tagService.getAllCategories();
        return ApiResult.success(categories);
    }

    /**
     * 获取最常用的标签
     *
     * @param limit 限制数量
     * @return 标签列表
     */
    @GetMapping("/most-used")
    @Operation(summary = "获取最常用的标签", description = "获取使用频率最高的产品标签列表")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_READ')")
    public ApiResult<List<ProductTagDTO>> getMostUsedTags(
            @RequestParam(value = "limit", defaultValue = "10")
            @Parameter(description = "限制数量") Integer limit) {
        log.info("Getting most used product tags, limit: {}", limit);
        List<ProductTagDTO> tags = tagService.getMostUsedTags(limit);
        return ApiResult.success(tags);
    }

    /**
     * 检查标签名称是否存在
     *
     * @param name 标签名称
     * @return 是否存在
     */
    @GetMapping("/check-name/{name}")
    @Operation(summary = "检查标签名称是否存在", description = "检查指定的标签名称是否已存在")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_READ')")
    public ApiResult<Boolean> checkTagNameExists(
            @PathVariable("name") @NotBlank(message = "标签名称不能为空") String name) {
        log.info("Checking product tag name exists: {}", name);
        boolean exists = tagService.isTagNameExists(name);
        return ApiResult.success(exists);
    }
}