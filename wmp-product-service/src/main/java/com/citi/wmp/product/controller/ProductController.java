package com.citi.wmp.product.controller;

import com.citi.wmp.common.api.ApiResult;
import com.citi.wmp.common.api.PageResult;
import com.citi.wmp.product.dto.ProductDTO;
import com.citi.wmp.product.dto.request.CreateProductRequest;
import com.citi.wmp.product.dto.request.ProductQueryRequest;
import com.citi.wmp.product.dto.request.UpdateProductRequest;
import com.citi.wmp.product.service.ProductService;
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
 * 产品管理控制器
 * <p>
 * 提供产品的创建、查询、更新、删除等API接口
 *
 * @author Wealth Management Platform Team
 */
@RestController
@RequestMapping("/api/v1/products")
@Tag(name = "产品管理", description = "产品的创建、查询、更新、删除等操作")
@Validated
@Slf4j
@RequiredArgsConstructor
public class ProductController {

    private final ProductService productService;

    /**
     * 创建产品
     *
     * @param request 创建产品请求
     * @return 创建的产品信息
     */
    @PostMapping
    @Operation(summary = "创建产品", description = "创建新的产品信息")
    @PreAuthorize("hasAuthority('PRODUCT_CREATE')")
    public ApiResult<ProductDTO> createProduct(@Valid @RequestBody CreateProductRequest request) {
        log.info("Creating product: {}", request.getProductName());
        ProductDTO product = productService.createProduct(request);
        return ApiResult.success(product);
    }

    /**
     * 更新产品
     *
     * @param id      产品ID
     * @param request 更新产品请求
     * @return 更新后的产品信息
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新产品", description = "根据ID更新产品信息")
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    public ApiResult<ProductDTO> updateProduct(
            @PathVariable("id") @NotNull(message = "产品ID不能为空") Long id,
            @Valid @RequestBody UpdateProductRequest request) {
        log.info("Updating product: {}", id);
        request.setId(id); // 确保ID一致
        ProductDTO product = productService.updateProduct(request);
        return ApiResult.success(product);
    }

    /**
     * 根据ID查询产品
     *
     * @param id 产品ID
     * @return 产品信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询产品", description = "根据ID查询产品详细信息")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ApiResult<ProductDTO> getProduct(
            @PathVariable("id") @NotNull(message = "产品ID不能为空") Long id) {
        log.info("Getting product: {}", id);
        ProductDTO product = productService.getProductById(id);
        return ApiResult.success(product);
    }

    /**
     * 根据产品代码查询产品
     *
     * @param code 产品代码
     * @return 产品信息
     */
    @GetMapping("/code/{code}")
    @Operation(summary = "根据代码查询产品", description = "根据产品代码查询产品详细信息")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ApiResult<ProductDTO> getProductByCode(
            @PathVariable("code") @NotBlank(message = "产品代码不能为空") String code) {
        log.info("Getting product by code: {}", code);
        ProductDTO product = productService.getProductByCode(code);
        return ApiResult.success(product);
    }

    /**
     * 分页查询产品列表
     *
     * @param request 查询条件
     * @return 产品列表
     */
    @PostMapping("/query")
    @Operation(summary = "分页查询产品", description = "根据条件分页查询产品列表")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ApiResult<PageResult<ProductDTO>> queryProducts(@Valid @RequestBody ProductQueryRequest request) {
        log.info("Querying products: page={}, size={}", request.getPageNum(), request.getPageSize());
        PageResult<ProductDTO> products = productService.queryProducts(request);
        return ApiResult.success(products);
    }

    /**
     * 删除产品
     *
     * @param id 产品ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除产品", description = "根据ID删除产品")
    @PreAuthorize("hasAuthority('PRODUCT_DELETE')")
    public ApiResult<Boolean> deleteProduct(
            @PathVariable("id") @NotNull(message = "产品ID不能为空") Long id) {
        log.info("Deleting product: {}", id);
        boolean result = productService.deleteProduct(id);
        return ApiResult.success(result);
    }

    /**
     * 更新产品状态
     *
     * @param id     产品ID
     * @param status 产品状态
     * @return 更新后的产品信息
     */
    @PutMapping("/{id}/status/{status}")
    @Operation(summary = "更新产品状态", description = "根据ID更新产品状态")
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    public ApiResult<ProductDTO> updateProductStatus(
            @PathVariable("id") @NotNull(message = "产品ID不能为空") Long id,
            @PathVariable("status") @NotBlank(message = "产品状态不能为空") String status) {
        log.info("Updating product status: {} -> {}", id, status);
        ProductDTO product = productService.updateProductStatus(id, status);
        return ApiResult.success(product);
    }

