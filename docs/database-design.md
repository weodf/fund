# 数据库设计文档

## 概述

本文档描述了财富管理平台（WMP）的数据库设计，包括各个微服务的数据模型、表结构、索引设计和数据关系。

## 数据库架构

### 数据库选型

- **关系型数据库**: PostgreSQL 14+
  - 用于核心业务数据（产品、交易、账户、风险）
  - 支持ACID事务，数据一致性要求高
  - 支持JSON字段，灵活存储扩展数据

- **文档数据库**: MongoDB 5.0+
  - 用于通知服务、日志记录
  - 支持灵活的文档结构
  - 高性能读写，适合大量日志数据

- **缓存数据库**: Redis 6.0+
  - 用于缓存热点数据
  - 会话管理
  - 分布式锁

### 数据库分布策略

```
┌─────────────────┐    ┌─────────────────┐    ┌─────────────────┐
│   PostgreSQL    │    │    MongoDB      │    │     Redis       │
│                 │    │                 │    │                 │
│ • Product DB    │    │ • Notification  │    │ • Cache         │
│ • Trading DB    │    │ • Logs          │    │ • Session       │
│ • Account DB    │    │ • Audit Trail   │    │ • Lock          │
│ • Risk DB       │    │                 │    │                 │
└─────────────────┘    └─────────────────┘    └─────────────────┘
```

## 数据模型设计

### 1. Product Service 数据模型

#### 1.1 产品表 (products)

```sql
CREATE TABLE products (
    id VARCHAR(36) PRIMARY KEY,
    product_code VARCHAR(50) UNIQUE NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    product_type VARCHAR(50) NOT NULL,
    category VARCHAR(50) NOT NULL,
    sub_category VARCHAR(50),
    description TEXT,
    risk_level VARCHAR(20) NOT NULL,
    min_investment DECIMAL(20,2) NOT NULL DEFAULT 0,
    max_investment DECIMAL(20,2),
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    expected_return DECIMAL(8,4),
    actual_return DECIMAL(8,4),
    management_fee DECIMAL(8,4),
    subscription_fee DECIMAL(8,4),
    redemption_fee DECIMAL(8,4),
    lock_period INTEGER DEFAULT 0,
    liquidity VARCHAR(20) NOT NULL,
    status VARCHAR(20) NOT NULL DEFAULT 'DRAFT',
    launch_date DATE,
    maturity_date DATE,
    issuer VARCHAR(200),
    manager VARCHAR(200),
    custodian VARCHAR(200),
    investment_strategy TEXT,
    target_market TEXT,
    regulatory_info JSONB,
    performance_data JSONB,
    documents JSONB,
    extended_properties JSONB,
    tags TEXT[],
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(100),
    version INTEGER DEFAULT 1,
    remarks TEXT
);

-- 索引
CREATE INDEX idx_products_code ON products(product_code);
CREATE INDEX idx_products_type ON products(product_type);
CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_products_risk_level ON products(risk_level);
CREATE INDEX idx_products_status ON products(status);
CREATE INDEX idx_products_launch_date ON products(launch_date);
CREATE INDEX idx_products_created_at ON products(created_at);
CREATE INDEX idx_products_tags ON products USING GIN(tags);
```

#### 1.2 产品价格表 (product_prices)

```sql
CREATE TABLE product_prices (
    id VARCHAR(36) PRIMARY KEY,
    product_id VARCHAR(36) NOT NULL REFERENCES products(id),
    price_date DATE NOT NULL,
    nav DECIMAL(20,6) NOT NULL,
    unit_price DECIMAL(20,6) NOT NULL,
    accumulated_nav DECIMAL(20,6),
    daily_return DECIMAL(8,4),
    price_source VARCHAR(50),
    price_type VARCHAR(20) NOT NULL DEFAULT 'CLOSING',
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100)
);

-- 索引
CREATE UNIQUE INDEX idx_product_prices_unique ON product_prices(product_id, price_date, price_type);
CREATE INDEX idx_product_prices_date ON product_prices(price_date);
CREATE INDEX idx_product_prices_product ON product_prices(product_id);
```

### 2. Trading Service 数据模型

#### 2.1 交易订单表 (trading_orders)

