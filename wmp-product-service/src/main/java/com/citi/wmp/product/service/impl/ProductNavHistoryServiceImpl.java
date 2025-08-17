package com.citi.wmp.product.service.impl;

import com.citi.wmp.common.exception.BusinessException;
import com.citi.wmp.product.dto.ProductNavHistoryDTO;
import com.citi.wmp.product.dto.request.ProductNavHistoryRequest;
import com.citi.wmp.product.entity.Product;
import com.citi.wmp.product.entity.ProductNavHistory;
import com.citi.wmp.product.mapper.ProductMapper;
import com.citi.wmp.product.repository.ProductNavHistoryRepository;
import com.citi.wmp.product.repository.ProductRepository;
import com.citi.wmp.product.service.ProductNavHistoryService;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.cache.annotation.CacheEvict;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.data.domain.Sort.Direction;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 产品净值历史服务实现类
 * <p>
 * 实现产品净值历史相关的业务操作
 * 
 * @author Wealth Management Platform Team
 */
@Service
@RequiredArgsConstructor
public class ProductNavHistoryServiceImpl implements ProductNavHistoryService {

    private final ProductNavHistoryRepository navHistoryRepository;
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;

    /**
     * 添加产品净值历史记录
     *
     * @param request 添加净值历史请求
     * @return 添加的净值历史信息
     */
    @Override
    @Transactional
    public ProductNavHistoryDTO addNavHistory(ProductNavHistoryRequest request) {
        // 查询产品
        Product product = productRepository.findByProductCode(request.getProductCode())
                .orElseThrow(() -> BusinessException.notFound("产品不存在: " + request.getProductCode()));

        // 检查净值日期是否已存在
        if (isNavDateExists(product.getId(), request.getNavDate())) {
            throw BusinessException.badRequest("该产品在指定日期已有净值记录: " + request.getNavDate());
        }

        // 查询上一个净值记录，用于计算涨跌幅
        Optional<ProductNavHistory> previousNav = navHistoryRepository.findTopByProductIdOrderByNavDateDesc(product.getId());

        // 创建净值历史实体
        ProductNavHistory navHistory = createNavHistoryEntity(product, request, previousNav.orElse(null));

        // 保存净值历史
        ProductNavHistory savedNavHistory = navHistoryRepository.save(navHistory);
        System.out.println("Added nav history: " + product.getProductCode() + ", date: " + savedNavHistory.getNavDate() + ", unitNav: " + savedNavHistory.getUnitNav());

        // 更新产品最新净值
        updateProductLatestNav(product, savedNavHistory.getUnitNav(), savedNavHistory.getAccumulatedNav());

        // 转换为DTO并返回
        return productMapper.toNavHistoryDTO(savedNavHistory);
    }

    /**
     * 更新产品净值历史记录
     *
     * @param id      净值历史记录ID
     * @param request 更新净值历史请求
     * @return 更新后的净值历史信息
     */
    @Override
    @Transactional
    @CacheEvict(value = "productNavHistory", key = "#id")
    public ProductNavHistoryDTO updateNavHistory(Long id, ProductNavHistoryRequest request) {
        // 查询净值历史记录
        ProductNavHistory navHistory = navHistoryRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("净值历史记录不存在: " + id));

        // 查询产品
        Product product = productRepository.findByProductCode(request.getProductCode())
                .orElseThrow(() -> BusinessException.notFound("产品不存在: " + request.getProductCode()));

        // 检查产品ID是否匹配
        if (!navHistory.getProductId().equals(product.getId())) {
            throw BusinessException.badRequest("净值历史记录与产品不匹配");
        }

        // 如果净值日期变更，检查新日期是否已存在净值记录
        if (request.getNavDate() != null && !request.getNavDate().equals(navHistory.getNavDate()) && 
            isNavDateExists(product.getId(), request.getNavDate())) {
            throw BusinessException.badRequest("该产品在指定日期已有净值记录: " + request.getNavDate());
        }

        // 更新净值历史信息
        boolean navChanged = false;
        if (request.getNavDate() != null) {
            navHistory.setNavDate(request.getNavDate());
        }
        if (request.getUnitNav() != null) {
            navHistory.setUnitNav(request.getUnitNav());
            navChanged = true;
        }
        if (request.getAccumulatedNav() != null) {
            navHistory.setAccumulatedNav(request.getAccumulatedNav());
            navChanged = true;
        }
        if (request.getRemark() != null) {
            navHistory.setRemark(request.getRemark());
        }

