package com.citi.wmp.product.service;

import com.citi.wmp.product.dto.ProductNavHistoryDTO;
import com.citi.wmp.product.dto.request.ProductNavHistoryRequest;
import org.springframework.data.domain.Page;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/**
 * 产品净值历史服务接口
 * <p>
 * 提供产品净值历史相关的业务操作
 * 
 * @author Wealth Management Platform Team
 */
public interface ProductNavHistoryService {

    /**
     * 添加产品净值历史记录
     *
     * @param request 添加净值历史请求
     * @return 添加的净值历史信息
     */
    ProductNavHistoryDTO addNavHistory(ProductNavHistoryRequest request);

    /**
     * 更新产品净值历史记录
     *
     * @param id      净值历史记录ID
     * @param request 更新净值历史请求
     * @return 更新后的净值历史信息
     */
    ProductNavHistoryDTO updateNavHistory(Long id, ProductNavHistoryRequest request);

    /**
     * 根据ID查询净值历史记录
     *
     * @param id 净值历史记录ID
     * @return 净值历史信息
     */
    ProductNavHistoryDTO getNavHistoryById(Long id);

    /**
     * 根据产品ID查询净值历史记录列表
     *
     * @param productId 产品ID
     * @param startDate 开始日期，可为null
     * @param endDate   结束日期，可为null
     * @param page      页码，从0开始
     * @param size      每页大小
     * @return 净值历史分页列表
     */
    Page<ProductNavHistoryDTO> getNavHistoryByProductId(Long productId, LocalDate startDate, 
                                                      LocalDate endDate, int page, int size);

    /**
     * 根据产品代码查询净值历史记录列表
     *
     * @param productCode 产品代码
     * @param startDate   开始日期，可为null
     * @param endDate     结束日期，可为null
     * @param page        页码，从0开始
     * @param size        每页大小
     * @return 净值历史分页列表
     */
    Page<ProductNavHistoryDTO> getNavHistoryByProductCode(String productCode, LocalDate startDate, 
                                                        LocalDate endDate, int page, int size);

    /**
     * 查询产品最新净值历史记录
     *
     * @param productId 产品ID
     * @return 最新净值历史信息，如果不存在则返回null
     */
    ProductNavHistoryDTO getLatestNavHistory(Long productId);

    /**
     * 查询产品最新净值历史记录
     *
     * @param productCode 产品代码
     * @return 最新净值历史信息，如果不存在则返回null
     */
    ProductNavHistoryDTO getLatestNavHistoryByCode(String productCode);

    /**
     * 删除净值历史记录
     *
     * @param id 净值历史记录ID
     * @return 是否删除成功
     */
    boolean deleteNavHistory(Long id);

    /**
     * 批量导入净值历史记录
     *
     * @param requests 净值历史请求列表
     * @return 导入的净值历史信息列表
     */
    List<ProductNavHistoryDTO> batchImportNavHistory(List<ProductNavHistoryRequest> requests);

    /**
     * 计算产品在指定时间段内的收益率
     *
     * @param productId 产品ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 收益率（百分比）
     */
    BigDecimal calculateReturn(Long productId, LocalDate startDate, LocalDate endDate);

    /**
     * 计算产品在指定时间段内的收益率
     *
     * @param productCode 产品代码
     * @param startDate   开始日期
     * @param endDate     结束日期
     * @return 收益率（百分比）
     */
    BigDecimal calculateReturnByCode(String productCode, LocalDate startDate, LocalDate endDate);

    /**
     * 查询涨幅最高的产品列表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param limit     限制数量
     * @return 产品净值历史列表，按涨幅降序排序
     */
    List<ProductNavHistoryDTO> getTopPerformingProducts(LocalDate startDate, LocalDate endDate, int limit);

    /**
     * 查询跌幅最大的产品列表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param limit     限制数量
     * @return 产品净值历史列表，按跌幅降序排序
     */
    List<ProductNavHistoryDTO> getWorstPerformingProducts(LocalDate startDate, LocalDate endDate, int limit);

    /**
     * 检查产品在指定日期是否已有净值记录
     *
     * @param productId 产品ID
     * @param navDate   净值日期
     * @return 是否存在
     */
    boolean isNavDateExists(Long productId, LocalDate navDate);

    /**
     * 检查产品在指定日期是否已有净值记录
     *
     * @param productCode 产品代码
     * @param navDate     净值日期
     * @return 是否存在
     */
    boolean isNavDateExistsByCode(String productCode, LocalDate navDate);
}