    /**
     * 更新产品已售规模
     *
     * @param id          产品ID
     * @param soldAmount  已售规模
     * @return 更新后的产品信息
     */
    @PutMapping("/{id}/sold-amount/{soldAmount}")
    @Operation(summary = "更新产品已售规模", description = "根据ID更新产品已售规模")
    @PreAuthorize("hasAuthority('PRODUCT_UPDATE')")
    public ApiResult<ProductDTO> updateProductSoldAmount(
            @PathVariable("id") @NotNull(message = "产品ID不能为空") Long id,
            @PathVariable("soldAmount") @NotNull(message = "已售规模不能为空") Double soldAmount) {
        log.info("Updating product sold amount: {} -> {}", id, soldAmount);
        ProductDTO product = productService.updateProductSoldAmount(id, soldAmount);
        return ApiResult.success(product);
    }

    /**
     * 获取推荐产品列表
     *
     * @param limit 限制数量
     * @return 推荐产品列表
     */
    @GetMapping("/recommended")
    @Operation(summary = "获取推荐产品", description = "获取推荐产品列表")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ApiResult<List<ProductDTO>> getRecommendedProducts(
            @RequestParam(value = "limit", defaultValue = "10")
            @Parameter(description = "限制数量") Integer limit) {
        log.info("Getting recommended products, limit: {}", limit);
        List<ProductDTO> products = productService.getRecommendedProducts(limit);
        return ApiResult.success(products);
    }

    /**
     * 获取热门产品列表
     *
     * @param limit 限制数量
     * @return 热门产品列表
     */
    @GetMapping("/hot")
    @Operation(summary = "获取热门产品", description = "获取热门产品列表")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ApiResult<List<ProductDTO>> getHotProducts(
            @RequestParam(value = "limit", defaultValue = "10")
            @Parameter(description = "限制数量") Integer limit) {
        log.info("Getting hot products, limit: {}", limit);
        List<ProductDTO> products = productService.getHotProducts(limit);
        return ApiResult.success(products);
    }

    /**
     * 获取新产品列表
     *
     * @param limit 限制数量
     * @return 新产品列表
     */
    @GetMapping("/new")
    @Operation(summary = "获取新产品", description = "获取新产品列表")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ApiResult<List<ProductDTO>> getNewProducts(
            @RequestParam(value = "limit", defaultValue = "10")
            @Parameter(description = "限制数量") Integer limit) {
        log.info("Getting new products, limit: {}", limit);
        List<ProductDTO> products = productService.getNewProducts(limit);
        return ApiResult.success(products);
    }

    /**
     * 获取即将到期产品列表
     *
     * @param limit 限制数量
     * @return 即将到期产品列表
     */
    @GetMapping("/expiring-soon")
    @Operation(summary = "获取即将到期产品", description = "获取即将到期产品列表")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ApiResult<List<ProductDTO>> getExpiringSoonProducts(
            @RequestParam(value = "limit", defaultValue = "10")
            @Parameter(description = "限制数量") Integer limit) {
        log.info("Getting expiring soon products, limit: {}", limit);
        List<ProductDTO> products = productService.getExpiringSoonProducts(limit);
        return ApiResult.success(products);
    }

    /**
     * 检查产品代码是否存在
     *
     * @param code 产品代码
     * @return 是否存在
     */
    @GetMapping("/check-code/{code}")
    @Operation(summary = "检查产品代码是否存在", description = "检查指定的产品代码是否已存在")
    @PreAuthorize("hasAuthority('PRODUCT_READ')")
    public ApiResult<Boolean> checkProductCodeExists(
            @PathVariable("code") @NotBlank(message = "产品代码不能为空") String code) {
        log.info("Checking product code exists: {}", code);
        boolean exists = productService.isProductCodeExists(code);
        return ApiResult.success(exists);
    }
}