package com.citi.wmp.product.service.impl;

import com.citi.wmp.common.exception.BusinessException;
import com.citi.wmp.common.model.Result;
import com.citi.wmp.product.dto.ProductDTO;
import com.citi.wmp.product.dto.ProductTagDTO;
import com.citi.wmp.product.dto.request.CreateProductRequest;
import com.citi.wmp.product.dto.request.ProductQueryRequest;
import com.citi.wmp.product.dto.request.UpdateProductRequest;
import com.citi.wmp.product.entity.Product;
import com.citi.wmp.product.entity.Product.ProductStatus;
import com.citi.wmp.product.entity.ProductTagRelation;
import com.citi.wmp.product.mapper.ProductMapper;
import com.citi.wmp.product.repository.ProductRepository;
import com.citi.wmp.product.repository.ProductTagRelationRepository;
import com.citi.wmp.product.repository.ProductTagRepository;
import com.citi.wmp.product.service.ProductService;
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
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

/**
 * 产品服务实现类
 * <p>
 * 实现产品相关的业务操作
 * 
 * @author Wealth Management Platform Team
 */
@Service
@RequiredArgsConstructor
public class ProductServiceImpl implements ProductService {

    private final ProductRepository productRepository;
    private final ProductTagRepository tagRepository;
    private final ProductTagRelationRepository tagRelationRepository;
    private final ProductMapper productMapper;

    /**
     * 创建产品
     *
     * @param request 创建产品请求
     * @return 创建的产品信息
     */
    @Override
    @Transactional
    public ProductDTO createProduct(CreateProductRequest request) {
        // 检查产品代码是否已存在
        if (productRepository.existsByProductCode(request.getProductCode())) {
            throw BusinessException.badRequest("产品代码已存在: " + request.getProductCode());
        }

        // 创建产品实体
        Product product = Product.builder()
                .productCode(request.getProductCode())
                .productName(request.getProductName())
                .productType(request.getProductType())
                .riskLevel(request.getRiskLevel())
                .status(ProductStatus.DRAFT) // 默认为草稿状态
                .summary(request.getSummary())
                .description(request.getDescription())
                .issuer(request.getIssuer())
                .manager(request.getManager())
                .custodian(request.getCustodian())
                .expectedReturn(request.getExpectedReturn())
                .unitNav(request.getUnitNav() != null ? request.getUnitNav() : BigDecimal.ONE) // 默认净值为1
                .accumulatedNav(request.getUnitNav() != null ? request.getUnitNav() : BigDecimal.ONE) // 默认累计净值等于单位净值
                .investmentTerm(request.getInvestmentTerm())
                .minInvestmentAmount(request.getMinInvestmentAmount())
                .incrementalAmount(request.getIncrementalAmount())
                .issueSize(request.getIssueSize())
                .soldAmount(BigDecimal.ZERO) // 初始已售规模为0
                .issueDate(request.getIssueDate())
                .subscriptionStartDate(request.getSubscriptionStartDate())
                .subscriptionEndDate(request.getSubscriptionEndDate())
                .establishmentDate(request.getEstablishmentDate())
                .maturityDate(request.getMaturityDate())
                .redeemable(request.getRedeemable() != null ? request.getRedeemable() : false)
                .redemptionRules(request.getRedemptionRules())
                .distributionMethod(request.getDistributionMethod())
                .feeStructure(request.getFeeStructure())
                .isRecommended(request.getIsRecommended() != null ? request.getIsRecommended() : false)
                .recommendationIndex(request.getRecommendationIndex())
                .build();

        // 保存产品
        Product savedProduct = productRepository.save(product);
        System.out.println("Created product: " + savedProduct.getProductCode());

        // 处理标签关联
        if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
            associateProductTags(savedProduct.getId(), request.getTagIds());
        }

