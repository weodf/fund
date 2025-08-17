package com.citi.wmp.account;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.cloud.netflix.eureka.EnableEurekaClient;
import org.springframework.cloud.openfeign.EnableFeignClients;
import org.springframework.data.jpa.repository.config.EnableJpaAuditing;
import org.springframework.transaction.annotation.EnableTransactionManagement;

/**
 * 账户服务启动类
 * <p>
 * 提供账户管理、资产管理、交易记录等功能
 *
 * @author Wealth Management Platform Team
 */
@SpringBootApplication(scanBasePackages = {"com.citi.wmp.account", "com.citi.wmp.common"})
@EnableEurekaClient
@EnableFeignClients
@EnableJpaAuditing
@EnableTransactionManagement
public class AccountServiceApplication {

    public static void main(String[] args) {
        SpringApplication.run(AccountServiceApplication.class, args);
    }
}