```sql
CREATE TABLE trading_orders (
    id VARCHAR(36) PRIMARY KEY,
    order_no VARCHAR(50) UNIQUE NOT NULL,
    account_id VARCHAR(36) NOT NULL,
    product_id VARCHAR(36) NOT NULL,
    order_type VARCHAR(20) NOT NULL,
    transaction_type VARCHAR(20) NOT NULL,
    order_amount DECIMAL(20,2) NOT NULL,
    order_shares DECIMAL(20,6),
    order_price DECIMAL(20,6),
    executed_amount DECIMAL(20,2) DEFAULT 0,
    executed_shares DECIMAL(20,6) DEFAULT 0,
    executed_price DECIMAL(20,6),
    remaining_amount DECIMAL(20,2) DEFAULT 0,
    remaining_shares DECIMAL(20,6) DEFAULT 0,
    order_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    priority INTEGER DEFAULT 5,
    order_source VARCHAR(50),
    channel VARCHAR(50),
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    settlement_date DATE,
    expiry_time TIMESTAMP WITH TIME ZONE,
    fees JSONB,
    execution_details JSONB,
    risk_check_result JSONB,
    compliance_check_result JSONB,
    extended_properties JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(100),
    executed_at TIMESTAMP WITH TIME ZONE,
    cancelled_at TIMESTAMP WITH TIME ZONE,
    cancel_reason TEXT,
    remarks TEXT
);

-- 索引
CREATE INDEX idx_trading_orders_no ON trading_orders(order_no);
CREATE INDEX idx_trading_orders_account ON trading_orders(account_id);
CREATE INDEX idx_trading_orders_product ON trading_orders(product_id);
CREATE INDEX idx_trading_orders_status ON trading_orders(order_status);
CREATE INDEX idx_trading_orders_type ON trading_orders(order_type, transaction_type);
CREATE INDEX idx_trading_orders_created_at ON trading_orders(created_at);
CREATE INDEX idx_trading_orders_settlement ON trading_orders(settlement_date);
```

#### 2.2 交易执行表 (trade_executions)

```sql
CREATE TABLE trade_executions (
    id VARCHAR(36) PRIMARY KEY,
    execution_id VARCHAR(50) UNIQUE NOT NULL,
    order_id VARCHAR(36) NOT NULL REFERENCES trading_orders(id),
    account_id VARCHAR(36) NOT NULL,
    product_id VARCHAR(36) NOT NULL,
    execution_type VARCHAR(20) NOT NULL,
    executed_amount DECIMAL(20,2) NOT NULL,
    executed_shares DECIMAL(20,6) NOT NULL,
    execution_price DECIMAL(20,6) NOT NULL,
    total_amount DECIMAL(20,2) NOT NULL,
    fees DECIMAL(20,2) DEFAULT 0,
    net_amount DECIMAL(20,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    execution_time TIMESTAMP WITH TIME ZONE NOT NULL,
    settlement_date DATE NOT NULL,
    counterparty VARCHAR(200),
    execution_venue VARCHAR(100),
    execution_details JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100)
);

-- 索引
CREATE INDEX idx_trade_executions_id ON trade_executions(execution_id);
CREATE INDEX idx_trade_executions_order ON trade_executions(order_id);
CREATE INDEX idx_trade_executions_account ON trade_executions(account_id);
CREATE INDEX idx_trade_executions_product ON trade_executions(product_id);
CREATE INDEX idx_trade_executions_time ON trade_executions(execution_time);
CREATE INDEX idx_trade_executions_settlement ON trade_executions(settlement_date);
```

### 3. Account Service 数据模型

#### 3.1 账户表 (accounts)

```sql
CREATE TABLE accounts (
    id VARCHAR(36) PRIMARY KEY,
    account_no VARCHAR(50) UNIQUE NOT NULL,
    account_name VARCHAR(200) NOT NULL,
    account_type VARCHAR(20) NOT NULL,
    account_status VARCHAR(20) NOT NULL DEFAULT 'ACTIVE',
    customer_id VARCHAR(36) NOT NULL,
    customer_type VARCHAR(20) NOT NULL,
    base_currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    risk_profile VARCHAR(20),
    investment_experience VARCHAR(20),
    kyc_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    kyc_level VARCHAR(20),
    aml_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    compliance_status VARCHAR(20) NOT NULL DEFAULT 'PENDING',
    account_manager VARCHAR(100),
    branch_code VARCHAR(50),
    opening_date DATE NOT NULL,
    closing_date DATE,
    last_activity_date DATE,
    preferences JSONB,
    limits JSONB,
    restrictions JSONB,
    extended_properties JSONB,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(100),
    version INTEGER DEFAULT 1,
    remarks TEXT
);

-- 索引
CREATE INDEX idx_accounts_no ON accounts(account_no);
CREATE INDEX idx_accounts_customer ON accounts(customer_id);
CREATE INDEX idx_accounts_type ON accounts(account_type);
CREATE INDEX idx_accounts_status ON accounts(account_status);
CREATE INDEX idx_accounts_manager ON accounts(account_manager);
CREATE INDEX idx_accounts_opening_date ON accounts(opening_date);
```