        // 如果净值变更，重新计算涨跌幅
        if (navChanged) {
            // 查询上一个净值记录
            Optional<ProductNavHistory> previousNav = navHistoryRepository.findTopByProductIdAndNavDateBeforeOrderByNavDateDesc(
                    product.getId(), navHistory.getNavDate());
            
            // 计算涨跌幅
            calculateNavChanges(navHistory, previousNav.orElse(null));
        }

        // 保存更新后的净值历史
        ProductNavHistory updatedNavHistory = navHistoryRepository.save(navHistory);
        System.out.println("Updated nav history: " + product.getProductCode() + ", date: " + updatedNavHistory.getNavDate() + ", unitNav: " + updatedNavHistory.getUnitNav());

        // 如果是最新净值记录，更新产品最新净值
        Optional<ProductNavHistory> latestNav = navHistoryRepository.findTopByProductIdOrderByNavDateDesc(product.getId());
        if (latestNav.isPresent() && latestNav.get().getId().equals(updatedNavHistory.getId())) {
            updateProductLatestNav(product, updatedNavHistory.getUnitNav(), updatedNavHistory.getAccumulatedNav());
        }

        // 转换为DTO并返回
        return productMapper.toNavHistoryDTO(updatedNavHistory);
    }

    /**
     * 根据ID查询净值历史记录
     *
     * @param id 净值历史记录ID
     * @return 净值历史信息
     */
    @Override
    @Cacheable(value = "productNavHistory", key = "#id")
    public ProductNavHistoryDTO getNavHistoryById(Long id) {
        ProductNavHistory navHistory = navHistoryRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("净值历史记录不存在: " + id));
        return productMapper.toNavHistoryDTO(navHistory);
    }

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
    @Override
    public Page<ProductNavHistoryDTO> getNavHistoryByProductId(Long productId, LocalDate startDate, 
                                                             LocalDate endDate, int page, int size) {
        // 检查产品是否存在
        if (!productRepository.existsById(productId)) {
            throw BusinessException.notFound("产品不存在: " + productId);
        }

        // 构建分页和排序
        Pageable pageable = PageRequest.of(page, size, Sort.by(Direction.DESC, "navDate"));

        // 执行查询
        Page<ProductNavHistory> navHistoryPage;
        if (startDate != null && endDate != null) {
            navHistoryPage = navHistoryRepository.findByProductIdAndNavDateBetween(
                    productId, startDate, endDate, pageable);
        } else if (startDate != null) {
            navHistoryPage = navHistoryRepository.findByProductIdAndNavDateGreaterThanEqual(
                    productId, startDate, pageable);
        } else if (endDate != null) {
            navHistoryPage = navHistoryRepository.findByProductIdAndNavDateLessThanEqual(
                    productId, endDate, pageable);
        } else {
            navHistoryPage = navHistoryRepository.findByProductId(productId, pageable);
        }

        // 转换为DTO并返回
        return navHistoryPage.map(productMapper::toNavHistoryDTO);
    }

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
    @Override
    public Page<ProductNavHistoryDTO> getNavHistoryByProductCode(String productCode, LocalDate startDate, 
                                                               LocalDate endDate, int page, int size) {
        // 查询产品
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> BusinessException.notFound("产品不存在: " + productCode));

        // 调用按产品ID查询的方法
        return getNavHistoryByProductId(product.getId(), startDate, endDate, page, size);
    }

    /**
     * 查询产品最新净值历史记录
     *
     * @param productId 产品ID
     * @return 最新净值历史信息，如果不存在则返回null
     */
    @Override
    @Cacheable(value = "latestProductNavHistory", key = "#productId")
    public ProductNavHistoryDTO getLatestNavHistory(Long productId) {
        // 检查产品是否存在
        if (!productRepository.existsById(productId)) {
            throw BusinessException.notFound("产品不存在: " + productId);
        }

        // 查询最新净值记录
        Optional<ProductNavHistory> latestNav = navHistoryRepository.findTopByProductIdOrderByNavDateDesc(productId);
        return latestNav.map(productMapper::toNavHistoryDTO).orElse(null);
    }

    /**
     * 查询产品最新净值历史记录
     *
     * @param productCode 产品代码
     * @return 最新净值历史信息，如果不存在则返回null
     */
    @Override
    @Cacheable(value = "latestProductNavHistoryByCode", key = "#productCode")
    public ProductNavHistoryDTO getLatestNavHistoryByCode(String productCode) {
        // 查询产品
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> BusinessException.notFound("产品不存在: " + productCode));

        // 调用按产品ID查询的方法
        return getLatestNavHistory(product.getId());
    }

    /**
     * 删除净值历史记录
     *
     * @param id 净值历史记录ID
     * @return 是否删除成功
     */
    @Override
    @Transactional
    @CacheEvict(value = {"productNavHistory", "latestProductNavHistory", "latestProductNavHistoryByCode"}, allEntries = true)
    public boolean deleteNavHistory(Long id) {
        // 查询净值历史记录
        ProductNavHistory navHistory = navHistoryRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("净值历史记录不存在: " + id));

        // 查询产品
        Product product = productRepository.findById(navHistory.getProductId())
                .orElseThrow(() -> BusinessException.notFound("产品不存在: " + navHistory.getProductId()));

        // 删除净值历史记录
        navHistoryRepository.delete(navHistory);
        System.out.println("Deleted nav history: " + product.getProductCode() + ", date: " + navHistory.getNavDate());

        // 如果删除的是最新净值记录，更新产品最新净值为次新净值
        Optional<ProductNavHistory> newLatestNav = navHistoryRepository.findTopByProductIdOrderByNavDateDesc(product.getId());
        if (newLatestNav.isPresent()) {
            updateProductLatestNav(product, newLatestNav.get().getUnitNav(), newLatestNav.get().getAccumulatedNav());
        } else {
            // 如果没有净值记录了，重置为默认值1
            updateProductLatestNav(product, BigDecimal.ONE, BigDecimal.ONE);
        }

        return true;
    }

    /**
     * 批量导入净值历史记录
     *
     * @param requests 净值历史请求列表
     * @return 导入的净值历史信息列表
     */
    @Override
    @Transactional
    public List<ProductNavHistoryDTO> batchImportNavHistory(List<ProductNavHistoryRequest> requests) {
        if (requests == null || requests.isEmpty()) {
            return new ArrayList<>();
        }

        List<ProductNavHistoryDTO> results = new ArrayList<>();
        for (ProductNavHistoryRequest request : requests) {
            try {
                ProductNavHistoryDTO dto = addNavHistory(request);
                results.add(dto);
            } catch (Exception e) {
                log.error("Failed to import nav history for product {}, date {}: {}", 
                        request.getProductCode(), request.getNavDate(), e.getMessage());
                // 继续处理下一条记录
            }
        }

        log.info("Batch imported {} nav history records out of {}", results.size(), requests.size());
        return results;
    }

    /**
     * 计算产品在指定时间段内的收益率
     *
     * @param productId 产品ID
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @return 收益率（百分比）
     */
    @Override
    public BigDecimal calculateReturn(Long productId, LocalDate startDate, LocalDate endDate) {
        // 检查产品是否存在
        if (!productRepository.existsById(productId)) {
            throw BusinessException.notFound("产品不存在: " + productId);
        }

        // 查询开始日期的净值记录
        Optional<ProductNavHistory> startNav = navHistoryRepository.findTopByProductIdAndNavDateLessThanEqualOrderByNavDateDesc(
                productId, startDate);
        if (!startNav.isPresent()) {
            throw BusinessException.badRequest("找不到开始日期的净值记录");
        }

        // 查询结束日期的净值记录
        Optional<ProductNavHistory> endNav = navHistoryRepository.findTopByProductIdAndNavDateLessThanEqualOrderByNavDateDesc(
                productId, endDate);
        if (!endNav.isPresent()) {
            throw BusinessException.badRequest("找不到结束日期的净值记录");
        }

        // 计算收益率
        BigDecimal startUnitNav = startNav.get().getUnitNav();
        BigDecimal endUnitNav = endNav.get().getUnitNav();
        if (startUnitNav.compareTo(BigDecimal.ZERO) == 0) {
            throw BusinessException.badRequest("开始日期的净值为零，无法计算收益率");
        }

        return endUnitNav.subtract(startUnitNav)
                .divide(startUnitNav, 4, RoundingMode.HALF_UP)
                .multiply(new BigDecimal("100"));
    }

    /**
     * 计算产品在指定时间段内的收益率
     *
     * @param productCode 产品代码
     * @param startDate   开始日期
     * @param endDate     结束日期
     * @return 收益率（百分比）
     */
    @Override
    public BigDecimal calculateReturnByCode(String productCode, LocalDate startDate, LocalDate endDate) {
        // 查询产品
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> BusinessException.notFound("产品不存在: " + productCode));

        // 调用按产品ID计算的方法
        return calculateReturn(product.getId(), startDate, endDate);
    }

    /**
     * 查询涨幅最高的产品列表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param limit     限制数量
     * @return 产品净值历史列表，按涨幅降序排序
     */
    @Override
    @Cacheable(value = "topPerformingProducts", key = "#startDate + '_' + #endDate + '_' + #limit")
    public List<ProductNavHistoryDTO> getTopPerformingProducts(LocalDate startDate, LocalDate endDate, int limit) {
        // 查询涨幅最高的产品净值历史
        List<Object[]> results = navHistoryRepository.findTopPerformingProducts(startDate, endDate, limit);
        
        // 处理查询结果
        List<ProductNavHistoryDTO> dtos = new ArrayList<>();
        for (Object[] result : results) {
            Long productId = (Long) result[0];
            BigDecimal returnRate = (BigDecimal) result[1];
            
            // 查询产品最新净值历史
            Optional<ProductNavHistory> latestNav = navHistoryRepository.findTopByProductIdOrderByNavDateDesc(productId);
            if (latestNav.isPresent()) {
                ProductNavHistoryDTO dto = productMapper.toNavHistoryDTO(latestNav.get());
                // 设置计算得到的收益率
                dto.setReturnRate(returnRate);
                dtos.add(dto);
            }
        }
        
        return dtos;
    }

    /**
     * 查询跌幅最大的产品列表
     *
     * @param startDate 开始日期
     * @param endDate   结束日期
     * @param limit     限制数量
     * @return 产品净值历史列表，按跌幅降序排序
     */
    @Override
    @Cacheable(value = "worstPerformingProducts", key = "#startDate + '_' + #endDate + '_' + #limit")
    public List<ProductNavHistoryDTO> getWorstPerformingProducts(LocalDate startDate, LocalDate endDate, int limit) {
        // 查询跌幅最大的产品净值历史
        List<Object[]> results = navHistoryRepository.findWorstPerformingProducts(startDate, endDate, limit);
        
        // 处理查询结果
        List<ProductNavHistoryDTO> dtos = new ArrayList<>();
        for (Object[] result : results) {
            Long productId = (Long) result[0];
            BigDecimal returnRate = (BigDecimal) result[1];
            
            // 查询产品最新净值历史
            Optional<ProductNavHistory> latestNav = navHistoryRepository.findTopByProductIdOrderByNavDateDesc(productId);
            if (latestNav.isPresent()) {
                ProductNavHistoryDTO dto = productMapper.toNavHistoryDTO(latestNav.get());
                // 设置计算得到的收益率
                dto.setReturnRate(returnRate);
                dtos.add(dto);
            }
        }
        
        return dtos;
    }

    /**
     * 检查产品在指定日期是否已有净值记录
     *
     * @param productId 产品ID
     * @param navDate   净值日期
     * @return 是否存在
     */
    @Override
    public boolean isNavDateExists(Long productId, LocalDate navDate) {
        return navHistoryRepository.existsByProductIdAndNavDate(productId, navDate);
    }

    /**
     * 检查产品在指定日期是否已有净值记录
     *
     * @param productCode 产品代码
     * @param navDate     净值日期
     * @return 是否存在
     */
    @Override
    public boolean isNavDateExistsByCode(String productCode, LocalDate navDate) {
        // 查询产品
        Optional<Product> product = productRepository.findByProductCode(productCode);
        if (!product.isPresent()) {
            return false;
        }

        // 调用按产品ID检查的方法
        return isNavDateExists(product.get().getId(), navDate);
    }

    /**
     * 创建净值历史实体
     *
     * @param product     产品实体
     * @param request     净值历史请求
     * @param previousNav 上一个净值记录，可为null
     * @return 净值历史实体
     */
    private ProductNavHistory createNavHistoryEntity(Product product, ProductNavHistoryRequest request, 
                                                   ProductNavHistory previousNav) {
        ProductNavHistory navHistory = ProductNavHistory.builder()
                .productId(product.getId())
                .productCode(product.getProductCode())
                .navDate(request.getNavDate())
                .unitNav(request.getUnitNav())
                .accumulatedNav(request.getAccumulatedNav() != null ? 
                        request.getAccumulatedNav() : request.getUnitNav())
                .remark(request.getRemark())
                .build();

        // 计算涨跌幅
        calculateNavChanges(navHistory, previousNav);

        return navHistory;
    }

    /**
     * 计算净值涨跌幅
     *
     * @param navHistory  当前净值历史记录
     * @param previousNav 上一个净值记录，可为null
     */
    private void calculateNavChanges(ProductNavHistory navHistory, ProductNavHistory previousNav) {
        // 如果没有上一个净值记录，涨跌幅为0
        if (previousNav == null) {
            navHistory.setDailyChange(BigDecimal.ZERO);
            navHistory.setWeeklyChange(BigDecimal.ZERO);
            navHistory.setMonthlyChange(BigDecimal.ZERO);
            navHistory.setYearlyChange(BigDecimal.ZERO);
            navHistory.setSinceInceptionChange(BigDecimal.ZERO);
            return;
        }

        // 计算日涨跌幅
        if (previousNav.getUnitNav().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal dailyChange = navHistory.getUnitNav().subtract(previousNav.getUnitNav())
                    .divide(previousNav.getUnitNav(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            navHistory.setDailyChange(dailyChange);
        } else {
            navHistory.setDailyChange(BigDecimal.ZERO);
        }

        // 查询一周前的净值记录
        LocalDate weekAgo = navHistory.getNavDate().minusWeeks(1);
        Optional<ProductNavHistory> weekNav = navHistoryRepository.findTopByProductIdAndNavDateLessThanEqualOrderByNavDateDesc(
                navHistory.getProductId(), weekAgo);

        // 计算周涨跌幅
        if (weekNav.isPresent() && weekNav.get().getUnitNav().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal weeklyChange = navHistory.getUnitNav().subtract(weekNav.get().getUnitNav())
                    .divide(weekNav.get().getUnitNav(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            navHistory.setWeeklyChange(weeklyChange);
        } else {
            navHistory.setWeeklyChange(navHistory.getDailyChange());
        }

        // 查询一个月前的净值记录
        LocalDate monthAgo = navHistory.getNavDate().minusMonths(1);
        Optional<ProductNavHistory> monthNav = navHistoryRepository.findTopByProductIdAndNavDateLessThanEqualOrderByNavDateDesc(
                navHistory.getProductId(), monthAgo);

        // 计算月涨跌幅
        if (monthNav.isPresent() && monthNav.get().getUnitNav().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal monthlyChange = navHistory.getUnitNav().subtract(monthNav.get().getUnitNav())
                    .divide(monthNav.get().getUnitNav(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            navHistory.setMonthlyChange(monthlyChange);
        } else {
            navHistory.setMonthlyChange(navHistory.getWeeklyChange());
        }

        // 查询一年前的净值记录
        LocalDate yearAgo = navHistory.getNavDate().minusYears(1);
        Optional<ProductNavHistory> yearNav = navHistoryRepository.findTopByProductIdAndNavDateLessThanEqualOrderByNavDateDesc(
                navHistory.getProductId(), yearAgo);

        // 计算年涨跌幅
        if (yearNav.isPresent() && yearNav.get().getUnitNav().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal yearlyChange = navHistory.getUnitNav().subtract(yearNav.get().getUnitNav())
                    .divide(yearNav.get().getUnitNav(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            navHistory.setYearlyChange(yearlyChange);
        } else {
            navHistory.setYearlyChange(navHistory.getMonthlyChange());
        }

        // 查询最早的净值记录（成立以来）
        Optional<ProductNavHistory> inceptionNav = navHistoryRepository.findTopByProductIdOrderByNavDateAsc(
                navHistory.getProductId());

        // 计算成立以来涨跌幅
        if (inceptionNav.isPresent() && inceptionNav.get().getUnitNav().compareTo(BigDecimal.ZERO) > 0) {
            BigDecimal sinceInceptionChange = navHistory.getUnitNav().subtract(inceptionNav.get().getUnitNav())
                    .divide(inceptionNav.get().getUnitNav(), 4, RoundingMode.HALF_UP)
                    .multiply(new BigDecimal("100"));
            navHistory.setSinceInceptionChange(sinceInceptionChange);
        } else {
            navHistory.setSinceInceptionChange(navHistory.getYearlyChange());
        }
    }

    /**
     * 更新产品最新净值
     *
     * @param product       产品实体
     * @param unitNav       单位净值
     * @param accumulatedNav 累计净值
     */
    private void updateProductLatestNav(Product product, BigDecimal unitNav, BigDecimal accumulatedNav) {
        product.setUnitNav(unitNav);
        product.setAccumulatedNav(accumulatedNav);
        productRepository.save(product);
        log.info("Updated product latest NAV: {}, unitNav={}, accumulatedNav={}", 
                product.getProductCode(), unitNav, accumulatedNav);
    }
}