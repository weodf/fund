package com.citi.wmp.product.controller;

import com.citi.wmp.common.api.ApiResult;
import com.citi.wmp.product.dto.ProductTagDTO;
import com.citi.wmp.product.dto.request.ProductTagRelationRequest;
import com.citi.wmp.product.service.ProductTagRelationService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import javax.validation.Valid;
import javax.validation.constraints.NotNull;
import java.util.List;

/**
 * 产品标签关联控制器
 * <p>
 * 提供产品与标签关联的创建、查询、更新、删除等API接口
 *
 * @author Wealth Management Platform Team
 */
@RestController
@RequestMapping("/api/v1/product-tag-relations")
@Tag(name = "产品标签关联管理", description = "产品与标签关联的创建、查询、更新、删除等操作")
@Validated
@Slf4j
@RequiredArgsConstructor
public class ProductTagRelationController {

    private final ProductTagRelationService tagRelationService;

    /**
     * 关联产品与标签
     *
     * @param request 产品标签关联请求
     * @return 关联的标签列表
     */
    @PostMapping
    @Operation(summary = "关联产品与标签", description = "为产品关联标签")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_RELATION_CREATE')")
    public ApiResult<List<ProductTagDTO>> associateProductTags(@Valid @RequestBody ProductTagRelationRequest request) {
        log.info("Associating product {} with tags", request.getProductId());
        List<ProductTagDTO> tags = tagRelationService.associateProductTags(request);
        return ApiResult.success(tags);
    }

    /**
     * 更新产品标签关联
     *
     * @param productId 产品ID
     * @param request   产品标签关联请求
     * @return 更新后的标签列表
     */
    @PutMapping("/{productId}")
    @Operation(summary = "更新产品标签关联", description = "更新产品关联的标签列表")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_RELATION_UPDATE')")
    public ApiResult<List<ProductTagDTO>> updateProductTagRelations(
            @PathVariable("productId") @NotNull(message = "产品ID不能为空") Long productId,
            @Valid @RequestBody ProductTagRelationRequest request) {
        log.info("Updating product {} tag relations", productId);
        request.setProductId(productId); // 确保ID一致
        List<ProductTagDTO> tags = tagRelationService.updateProductTagRelations(request);
        return ApiResult.success(tags);
    }

    /**
     * 获取产品关联的标签列表
     *
     * @param productId 产品ID
     * @return 标签列表
     */
    @GetMapping("/product/{productId}")
    @Operation(summary = "获取产品关联的标签", description = "获取产品关联的标签列表")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_RELATION_READ')")
    public ApiResult<List<ProductTagDTO>> getProductTags(
            @PathVariable("productId") @NotNull(message = "产品ID不能为空") Long productId) {
        log.info("Getting tags for product: {}", productId);
        List<ProductTagDTO> tags = tagRelationService.getProductTags(productId);
        return ApiResult.success(tags);
    }

    /**
     * 获取标签关联的产品数量
     *
     * @param tagId 标签ID
     * @return 产品数量
     */
    @GetMapping("/tag/{tagId}/count")
    @Operation(summary = "获取标签关联的产品数量", description = "获取标签关联的产品数量")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_RELATION_READ')")
    public ApiResult<Long> getTagProductCount(
            @PathVariable("tagId") @NotNull(message = "标签ID不能为空") Long tagId) {
        log.info("Getting product count for tag: {}", tagId);
        long count = tagRelationService.getTagProductCount(tagId);
        return ApiResult.success(count);
    }

    /**
     * 删除产品与标签的关联
     *
     * @param productId 产品ID
     * @param tagId     标签ID
     * @return 操作结果
     */
    @DeleteMapping("/product/{productId}/tag/{tagId}")
    @Operation(summary = "删除产品与标签的关联", description = "删除产品与标签的关联关系")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_RELATION_DELETE')")
    public ApiResult<Boolean> deleteProductTagRelation(
            @PathVariable("productId") @NotNull(message = "产品ID不能为空") Long productId,
            @PathVariable("tagId") @NotNull(message = "标签ID不能为空") Long tagId) {
        log.info("Deleting relation between product {} and tag {}", productId, tagId);
        boolean result = tagRelationService.deleteProductTagRelation(productId, tagId);
        return ApiResult.success(result);
    }