#### 3.2 账户余额表 (account_balances)

```sql
CREATE TABLE account_balances (
    id VARCHAR(36) PRIMARY KEY,
    account_id VARCHAR(36) NOT NULL REFERENCES accounts(id),
    currency VARCHAR(10) NOT NULL,
    available_balance DECIMAL(20,2) NOT NULL DEFAULT 0,
    frozen_balance DECIMAL(20,2) NOT NULL DEFAULT 0,
    total_balance DECIMAL(20,2) NOT NULL DEFAULT 0,
    pending_settlement DECIMAL(20,2) NOT NULL DEFAULT 0,
    last_transaction_time TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version INTEGER DEFAULT 1
);

-- 索引
CREATE UNIQUE INDEX idx_account_balances_unique ON account_balances(account_id, currency);
CREATE INDEX idx_account_balances_account ON account_balances(account_id);
```

#### 3.3 持仓表 (account_positions)

```sql
CREATE TABLE account_positions (
    id VARCHAR(36) PRIMARY KEY,
    account_id VARCHAR(36) NOT NULL REFERENCES accounts(id),
    product_id VARCHAR(36) NOT NULL,
    position_type VARCHAR(20) NOT NULL DEFAULT 'LONG',
    total_shares DECIMAL(20,6) NOT NULL DEFAULT 0,
    available_shares DECIMAL(20,6) NOT NULL DEFAULT 0,
    frozen_shares DECIMAL(20,6) NOT NULL DEFAULT 0,
    average_cost DECIMAL(20,6) NOT NULL DEFAULT 0,
    total_cost DECIMAL(20,2) NOT NULL DEFAULT 0,
    market_value DECIMAL(20,2) NOT NULL DEFAULT 0,
    unrealized_pnl DECIMAL(20,2) NOT NULL DEFAULT 0,
    realized_pnl DECIMAL(20,2) NOT NULL DEFAULT 0,
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    first_purchase_date DATE,
    last_transaction_date DATE,
    last_valuation_date DATE,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version INTEGER DEFAULT 1
);

-- 索引
CREATE UNIQUE INDEX idx_account_positions_unique ON account_positions(account_id, product_id, position_type);
CREATE INDEX idx_account_positions_account ON account_positions(account_id);
CREATE INDEX idx_account_positions_product ON account_positions(product_id);
```

### 4. Risk Service 数据模型

#### 4.1 风险评估表 (risk_assessments)

```sql
CREATE TABLE risk_assessments (
    id VARCHAR(36) PRIMARY KEY,
    assessment_id VARCHAR(50) UNIQUE NOT NULL,
    account_id VARCHAR(36) NOT NULL,
    assessment_type VARCHAR(20) NOT NULL,
    assessment_date DATE NOT NULL,
    risk_score DECIMAL(8,2) NOT NULL,
    risk_level VARCHAR(20) NOT NULL,
    risk_capacity VARCHAR(20),
    risk_tolerance VARCHAR(20),
    assessment_method VARCHAR(50),
    questionnaire_data JSONB,
    financial_data JSONB,
    behavioral_data JSONB,
    assessment_result JSONB,
    recommendations JSONB,
    validity_period INTEGER DEFAULT 365,
    expiry_date DATE,
    assessor VARCHAR(100),
    review_status VARCHAR(20) DEFAULT 'PENDING',
    reviewed_by VARCHAR(100),
    reviewed_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(100),
    version INTEGER DEFAULT 1,
    remarks TEXT
);

-- 索引
CREATE INDEX idx_risk_assessments_id ON risk_assessments(assessment_id);
CREATE INDEX idx_risk_assessments_account ON risk_assessments(account_id);
CREATE INDEX idx_risk_assessments_date ON risk_assessments(assessment_date);
CREATE INDEX idx_risk_assessments_level ON risk_assessments(risk_level);
CREATE INDEX idx_risk_assessments_expiry ON risk_assessments(expiry_date);
```

#### 4.2 风险监控表 (risk_monitoring)

