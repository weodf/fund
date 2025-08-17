package com.citi.wmp.product.controller;

import com.citi.wmp.common.api.ApiResult;
import com.citi.wmp.common.api.PageResult;
import com.citi.wmp.product.dto.ProductDTO;
import com.citi.wmp.product.dto.ProductNavHistoryDTO;
import com.citi.wmp.product.dto.request.ProductNavHistoryRequest;
import com.citi.wmp.product.service.ProductNavHistoryService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import javax.validation.Valid;
import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import java.time.LocalDate;
import java.util.List;

/**
 * 产品净值历史控制器
 * <p>
 * 提供产品净值历史的创建、查询、更新、删除等API接口
 *
 * @author Wealth Management Platform Team
 */
@RestController
@RequestMapping("/api/v1/product-nav-history")
@Tag(name = "产品净值历史管理", description = "产品净值历史的创建、查询、更新、删除等操作")
@Validated
@RequiredArgsConstructor
public class ProductNavHistoryController {

    private final ProductNavHistoryService navHistoryService;

    /**
     * 添加产品净值历史
     *
     * @param request 添加净值历史请求
     * @return 添加的净值历史信息
     */
    @PostMapping
    @Operation(summary = "添加产品净值历史", description = "添加新的产品净值历史记录")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_CREATE')")
    public ApiResult<ProductNavHistoryDTO> addNavHistory(@Valid @RequestBody ProductNavHistoryRequest request) {
        System.out.println("Adding product nav history: " + request.getProductCode() + " - " + request.getNavDate());
        ProductNavHistoryDTO navHistory = navHistoryService.addNavHistory(request);
        return ApiResult.success(navHistory);
    }

    /**
     * 更新产品净值历史
     *
     * @param id      净值历史ID
     * @param request 更新净值历史请求
     * @return 更新后的净值历史信息
     */
    @PutMapping("/{id}")
    @Operation(summary = "更新产品净值历史", description = "根据ID更新产品净值历史记录")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_UPDATE')")
    public ApiResult<ProductNavHistoryDTO> updateNavHistory(
            @PathVariable("id") @NotNull(message = "净值历史ID不能为空") Long id,
            @Valid @RequestBody ProductNavHistoryRequest request) {
        System.out.println("Updating product nav history: " + id);
        ProductNavHistoryDTO navHistory = navHistoryService.updateNavHistory(id, request);
        return ApiResult.success(navHistory);
    }

    /**
     * 根据ID查询产品净值历史
     *
     * @param id 净值历史ID
     * @return 净值历史信息
     */
    @GetMapping("/{id}")
    @Operation(summary = "查询产品净值历史", description = "根据ID查询产品净值历史详细信息")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_READ')")
    public ApiResult<ProductNavHistoryDTO> getNavHistory(
            @PathVariable("id") @NotNull(message = "净值历史ID不能为空") Long id) {
        System.out.println("Getting product nav history: " + id);
        ProductNavHistoryDTO navHistory = navHistoryService.getNavHistoryById(id);
        return ApiResult.success(navHistory);
    }