    /**
     * 删除产品的所有标签关联
     *
     * @param productId 产品ID
     * @return 操作结果
     */
    @DeleteMapping("/product/{productId}")
    @Operation(summary = "删除产品的所有标签关联", description = "删除产品的所有标签关联关系")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_RELATION_DELETE')")
    public ApiResult<Boolean> deleteAllProductTagRelations(
            @PathVariable("productId") @NotNull(message = "产品ID不能为空") Long productId) {
        log.info("Deleting all tag relations for product: {}", productId);
        boolean result = tagRelationService.deleteAllProductTagRelations(productId);
        return ApiResult.success(result);
    }

    /**
     * 检查产品与标签是否已关联
     *
     * @param productId 产品ID
     * @param tagId     标签ID
     * @return 是否已关联
     */
    @GetMapping("/check")
    @Operation(summary = "检查产品与标签是否已关联", description = "检查产品与标签是否已关联")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_RELATION_READ')")
    public ApiResult<Boolean> isProductTagRelationExists(
            @RequestParam("productId") @NotNull(message = "产品ID不能为空")
            @Parameter(description = "产品ID") Long productId,
            @RequestParam("tagId") @NotNull(message = "标签ID不能为空")
            @Parameter(description = "标签ID") Long tagId) {
        log.info("Checking relation between product {} and tag {}", productId, tagId);
        boolean exists = tagRelationService.isProductTagRelationExists(productId, tagId);
        return ApiResult.success(exists);
    }

    /**
     * 获取使用频率最高的标签列表
     *
     * @param limit 限制数量
     * @return 标签列表
     */
    @GetMapping("/most-used")
    @Operation(summary = "获取使用频率最高的标签", description = "获取使用频率最高的标签列表")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_RELATION_READ')")
    public ApiResult<List<ProductTagDTO>> getMostUsedTags(
            @RequestParam(value = "limit", defaultValue = "10")
            @Parameter(description = "限制数量") Integer limit) {
        log.info("Getting most used tags, limit: {}", limit);
        List<ProductTagDTO> tags = tagRelationService.getMostUsedTags(limit);
        return ApiResult.success(tags);
    }

    /**
     * 根据标签ID获取关联的产品ID列表
     *
     * @param tagId 标签ID
     * @return 产品ID列表
     */
    @GetMapping("/tag/{tagId}/products")
    @Operation(summary = "获取标签关联的产品ID列表", description = "根据标签ID获取关联的产品ID列表")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_RELATION_READ')")
    public ApiResult<List<Long>> getProductIdsByTagId(
            @PathVariable("tagId") @NotNull(message = "标签ID不能为空") Long tagId) {
        log.info("Getting product IDs for tag: {}", tagId);
        List<Long> productIds = tagRelationService.getProductIdsByTagId(tagId);
        return ApiResult.success(productIds);
    }

    /**
     * 根据标签ID列表获取关联的产品ID列表
     *
     * @param tagIds 标签ID列表
     * @return 产品ID列表
     */
    @PostMapping("/tags/products")
    @Operation(summary = "根据标签ID列表获取关联的产品ID列表", description = "根据标签ID列表获取关联的产品ID列表（包含任一标签的产品）")
    @PreAuthorize("hasAuthority('PRODUCT_TAG_RELATION_READ')")
    public ApiResult<List<Long>> getProductIdsByTagIds(@RequestBody List<Long> tagIds) {
        log.info("Getting product IDs for tags: {}", tagIds);
        List<Long> productIds = tagRelationService.getProductIdsByTagIds(tagIds);
        return ApiResult.success(productIds);
    }
}