```sql
CREATE TABLE risk_monitoring (
    id VARCHAR(36) PRIMARY KEY,
    monitoring_id VARCHAR(50) UNIQUE NOT NULL,
    account_id VARCHAR(36) NOT NULL,
    product_id VARCHAR(36),
    monitoring_type VARCHAR(20) NOT NULL,
    risk_metric VARCHAR(50) NOT NULL,
    current_value DECIMAL(20,6) NOT NULL,
    threshold_value DECIMAL(20,6) NOT NULL,
    warning_level VARCHAR(20) NOT NULL,
    breach_status VARCHAR(20) NOT NULL DEFAULT 'NORMAL',
    monitoring_date DATE NOT NULL,
    monitoring_time TIMESTAMP WITH TIME ZONE NOT NULL,
    calculation_method VARCHAR(100),
    calculation_data JSONB,
    alert_triggered BOOLEAN DEFAULT FALSE,
    alert_sent_at TIMESTAMP WITH TIME ZONE,
    action_required BOOLEAN DEFAULT FALSE,
    action_taken VARCHAR(200),
    action_taken_at TIMESTAMP WITH TIME ZONE,
    action_taken_by VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    remarks TEXT
);

-- 索引
CREATE INDEX idx_risk_monitoring_id ON risk_monitoring(monitoring_id);
CREATE INDEX idx_risk_monitoring_account ON risk_monitoring(account_id);
CREATE INDEX idx_risk_monitoring_product ON risk_monitoring(product_id);
CREATE INDEX idx_risk_monitoring_type ON risk_monitoring(monitoring_type);
CREATE INDEX idx_risk_monitoring_metric ON risk_monitoring(risk_metric);
CREATE INDEX idx_risk_monitoring_date ON risk_monitoring(monitoring_date);
CREATE INDEX idx_risk_monitoring_breach ON risk_monitoring(breach_status);
CREATE INDEX idx_risk_monitoring_alert ON risk_monitoring(alert_triggered);
```

### 5. Notification Service 数据模型 (MongoDB)

#### 5.1 通知集合 (notifications)

```javascript
// MongoDB Collection: notifications
{
  _id: ObjectId,
  notificationId: String, // 唯一标识
  userId: String,
  accountId: String,
  notificationType: String, // EMAIL, SMS, PUSH, etc.
  category: String,
  priority: String, // HIGH, MEDIUM, LOW
  status: String, // PENDING, SENT, DELIVERED, FAILED, etc.
  title: String,
  content: String,
  templateId: String,
  templateData: Object,
  channels: [String], // 发送渠道
  scheduledTime: Date,
  sentTime: Date,
  deliveredTime: Date,
  readTime: Date,
  expiryTime: Date,
  retryCount: Number,
  maxRetries: Number,
  failureReason: String,
  relatedEntityType: String, // ORDER, ACCOUNT, PRODUCT, etc.
  relatedEntityId: String,
  sourceSystem: String,
  tags: [String],
  extendedProperties: Object,
  createdAt: Date,
  createdBy: String,
  updatedAt: Date,
  updatedBy: String,
  version: Number
}

// 索引
db.notifications.createIndex({ "notificationId": 1 }, { unique: true })
db.notifications.createIndex({ "userId": 1 })
db.notifications.createIndex({ "accountId": 1 })
db.notifications.createIndex({ "notificationType": 1 })
db.notifications.createIndex({ "status": 1 })
db.notifications.createIndex({ "priority": 1 })
db.notifications.createIndex({ "scheduledTime": 1 })
db.notifications.createIndex({ "createdAt": 1 })
db.notifications.createIndex({ "tags": 1 })
db.notifications.createIndex({ "relatedEntityType": 1, "relatedEntityId": 1 })
```

#### 5.2 通知模板集合 (notification_templates)