    /**
     * 根据产品ID查询净值历史列表
     *
     * @param productId 产品ID
     * @param startDate 开始日期（可选）
     * @param endDate   结束日期（可选）
     * @return 净值历史列表
     */
    @GetMapping("/product/{productId}")
    @Operation(summary = "根据产品ID查询净值历史", description = "根据产品ID查询净值历史列表")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_READ')")
    public ApiResult<List<ProductNavHistoryDTO>> getNavHistoryByProductId(
            @PathVariable("productId") @NotNull(message = "产品ID不能为空") Long productId,
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "开始日期") LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "结束日期") LocalDate endDate) {
        System.out.println("Getting product nav history by productId: " + productId + ", startDate: " + startDate + ", endDate: " + endDate);
        List<ProductNavHistoryDTO> navHistories = navHistoryService.getNavHistoryByProductId(productId, startDate, endDate);
        return ApiResult.success(navHistories);
    }

    /**
     * 根据产品代码查询净值历史列表
     *
     * @param productCode 产品代码
     * @param startDate   开始日期（可选）
     * @param endDate     结束日期（可选）
     * @return 净值历史列表
     */
    @GetMapping("/product/code/{productCode}")
    @Operation(summary = "根据产品代码查询净值历史", description = "根据产品代码查询净值历史列表")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_READ')")
    public ApiResult<List<ProductNavHistoryDTO>> getNavHistoryByProductCode(
            @PathVariable("productCode") @NotBlank(message = "产品代码不能为空") String productCode,
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "开始日期") LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "结束日期") LocalDate endDate) {
        System.out.println("Getting product nav history by productCode: " + productCode + ", startDate: " + startDate + ", endDate: " + endDate);
        List<ProductNavHistoryDTO> navHistories = navHistoryService.getNavHistoryByProductCode(productCode, startDate, endDate,);
        return ApiResult.success(navHistories);
    }

    /**
     * 分页查询产品净值历史
     *
     * @param pageNum     页码
     * @param pageSize    每页大小
     * @param productId   产品ID（可选）
     * @param productCode 产品代码（可选）
     * @param startDate   开始日期（可选）
     * @param endDate     结束日期（可选）
     * @return 净值历史列表
     */
    @GetMapping("/page")
    @Operation(summary = "分页查询产品净值历史", description = "分页查询产品净值历史列表")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_READ')")
    public ApiResult<PageResult<ProductNavHistoryDTO>> getNavHistoryByPage(
            @RequestParam(value = "pageNum", defaultValue = "1")
            @Parameter(description = "页码") Integer pageNum,
            @RequestParam(value = "pageSize", defaultValue = "10")
            @Parameter(description = "每页大小") Integer pageSize,
            @RequestParam(value = "productId", required = false)
            @Parameter(description = "产品ID") Long productId,
            @RequestParam(value = "productCode", required = false)
            @Parameter(description = "产品代码") String productCode,
            @RequestParam(value = "startDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "开始日期") LocalDate startDate,
            @RequestParam(value = "endDate", required = false)
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "结束日期") LocalDate endDate) {
        System.out.println("Getting product nav history by page: pageNum=" + pageNum + ", pageSize=" + pageSize + ", productId=" + productId + ", productCode=" + productCode + ", startDate=" + startDate + ", endDate=" + endDate);
        PageResult<ProductNavHistoryDTO> navHistories = navHistoryService.getNavHistoryByPage(
                pageNum, pageSize, productId, productCode, startDate, endDate);
        return ApiResult.success(navHistories);
    }

    /**
     * 删除产品净值历史
     *
     * @param id 净值历史ID
     * @return 操作结果
     */
    @DeleteMapping("/{id}")
    @Operation(summary = "删除产品净值历史", description = "根据ID删除产品净值历史记录")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_DELETE')")
    public ApiResult<Boolean> deleteNavHistory(
            @PathVariable("id") @NotNull(message = "净值历史ID不能为空") Long id) {
        System.out.println("Deleting product nav history: " + id);
        boolean result = navHistoryService.deleteNavHistory(id);
        return ApiResult.success(result);
    }

    /**
     * 获取产品最新净值
     *
     * @param productId 产品ID
     * @return 最新净值历史信息
     */
    @GetMapping("/latest/product/{productId}")
    @Operation(summary = "获取产品最新净值", description = "根据产品ID获取最新净值历史记录")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_READ')")
    public ApiResult<ProductNavHistoryDTO> getLatestNavHistory(
            @PathVariable("productId") @NotNull(message = "产品ID不能为空") Long productId) {
        System.out.println("Getting latest product nav history by productId: " + productId);
        ProductNavHistoryDTO navHistory = navHistoryService.getLatestNavHistory(productId);
        return ApiResult.success(navHistory);
    }

    /**
     * 获取产品最新净值（根据产品代码）
     *
     * @param productCode 产品代码
     * @return 最新净值历史信息
     */
    @GetMapping("/latest/product/code/{productCode}")
    @Operation(summary = "获取产品最新净值（根据产品代码）", description = "根据产品代码获取最新净值历史记录")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_READ')")
    public ApiResult<ProductNavHistoryDTO> getLatestNavHistoryByCode(
            @PathVariable("productCode") @NotBlank(message = "产品代码不能为空") String productCode) {
        System.out.println("Getting latest product nav history by productCode: " + productCode);
        ProductNavHistoryDTO navHistory = navHistoryService.getLatestNavHistoryByCode(productCode);
        return ApiResult.success(navHistory);
    }

    /**
     * 批量导入产品净值历史
     *
     * @param file Excel文件
     * @return 导入结果
     */
    @PostMapping("/import")
    @Operation(summary = "批量导入产品净值历史", description = "通过Excel文件批量导入产品净值历史记录")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_IMPORT')")
    public ApiResult<Integer> importNavHistory(
            @RequestParam("file") @NotNull(message = "文件不能为空") MultipartFile file) {
        log.info("Importing product nav history from file: {}", file.getOriginalFilename());
        int count = navHistoryService.importNavHistory(file);
        return ApiResult.success(count);
    }

    /**
     * 获取涨幅最高的产品列表
     *
     * @param period 周期（day, week, month, year, total）
     * @param limit  限制数量
     * @return 产品列表
     */
    @GetMapping("/top-gainers/{period}")
    @Operation(summary = "获取涨幅最高的产品", description = "获取指定周期内涨幅最高的产品列表")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_READ')")
    public ApiResult<List<ProductDTO>> getTopGainers(
            @PathVariable("period") @NotBlank(message = "周期不能为空") String period,
            @RequestParam(value = "limit", defaultValue = "10")
            @Parameter(description = "限制数量") Integer limit) {
        System.out.println("Getting top gainers for period: " + period + ", limit: " + limit);
        List<ProductDTO> products = navHistoryService.getTopGainers(period, limit);
        return ApiResult.success(products);
    }

    /**
     * 获取跌幅最大的产品列表
     *
     * @param period 周期（day, week, month, year, total）
     * @param limit  限制数量
     * @return 产品列表
     */
    @GetMapping("/top-losers/{period}")
    @Operation(summary = "获取跌幅最大的产品", description = "获取指定周期内跌幅最大的产品列表")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_READ')")
    public ApiResult<List<ProductDTO>> getTopLosers(
            @PathVariable("period") @NotBlank(message = "周期不能为空") String period,
            @RequestParam(value = "limit", defaultValue = "10")
            @Parameter(description = "限制数量") Integer limit) {
        System.out.println("Getting top losers for period: " + period + ", limit: " + limit);
        List<ProductDTO> products = navHistoryService.getTopLosers(period, limit);
        return ApiResult.success(products);
    }

    /**
     * 计算产品收益率
     *
     * @param productId 产品ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 收益率
     */
    @GetMapping("/return-rate/product/{productId}")
    @Operation(summary = "计算产品收益率", description = "计算指定时间段内的产品收益率")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_READ')")
    public ApiResult<Double> calculateReturnRate(
            @PathVariable("productId") @NotNull(message = "产品ID不能为空") Long productId,
            @RequestParam("startDate") @NotNull(message = "开始日期不能为空")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "开始日期") LocalDate startDate,
            @RequestParam("endDate") @NotNull(message = "结束日期不能为空")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "结束日期") LocalDate endDate) {
        log.info("Calculating return rate for product: {}, startDate: {}, endDate: {}",
                productId, startDate, endDate);
        double returnRate = navHistoryService.calculateReturnRate(productId, startDate, endDate);
        return ApiResult.success(returnRate);
    }

    /**
     * 检查指定日期的净值记录是否存在
     *
     * @param productCode 产品代码
     * @param navDate     净值日期
     * @return 是否存在
     */
    @GetMapping("/check-exists")
    @Operation(summary = "检查净值记录是否存在", description = "检查指定产品和日期的净值记录是否存在")
    @PreAuthorize("hasAuthority('PRODUCT_NAV_READ')")
    public ApiResult<Boolean> checkNavHistoryExists(
            @RequestParam("productCode") @NotBlank(message = "产品代码不能为空")
            @Parameter(description = "产品代码") String productCode,
            @RequestParam("navDate") @NotNull(message = "净值日期不能为空")
            @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
            @Parameter(description = "净值日期") LocalDate navDate) {
        System.out.println("Getting nav history exists: productCode=" + productCode + ", navDate=" + navDate);
        boolean exists = navHistoryService.isNavHistoryExists(productCode, navDate);
        return ApiResult.success(exists);
    }
}