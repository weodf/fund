package com.citi.wmp.product.service;

import com.citi.wmp.product.dto.ProductDTO;
import com.citi.wmp.product.dto.request.CreateProductRequest;
import com.citi.wmp.product.dto.request.ProductQueryRequest;
import com.citi.wmp.product.dto.request.UpdateProductRequest;
import com.citi.wmp.product.entity.Product;
import org.springframework.data.domain.Page;

import java.util.List;

/**
 * 产品服务接口
 * <p>
 * 定义产品相关的业务操作方法
 * 
 * @author Wealth Management Platform Team
 */
public interface ProductService {

    /**
     * 创建产品
     *
     * @param request 创建产品请求
     * @return 创建的产品信息
     */
    ProductDTO createProduct(CreateProductRequest request);

    /**
     * 更新产品
     *
     * @param request 更新产品请求
     * @return 更新后的产品信息
     */
    ProductDTO updateProduct(UpdateProductRequest request);

    /**
     * 根据ID查询产品
     *
     * @param id 产品ID
     * @return 产品信息
     */
    ProductDTO getProductById(Long id);

    /**
     * 根据产品代码查询产品
     *
     * @param productCode 产品代码
     * @return 产品信息
     */
    ProductDTO getProductByCode(String productCode);

    /**
     * 根据条件查询产品列表
     *
     * @param request 查询条件
     * @return 产品分页列表
     */
    Page<ProductDTO> queryProducts(ProductQueryRequest request);

    /**
     * 删除产品
     *
     * @param id 产品ID
     * @return 是否删除成功
     */
    boolean deleteProduct(Long id);

    /**
     * 查询推荐产品列表
     *
     * @param limit 限制数量
     * @return 推荐产品列表
     */
    List<ProductDTO> getRecommendedProducts(int limit);

    /**
     * 查询热门产品列表
     *
     * @param limit 限制数量
     * @return 热门产品列表
     */
    List<ProductDTO> getHotProducts(int limit);

    /**
     * 查询新产品列表（最近30天发行）
     *
     * @param limit 限制数量
     * @return 新产品列表
     */
    List<ProductDTO> getNewProducts(int limit);

    /**
     * 查询即将到期产品列表（30天内到期）
     *
     * @param limit 限制数量
     * @return 即将到期产品列表
     */
    List<ProductDTO> getSoonToMaturityProducts(int limit);

    /**
     * 更新产品状态
     *
     * @param id     产品ID
     * @param status 产品状态
     * @return 更新后的产品信息
     */
    ProductDTO updateProductStatus(Long id, Product.ProductStatus status);

    /**
     * 更新产品净值
     *
     * @param id          产品ID
     * @param unitNav     单位净值
     * @param accumulatedNav 累计净值
     * @return 更新后的产品信息
     */
    ProductDTO updateProductNav(Long id, java.math.BigDecimal unitNav, java.math.BigDecimal accumulatedNav);

    /**
     * 更新产品已售规模
     *
     * @param id         产品ID
     * @param soldAmount 已售规模
     * @return 更新后的产品信息
     */
    ProductDTO updateProductSoldAmount(Long id, java.math.BigDecimal soldAmount);

    /**
     * 检查产品代码是否已存在
     *
     * @param productCode 产品代码
     * @return 是否存在
     */
    boolean isProductCodeExists(String productCode);
}