```javascript
// MongoDB Collection: notification_templates
{
  _id: ObjectId,
  templateCode: String, // 唯一标识
  templateName: String,
  description: String,
  notificationType: String,
  channel: String,
  language: String,
  category: String,
  status: String, // ACTIVE, INACTIVE, DRAFT
  subject: String,
  content: String,
  contentType: String, // TEXT, HTML, MARKDOWN
  templateEngine: String, // FREEMARKER, VELOCITY, THYMELEAF
  variables: [Object], // 模板变量定义
  validationRules: Object,
  priority: Number,
  effectiveTime: Date,
  expiryTime: Date,
  usageCount: Number,
  lastUsedTime: Date,
  version: Number,
  isDefault: Boolean,
  approvalStatus: String,
  approvedBy: String,
  approvedAt: Date,
  tags: [String],
  extendedProperties: Object,
  createdAt: Date,
  createdBy: String,
  updatedAt: Date,
  updatedBy: String
}

// 索引
db.notification_templates.createIndex({ "templateCode": 1 }, { unique: true })
db.notification_templates.createIndex({ "notificationType": 1 })
db.notification_templates.createIndex({ "channel": 1 })
db.notification_templates.createIndex({ "status": 1 })
db.notification_templates.createIndex({ "category": 1 })
db.notification_templates.createIndex({ "language": 1 })
db.notification_templates.createIndex({ "createdAt": 1 })
```

## 数据关系图

```
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│   Product   │────▶│   Trading   │────▶│   Account   │
│             │     │             │     │             │
│ • products  │     │ • orders    │     │ • accounts  │
│ • prices    │     │ • executions│     │ • balances  │
└─────────────┘     └─────────────┘     │ • positions │
       │                   │             └─────────────┘
       │                   │                     │
       │                   │                     │
       ▼                   ▼                     ▼
┌─────────────┐     ┌─────────────┐     ┌─────────────┐
│    Risk     │     │Notification │     │   Audit     │
│             │     │             │     │             │
│ • assessment│     │ • messages  │     │ • logs      │
│ • monitoring│     │ • templates │     │ • events    │
└─────────────┘     └─────────────┘     └─────────────┘
```

## 数据一致性策略

### 1. 事务管理

- **单服务内事务**: 使用数据库本地事务
- **跨服务事务**: 使用Saga模式或事件驱动架构
- **最终一致性**: 通过消息队列确保数据最终一致

### 2. 数据同步

- **实时同步**: 关键业务数据通过事件实时同步
- **批量同步**: 非关键数据通过定时任务批量同步
- **补偿机制**: 提供数据修复和补偿机制

### 3. 数据版本控制

- **乐观锁**: 使用版本号防止并发更新冲突
- **审计日志**: 记录所有数据变更历史
- **数据快照**: 定期创建数据快照用于恢复

## 性能优化策略

### 1. 索引优化

- **复合索引**: 根据查询模式创建复合索引
- **部分索引**: 对常用查询条件创建部分索引
- **索引监控**: 定期监控索引使用情况和性能

### 2. 分区策略

- **时间分区**: 按时间对历史数据进行分区
- **范围分区**: 按业务范围对数据进行分区
- **哈希分区**: 按哈希值对数据进行分区

### 3. 缓存策略

- **查询缓存**: 缓存频繁查询的结果
- **对象缓存**: 缓存完整的业务对象
- **分布式缓存**: 使用Redis进行分布式缓存

## 数据安全

### 1. 数据加密

- **传输加密**: 使用TLS加密数据传输
- **存储加密**: 对敏感数据进行存储加密
- **字段加密**: 对特定敏感字段进行加密

### 2. 访问控制

- **角色权限**: 基于角色的数据访问控制
- **行级安全**: 实现行级数据安全策略
- **审计跟踪**: 记录所有数据访问和操作

### 3. 数据脱敏

- **开发环境**: 对生产数据进行脱敏处理
- **测试环境**: 使用脱敏数据进行测试
- **报表数据**: 对报表中的敏感数据进行脱敏

## 备份与恢复

### 1. 备份策略

- **全量备份**: 每日进行全量数据备份
- **增量备份**: 每小时进行增量备份
- **实时备份**: 关键数据实时备份到异地

### 2. 恢复策略

- **点时间恢复**: 支持任意时间点的数据恢复
- **灾难恢复**: 制定完整的灾难恢复计划
- **恢复测试**: 定期进行恢复测试验证

## 监控与告警

### 1. 性能监控

- **查询性能**: 监控慢查询和性能瓶颈
- **连接池**: 监控数据库连接池状态
- **资源使用**: 监控CPU、内存、磁盘使用情况

### 2. 业务监控

- **数据质量**: 监控数据完整性和一致性
- **业务指标**: 监控关键业务指标变化
- **异常检测**: 自动检测数据异常情况

### 3. 告警机制

- **阈值告警**: 基于阈值的自动告警
- **趋势告警**: 基于趋势分析的预警
- **多渠道通知**: 支持邮件、短信、钉钉等多种告警方式

---

*本文档将随着系统发展持续更新和完善。*