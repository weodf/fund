# 理财产品交易平台 (Wealth Management Platform)

## 项目概述

本项目是为Citi Bank北美零售银行部门设计的新一代理财产品交易平台，旨在解决现有系统面临的性能瓶颈、架构局限和客户体验问题。通过微服务架构重构，提升系统性能、可扩展性和业务敏捷性。

### 业务目标

- 支持峰值TPS 10,000，日交易量承载能力达到50万笔
- API响应时间P99 < 200ms，P95 < 100ms
- 系统可用性达到99.95%（月度停机时间不超过22分钟）
- 支持500+理财产品同时在线销售
- 覆盖300万月活跃用户
- 新产品上线时间缩短至1周
- 支持实时风险评估和合规检查

## 系统架构

### 微服务架构

系统采用微服务架构，部署在OpenShift容器平台上，主要包含以下服务：

- **API Gateway**：统一的API入口和流量管理
- **Product Service**：产品信息管理和库存控制
- **Trading Service**：交易流程编排和订单管理
- **Account Service**：账户和持仓管理
- **Risk Service**：风险评估和合规检查
- **Notification Service**：多渠道消息通知

### 技术栈

- **后端框架**：Spring Boot, Spring Cloud
- **数据存储**：MySQL 8.0, Redis Cluster
- **消息队列**：Kafka
- **搜索引擎**：Elasticsearch
- **容器平台**：OpenShift 4.12
- **监控工具**：Prometheus, Grafana, ELK Stack

## 核心功能

- 理财产品的展示、搜索、筛选
- 产品购买、赎回的完整交易流程
- 用户持仓查询和收益展示
- 风险评估和适当性匹配
- 交易记录和电子对账单

## 高性能设计

- 多级缓存架构（本地缓存+分布式缓存）
- 异步消息处理机制
- 分库分表策略
- 流量控制和熔断降级
- 分布式锁防止超售

## 项目结构

```
/wmp-platform
├── wmp-gateway           # API网关服务
├── wmp-product-service   # 产品服务
├── wmp-trading-service   # 交易服务
├── wmp-account-service   # 账户服务
├── wmp-risk-service      # 风险评估服务
├── wmp-notification      # 通知服务
├── wmp-common            # 公共组件和工具类
└── docs                  # 项目文档
```

## 部署架构

- 主数据中心：纽约，承载100%的交易流量
- 灾备中心：新泽西，热备状态，RPO < 1分钟，RTO < 30分钟
- OpenShift集群：3个Master节点，20个Worker节点，5个Infra节点

## 监控告警

- 业务指标：交易成功率、交易金额和笔数、产品销售进度、用户活跃度
- 性能指标：API响应时间、系统QPS和TPS、数据库响应时间、缓存命中率
- 系统指标：CPU和内存使用率、磁盘IO和网络IO、GC频率和耗时、线程池使用情况
- 错误指标：错误率和错误类型分布、异常堆栈Top10、超时请求统计、熔断降级次数