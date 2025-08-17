package com.citi.wmp.product;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.client.discovery.EnableDiscoveryClient;
import org.springframework.cloud.openfeign.EnableFeignClients;

/**
 * 产品服务应用入口
 * <p>
 * 产品服务负责管理理财产品的全生命周期，包括：
 * 1. 产品创建与管理：创建、修改、查询产品信息
 * 2. 产品定价：计算产品的净值、收益率等
 * 3. 产品状态管理：管理产品的发行、认购、成立、到期等状态
 * 4. 产品分类与标签：对产品进行分类和打标，便于检索
 * 
 * @author Wealth Management Platform Team
 */
@SpringBootApplication(scanBasePackages = {"com.citi.wmp.product", "com.citi.wmp.common"})
@EnableDiscoveryClient
@EnableFeignClients
public class ProductServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(ProductServiceApplication.class, args);
    }
}