        // 转换为DTO并返回
        return enrichProductDTO(productMapper.toDTO(savedProduct));
    }

    /**
     * 更新产品
     *
     * @param request 更新产品请求
     * @return 更新后的产品信息
     */
    @Override
    @Transactional
    @CacheEvict(value = "products", key = "#request.id")
    public ProductDTO updateProduct(UpdateProductRequest request) {
        // 查询产品
        Product product = productRepository.findById(request.getId())
                .orElseThrow(() -> BusinessException.notFound("产品不存在: " + request.getId()));

        // 更新产品信息
        if (StringUtils.hasText(request.getProductName())) {
            product.setProductName(request.getProductName());
        }
        if (request.getProductType() != null) {
            product.setProductType(request.getProductType());
        }
        if (request.getRiskLevel() != null) {
            product.setRiskLevel(request.getRiskLevel());
        }
        if (request.getStatus() != null) {
            product.setStatus(request.getStatus());
        }
        if (request.getSummary() != null) {
            product.setSummary(request.getSummary());
        }
        if (request.getDescription() != null) {
            product.setDescription(request.getDescription());
        }
        if (StringUtils.hasText(request.getIssuer())) {
            product.setIssuer(request.getIssuer());
        }
        if (request.getManager() != null) {
            product.setManager(request.getManager());
        }
        if (request.getCustodian() != null) {
            product.setCustodian(request.getCustodian());
        }
        if (request.getExpectedReturn() != null) {
            product.setExpectedReturn(request.getExpectedReturn());
        }
        if (request.getUnitNav() != null) {
            product.setUnitNav(request.getUnitNav());
        }
        if (request.getAccumulatedNav() != null) {
            product.setAccumulatedNav(request.getAccumulatedNav());
        }
        if (request.getInvestmentTerm() != null) {
            product.setInvestmentTerm(request.getInvestmentTerm());
        }
        if (request.getMinInvestmentAmount() != null) {
            product.setMinInvestmentAmount(request.getMinInvestmentAmount());
        }
        if (request.getIncrementalAmount() != null) {
            product.setIncrementalAmount(request.getIncrementalAmount());
        }
        if (request.getIssueSize() != null) {
            product.setIssueSize(request.getIssueSize());
        }
        if (request.getSoldAmount() != null) {
            product.setSoldAmount(request.getSoldAmount());
        }
        if (request.getIssueDate() != null) {
            product.setIssueDate(request.getIssueDate());
        }
        if (request.getSubscriptionStartDate() != null) {
            product.setSubscriptionStartDate(request.getSubscriptionStartDate());
        }
        if (request.getSubscriptionEndDate() != null) {
            product.setSubscriptionEndDate(request.getSubscriptionEndDate());
        }
        if (request.getEstablishmentDate() != null) {
            product.setEstablishmentDate(request.getEstablishmentDate());
        }
        if (request.getMaturityDate() != null) {
            product.setMaturityDate(request.getMaturityDate());
        }
        if (request.getRedeemable() != null) {
            product.setRedeemable(request.getRedeemable());
        }
        if (request.getRedemptionRules() != null) {
            product.setRedemptionRules(request.getRedemptionRules());
        }
        if (request.getDistributionMethod() != null) {
            product.setDistributionMethod(request.getDistributionMethod());
        }
        if (request.getFeeStructure() != null) {
            product.setFeeStructure(request.getFeeStructure());
        }
        if (request.getIsRecommended() != null) {
            product.setIsRecommended(request.getIsRecommended());
        }
        if (request.getRecommendationIndex() != null) {
            product.setRecommendationIndex(request.getRecommendationIndex());
        }

        // 保存更新后的产品
        Product updatedProduct = productRepository.save(product);
        System.out.println("Updated product: " + updatedProduct.getProductCode());

        // 处理标签关联
        if (request.getTagIds() != null) {
            // 先删除现有关联
            tagRelationRepository.deleteAllByProductId(updatedProduct.getId());
            // 添加新关联
            if (!request.getTagIds().isEmpty()) {
                associateProductTags(updatedProduct.getId(), request.getTagIds());
            }
        }

        // 转换为DTO并返回
        return enrichProductDTO(productMapper.toDTO(updatedProduct));
    }

    /**
     * 根据ID查询产品
     *
     * @param id 产品ID
     * @return 产品信息
     */
    @Override
    @Cacheable(value = "products", key = "#id")
    public ProductDTO getProductById(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("产品不存在: " + id));
        return enrichProductDTO(productMapper.toDTO(product));
    }

    /**
     * 根据产品代码查询产品
     *
     * @param productCode 产品代码
     * @return 产品信息
     */
    @Override
    @Cacheable(value = "products", key = "#productCode")
    public ProductDTO getProductByCode(String productCode) {
        Product product = productRepository.findByProductCode(productCode)
                .orElseThrow(() -> BusinessException.notFound("产品不存在: " + productCode));
        return enrichProductDTO(productMapper.toDTO(product));
    }

    /**
     * 根据条件查询产品列表
     *
     * @param request 查询条件
     * @return 产品分页列表
     */
    @Override
    public Page<ProductDTO> queryProducts(ProductQueryRequest request) {
        // 构建查询条件
        Specification<Product> spec = buildProductSpecification(request);

        // 构建分页和排序
        Pageable pageable = buildPageable(request);

        // 执行查询
        Page<Product> productPage;
        if (Boolean.TRUE.equals(request.getIsHot())) {
            // 查询热门产品
            productPage = productRepository.findAll(spec.and((root, query, cb) ->
                    cb.equal(root.get("status"), ProductStatus.OPEN_FOR_SALE)), pageable);
        } else if (Boolean.TRUE.equals(request.getIsNew())) {
            // 查询新产品（最近30天发行）
            LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
            productPage = productRepository.findAll(spec.and((root, query, cb) ->
                    cb.and(
                            cb.greaterThanOrEqualTo(root.get("issueDate"), thirtyDaysAgo),
                            cb.or(
                                    cb.equal(root.get("status"), ProductStatus.OPEN_FOR_SALE),
                                    cb.equal(root.get("status"), ProductStatus.SUBSCRIPTION_PERIOD)
                            )
                    )), pageable);
        } else if (Boolean.TRUE.equals(request.getIsSoonToMaturity())) {
            // 查询即将到期产品（30天内到期）
            LocalDate today = LocalDate.now();
            LocalDate thirtyDaysLater = today.plusDays(30);
            productPage = productRepository.findAll(spec.and((root, query, cb) ->
                    cb.and(
                            cb.lessThanOrEqualTo(root.get("maturityDate"), thirtyDaysLater),
                            cb.greaterThanOrEqualTo(root.get("maturityDate"), today),
                            cb.equal(root.get("status"), ProductStatus.RUNNING)
                    )), pageable);
        } else {
            // 普通查询
            productPage = productRepository.findAll(spec, pageable);
        }

        // 转换为DTO并返回
        return productPage.map(product -> enrichProductDTO(productMapper.toDTO(product)));
    }

    /**
     * 删除产品
     *
     * @param id 产品ID
     * @return 是否删除成功
     */
    @Override
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public boolean deleteProduct(Long id) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("产品不存在: " + id));

        // 检查产品状态，只有草稿状态的产品才能删除
        if (product.getStatus() != ProductStatus.DRAFT) {
            throw BusinessException.badRequest("只能删除草稿状态的产品");
        }

        // 删除产品标签关联
        tagRelationRepository.deleteAllByProductId(id);

        // 删除产品
        productRepository.delete(product);
        System.out.println("Deleted product: " + product.getProductCode());

        return true;
    }

    /**
     * 查询推荐产品列表
     *
     * @param limit 限制数量
     * @return 推荐产品列表
     */
    @Override
    @Cacheable(value = "recommendedProducts", key = "#limit")
    public List<ProductDTO> getRecommendedProducts(int limit) {
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Direction.DESC, "recommendationIndex"));
        Page<Product> productPage = productRepository.findRecommendedProducts(pageable);
        return productPage.getContent().stream()
                .map(product -> enrichProductDTO(productMapper.toDTO(product)))
                .collect(Collectors.toList());
    }

    /**
     * 查询热门产品列表
     *
     * @param limit 限制数量
     * @return 热门产品列表
     */
    @Override
    @Cacheable(value = "hotProducts", key = "#limit")
    public List<ProductDTO> getHotProducts(int limit) {
        Pageable pageable = PageRequest.of(0, limit);
        List<Product> products = productRepository.findHotProducts(pageable);
        return products.stream()
                .map(product -> enrichProductDTO(productMapper.toDTO(product)))
                .collect(Collectors.toList());
    }

    /**
     * 查询新产品列表（最近30天发行）
     *
     * @param limit 限制数量
     * @return 新产品列表
     */
    @Override
    @Cacheable(value = "newProducts", key = "#limit")
    public List<ProductDTO> getNewProducts(int limit) {
        LocalDate thirtyDaysAgo = LocalDate.now().minusDays(30);
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Direction.DESC, "issueDate"));
        Page<Product> productPage = productRepository.findNewProducts(thirtyDaysAgo, pageable);
        return productPage.getContent().stream()
                .map(product -> enrichProductDTO(productMapper.toDTO(product)))
                .collect(Collectors.toList());
    }

    /**
     * 查询即将到期产品列表（30天内到期）
     *
     * @param limit 限制数量
     * @return 即将到期产品列表
     */
    @Override
    @Cacheable(value = "soonToMaturityProducts", key = "#limit")
    public List<ProductDTO> getSoonToMaturityProducts(int limit) {
        LocalDate today = LocalDate.now();
        LocalDate thirtyDaysLater = today.plusDays(30);
        Pageable pageable = PageRequest.of(0, limit, Sort.by(Direction.ASC, "maturityDate"));
        Page<Product> productPage = productRepository.findSoonToMaturityProducts(today, thirtyDaysLater, pageable);
        return productPage.getContent().stream()
                .map(product -> enrichProductDTO(productMapper.toDTO(product)))
                .collect(Collectors.toList());
    }

    /**
     * 更新产品状态
     *
     * @param id     产品ID
     * @param status 产品状态
     * @return 更新后的产品信息
     */
    @Override
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public ProductDTO updateProductStatus(Long id, ProductStatus status) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("产品不存在: " + id));

        // 检查状态转换是否合法
        validateStatusTransition(product.getStatus(), status);

        // 更新状态
        product.setStatus(status);
        Product updatedProduct = productRepository.save(product);
        System.out.println("Updated product status: " + product.getProductCode() + " -> " + status);

        return enrichProductDTO(productMapper.toDTO(updatedProduct));
    }

    /**
     * 更新产品净值
     *
     * @param id          产品ID
     * @param unitNav     单位净值
     * @param accumulatedNav 累计净值
     * @return 更新后的产品信息
     */
    @Override
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public ProductDTO updateProductNav(Long id, BigDecimal unitNav, BigDecimal accumulatedNav) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("产品不存在: " + id));

        // 检查产品状态，只有运行中的产品才能更新净值
        if (product.getStatus() != ProductStatus.RUNNING) {
            throw BusinessException.badRequest("只有运行中的产品才能更新净值");
        }

        // 更新净值
        if (unitNav != null) {
            product.setUnitNav(unitNav);
        }
        if (accumulatedNav != null) {
            product.setAccumulatedNav(accumulatedNav);
        }

        Product updatedProduct = productRepository.save(product);
        System.out.println("Updated product NAV: " + product.getProductCode() + ", unitNav=" + unitNav + ", accumulatedNav=" + accumulatedNav);

        return enrichProductDTO(productMapper.toDTO(updatedProduct));
    }

    /**
     * 更新产品已售规模
     *
     * @param id         产品ID
     * @param soldAmount 已售规模
     * @return 更新后的产品信息
     */
    @Override
    @Transactional
    @CacheEvict(value = "products", key = "#id")
    public ProductDTO updateProductSoldAmount(Long id, BigDecimal soldAmount) {
        Product product = productRepository.findById(id)
                .orElseThrow(() -> BusinessException.notFound("产品不存在: " + id));

        // 检查产品状态，只有认购期或可售状态的产品才能更新已售规模
        if (product.getStatus() != ProductStatus.SUBSCRIPTION_PERIOD && 
            product.getStatus() != ProductStatus.OPEN_FOR_SALE) {
            throw BusinessException.badRequest("只有认购期或可售状态的产品才能更新已售规模");
        }

        // 检查已售规模是否超过发行规模
        if (product.getIssueSize() != null && soldAmount.compareTo(product.getIssueSize()) > 0) {
            throw BusinessException.badRequest("已售规模不能超过发行规模");
        }

        // 更新已售规模
        product.setSoldAmount(soldAmount);
        Product updatedProduct = productRepository.save(product);
        System.out.println("Updated product sold amount: " + product.getProductCode() + ", soldAmount=" + soldAmount);

        return enrichProductDTO(productMapper.toDTO(updatedProduct));
    }

    /**
     * 检查产品代码是否已存在
     *
     * @param productCode 产品代码
     * @return 是否存在
     */
    @Override
    public boolean isProductCodeExists(String productCode) {
        return productRepository.existsByProductCode(productCode);
    }

    /**
     * 关联产品和标签
     *
     * @param productId 产品ID
     * @param tagIds    标签ID列表
     */
    private void associateProductTags(Long productId, List<Long> tagIds) {
        List<ProductTagRelation> relations = new ArrayList<>();
        for (Long tagId : tagIds) {
            // 检查标签是否存在
            if (!tagRepository.existsById(tagId)) {
                System.out.println("Tag not found: " + tagId);
                continue;
            }
            // 创建关联关系
            ProductTagRelation relation = ProductTagRelation.builder()
                    .productId(productId)
                    .tagId(tagId)
                    .weight(1) // 默认权重为1
                    .build();
            relations.add(relation);
        }
        // 批量保存关联关系
        if (!relations.isEmpty()) {
            tagRelationRepository.saveAll(relations);
            System.out.println("Associated product " + productId + " with " + relations.size() + " tags");
        }
    }

    /**
     * 丰富产品DTO信息，添加标签等相关信息
     *
     * @param productDTO 产品DTO
     * @return 丰富后的产品DTO
     */
    private ProductDTO enrichProductDTO(ProductDTO productDTO) {
        // 查询产品关联的标签
        List<ProductTagRelation> relations = tagRelationRepository.findByProductId(productDTO.getId());
        if (!relations.isEmpty()) {
            List<Long> tagIds = relations.stream()
                    .map(ProductTagRelation::getTagId)
                    .collect(Collectors.toList());
            
            // 查询标签信息
            List<ProductTagDTO> tagDTOs = tagRepository.findByIdIn(tagIds).stream()
                    .map(tag -> {
                        ProductTagDTO tagDTO = productMapper.toTagDTO(tag);
                        // 查找关联权重
                        Optional<ProductTagRelation> relation = relations.stream()
                                .filter(r -> r.getTagId().equals(tag.getId()))
                                .findFirst();
                        relation.ifPresent(r -> tagDTO.setWeight(r.getWeight()));
                        return tagDTO;
                    })
                    .collect(Collectors.toList());
            
            productDTO.setTags(tagDTOs);
        }
        return productDTO;
    }

    /**
     * 构建产品查询条件
     *
     * @param request 查询请求
     * @return 查询条件
     */
    private Specification<Product> buildProductSpecification(ProductQueryRequest request) {
        return (root, query, cb) -> {
            List<Predicate> predicates = new ArrayList<>();

            // 产品代码
            if (StringUtils.hasText(request.getProductCode())) {
                predicates.add(cb.equal(root.get("productCode"), request.getProductCode()));
            }

            // 产品名称（模糊查询）
            if (StringUtils.hasText(request.getProductName())) {
                predicates.add(cb.like(root.get("productName"), "%" + request.getProductName() + "%"));
            }

            // 产品类型
            if (request.getProductType() != null) {
                predicates.add(cb.equal(root.get("productType"), request.getProductType()));
            }

            // 风险等级
            if (request.getRiskLevel() != null) {
                predicates.add(cb.equal(root.get("riskLevel"), request.getRiskLevel()));
            }

            // 产品状态
            if (request.getStatus() != null) {
                predicates.add(cb.equal(root.get("status"), request.getStatus()));
            }

            // 发行机构
            if (StringUtils.hasText(request.getIssuer())) {
                predicates.add(cb.equal(root.get("issuer"), request.getIssuer()));
            }

            // 预期收益率范围
            if (request.getMinExpectedReturn() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("expectedReturn"), request.getMinExpectedReturn()));
            }
            if (request.getMaxExpectedReturn() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("expectedReturn"), request.getMaxExpectedReturn()));
            }

            // 投资期限范围
            if (request.getMinInvestmentTerm() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("investmentTerm"), request.getMinInvestmentTerm()));
            }
            if (request.getMaxInvestmentTerm() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("investmentTerm"), request.getMaxInvestmentTerm()));
            }

            // 起投金额范围
            if (request.getMinInvestmentAmount() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("minInvestmentAmount"), request.getMinInvestmentAmount()));
            }
            if (request.getMaxInvestmentAmount() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("minInvestmentAmount"), request.getMaxInvestmentAmount()));
            }

            // 发行日期范围
            if (request.getIssueDateStart() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("issueDate"), request.getIssueDateStart()));
            }
            if (request.getIssueDateEnd() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("issueDate"), request.getIssueDateEnd()));
            }

            // 到期日期范围
            if (request.getMaturityDateStart() != null) {
                predicates.add(cb.greaterThanOrEqualTo(root.get("maturityDate"), request.getMaturityDateStart()));
            }
            if (request.getMaturityDateEnd() != null) {
                predicates.add(cb.lessThanOrEqualTo(root.get("maturityDate"), request.getMaturityDateEnd()));
            }

            // 是否可赎回
            if (request.getRedeemable() != null) {
                predicates.add(cb.equal(root.get("redeemable"), request.getRedeemable()));
            }

            // 是否推荐产品
            if (request.getIsRecommended() != null) {
                predicates.add(cb.equal(root.get("isRecommended"), request.getIsRecommended()));
            }

            // 标签ID列表（查询包含任一标签的产品）
            if (request.getTagIds() != null && !request.getTagIds().isEmpty()) {
                // 使用子查询查找关联了指定标签的产品ID
                query.distinct(true); // 确保结果不重复
                List<Long> productIds = tagRelationRepository.findByTagIdIn(request.getTagIds()).stream()
                        .map(ProductTagRelation::getProductId)
                        .collect(Collectors.toList());
                if (!productIds.isEmpty()) {
                    predicates.add(root.get("id").in(productIds));
                } else {
                    // 如果没有找到关联的产品，返回空结果
                    predicates.add(cb.equal(cb.literal(1), 0));
                }
            }

            // 排除已删除的产品
            predicates.add(cb.equal(root.get("deleted"), false));

            return cb.and(predicates.toArray(new Predicate[0]));
        };
    }

    /**
     * 构建分页和排序
     *
     * @param request 查询请求
     * @return 分页对象
     */
    private Pageable buildPageable(ProductQueryRequest request) {
        int page = request.getPage() != null ? request.getPage() : 0;
        int size = request.getSize() != null ? request.getSize() : 10;

        // 默认按创建时间降序排序
        String sortBy = StringUtils.hasText(request.getSortBy()) ? request.getSortBy() : "createdAt";
        Direction direction = "asc".equalsIgnoreCase(request.getSortDirection()) ? Direction.ASC : Direction.DESC;

        return PageRequest.of(page, size, Sort.by(direction, sortBy));
    }

    /**
     * 验证产品状态转换是否合法
     *
     * @param currentStatus 当前状态
     * @param newStatus     新状态
     */
    private void validateStatusTransition(ProductStatus currentStatus, ProductStatus newStatus) {
        // 状态转换规则
        switch (currentStatus) {
            case DRAFT:
                // 草稿状态可以转换为认购期或可售状态
                if (newStatus != ProductStatus.SUBSCRIPTION_PERIOD && newStatus != ProductStatus.OPEN_FOR_SALE) {
                    throw BusinessException.badRequest("草稿状态只能转换为认购期或可售状态");
                }
                break;
            case SUBSCRIPTION_PERIOD:
                // 认购期状态可以转换为可售、运行中或已取消状态
                if (newStatus != ProductStatus.OPEN_FOR_SALE && newStatus != ProductStatus.RUNNING && 
                    newStatus != ProductStatus.CANCELLED) {
                    throw BusinessException.badRequest("认购期状态只能转换为可售、运行中或已取消状态");
                }
                break;
            case OPEN_FOR_SALE:
                // 可售状态可以转换为运行中、已售罄或已取消状态
                if (newStatus != ProductStatus.RUNNING && newStatus != ProductStatus.SOLD_OUT && 
                    newStatus != ProductStatus.CANCELLED) {
                    throw BusinessException.badRequest("可售状态只能转换为运行中、已售罄或已取消状态");
                }
                break;
            case RUNNING:
                // 运行中状态可以转换为已到期状态
                if (newStatus != ProductStatus.MATURED) {
                    throw BusinessException.badRequest("运行中状态只能转换为已到期状态");
                }
                break;
            case SOLD_OUT:
                // 已售罄状态可以转换为运行中状态
                if (newStatus != ProductStatus.RUNNING) {
                    throw BusinessException.badRequest("已售罄状态只能转换为运行中状态");
                }
                break;
            case MATURED:
            case CANCELLED:
                // 已到期和已取消状态是终态，不能再转换
                throw BusinessException.badRequest("当前状态不能再转换");
            default:
                throw BusinessException.badRequest("未知的产品状态");
        }
    }
}