-- 财富管理平台数据库初始化脚本
-- Database: Wealth Management Platform (WMP)
-- Version: 1.0
-- Created: 2024

-- ============================================================================
-- 1. 创建数据库和用户
-- ============================================================================

-- 创建数据库
CREATE DATABASE wmp_product;
CREATE DATABASE wmp_trading;
CREATE DATABASE wmp_account;
CREATE DATABASE wmp_risk;

-- 创建用户
CREATE USER wmp_product_user WITH PASSWORD 'wmp_product_2024!';
CREATE USER wmp_trading_user WITH PASSWORD 'wmp_trading_2024!';
CREATE USER wmp_account_user WITH PASSWORD 'wmp_account_2024!';
CREATE USER wmp_risk_user WITH PASSWORD 'wmp_risk_2024!';

-- 授权
GRANT ALL PRIVILEGES ON DATABASE wmp_product TO wmp_product_user;
GRANT ALL PRIVILEGES ON DATABASE wmp_trading TO wmp_trading_user;
GRANT ALL PRIVILEGES ON DATABASE wmp_account TO wmp_account_user;
GRANT ALL PRIVILEGES ON DATABASE wmp_risk TO wmp_risk_user;

-- ============================================================================
-- 2. Product Service 数据库结构
-- ============================================================================

\c wmp_product;

-- 启用UUID扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 产品表
CREATE TABLE products (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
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
    remarks TEXT,
    
    CONSTRAINT chk_products_risk_level CHECK (risk_level IN ('LOW', 'MEDIUM', 'HIGH', 'VERY_HIGH')),
    CONSTRAINT chk_products_liquidity CHECK (liquidity IN ('HIGH', 'MEDIUM', 'LOW', 'LOCKED')),
    CONSTRAINT chk_products_status CHECK (status IN ('DRAFT', 'PENDING', 'ACTIVE', 'SUSPENDED', 'TERMINATED', 'EXPIRED')),
    CONSTRAINT chk_products_min_investment CHECK (min_investment >= 0),
    CONSTRAINT chk_products_max_investment CHECK (max_investment IS NULL OR max_investment >= min_investment)
);

-- 产品价格表
CREATE TABLE product_prices (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    product_id VARCHAR(36) NOT NULL REFERENCES products(id) ON DELETE CASCADE,
    price_date DATE NOT NULL,
    nav DECIMAL(20,6) NOT NULL,
    unit_price DECIMAL(20,6) NOT NULL,
    accumulated_nav DECIMAL(20,6),
    daily_return DECIMAL(8,4),
    price_source VARCHAR(50),
    price_type VARCHAR(20) NOT NULL DEFAULT 'CLOSING',
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    
    CONSTRAINT chk_product_prices_nav CHECK (nav > 0),
    CONSTRAINT chk_product_prices_unit_price CHECK (unit_price > 0),
    CONSTRAINT chk_product_prices_type CHECK (price_type IN ('OPENING', 'CLOSING', 'INTRADAY', 'ESTIMATED'))
);

-- 产品分类表
CREATE TABLE product_categories (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    category_code VARCHAR(50) UNIQUE NOT NULL,
    category_name VARCHAR(200) NOT NULL,
    parent_category_id VARCHAR(36) REFERENCES product_categories(id),
    level INTEGER NOT NULL DEFAULT 1,
    sort_order INTEGER DEFAULT 0,
    description TEXT,
    is_active BOOLEAN DEFAULT TRUE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(100)
);

-- 产品索引
CREATE INDEX idx_products_code ON products(product_code);
CREATE INDEX idx_products_type ON products(product_type);
CREATE INDEX idx_products_category ON products(category);
CREATE INDEX idx_products_risk_level ON products(risk_level);
CREATE INDEX idx_products_status ON products(status);
CREATE INDEX idx_products_launch_date ON products(launch_date);
CREATE INDEX idx_products_created_at ON products(created_at);
CREATE INDEX idx_products_tags ON products USING GIN(tags);
CREATE INDEX idx_products_extended_properties ON products USING GIN(extended_properties);

CREATE UNIQUE INDEX idx_product_prices_unique ON product_prices(product_id, price_date, price_type);
CREATE INDEX idx_product_prices_date ON product_prices(price_date);
CREATE INDEX idx_product_prices_product ON product_prices(product_id);

CREATE INDEX idx_product_categories_code ON product_categories(category_code);
CREATE INDEX idx_product_categories_parent ON product_categories(parent_category_id);
CREATE INDEX idx_product_categories_level ON product_categories(level);

-- ============================================================================
-- 3. Trading Service 数据库结构
-- ============================================================================

\c wmp_trading;

-- 启用UUID扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 交易订单表
CREATE TABLE trading_orders (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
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
    remarks TEXT,
    
    CONSTRAINT chk_trading_orders_type CHECK (order_type IN ('MARKET', 'LIMIT', 'STOP', 'STOP_LIMIT')),
    CONSTRAINT chk_trading_orders_transaction_type CHECK (transaction_type IN ('BUY', 'SELL', 'SUBSCRIBE', 'REDEEM')),
    CONSTRAINT chk_trading_orders_status CHECK (order_status IN ('PENDING', 'PARTIAL', 'FILLED', 'CANCELLED', 'REJECTED', 'EXPIRED')),
    CONSTRAINT chk_trading_orders_amount CHECK (order_amount > 0),
    CONSTRAINT chk_trading_orders_priority CHECK (priority BETWEEN 1 AND 10)
);

-- 交易执行表
CREATE TABLE trade_executions (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    execution_id VARCHAR(50) UNIQUE NOT NULL,
    order_id VARCHAR(36) NOT NULL REFERENCES trading_orders(id) ON DELETE CASCADE,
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
    created_by VARCHAR(100),
    
    CONSTRAINT chk_trade_executions_type CHECK (execution_type IN ('FULL', 'PARTIAL')),
    CONSTRAINT chk_trade_executions_amount CHECK (executed_amount > 0),
    CONSTRAINT chk_trade_executions_shares CHECK (executed_shares > 0),
    CONSTRAINT chk_trade_executions_price CHECK (execution_price > 0)
);

-- 交易费用表
CREATE TABLE trading_fees (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    order_id VARCHAR(36) REFERENCES trading_orders(id) ON DELETE CASCADE,
    execution_id VARCHAR(36) REFERENCES trade_executions(id) ON DELETE CASCADE,
    fee_type VARCHAR(50) NOT NULL,
    fee_amount DECIMAL(20,2) NOT NULL,
    fee_rate DECIMAL(8,4),
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    calculation_base DECIMAL(20,2),
    description TEXT,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_trading_fees_amount CHECK (fee_amount >= 0)
);

-- 交易索引
CREATE INDEX idx_trading_orders_no ON trading_orders(order_no);
CREATE INDEX idx_trading_orders_account ON trading_orders(account_id);
CREATE INDEX idx_trading_orders_product ON trading_orders(product_id);
CREATE INDEX idx_trading_orders_status ON trading_orders(order_status);
CREATE INDEX idx_trading_orders_type ON trading_orders(order_type, transaction_type);
CREATE INDEX idx_trading_orders_created_at ON trading_orders(created_at);
CREATE INDEX idx_trading_orders_settlement ON trading_orders(settlement_date);
CREATE INDEX idx_trading_orders_priority ON trading_orders(priority, created_at);

CREATE INDEX idx_trade_executions_id ON trade_executions(execution_id);
CREATE INDEX idx_trade_executions_order ON trade_executions(order_id);
CREATE INDEX idx_trade_executions_account ON trade_executions(account_id);
CREATE INDEX idx_trade_executions_product ON trade_executions(product_id);
CREATE INDEX idx_trade_executions_time ON trade_executions(execution_time);
CREATE INDEX idx_trade_executions_settlement ON trade_executions(settlement_date);

CREATE INDEX idx_trading_fees_order ON trading_fees(order_id);
CREATE INDEX idx_trading_fees_execution ON trading_fees(execution_id);
CREATE INDEX idx_trading_fees_type ON trading_fees(fee_type);

-- ============================================================================
-- 4. Account Service 数据库结构
-- ============================================================================

\c wmp_account;

-- 启用UUID扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 账户表
CREATE TABLE accounts (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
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
    remarks TEXT,
    
    CONSTRAINT chk_accounts_type CHECK (account_type IN ('INDIVIDUAL', 'CORPORATE', 'INSTITUTIONAL', 'TRUST')),
    CONSTRAINT chk_accounts_status CHECK (account_status IN ('ACTIVE', 'INACTIVE', 'SUSPENDED', 'CLOSED')),
    CONSTRAINT chk_accounts_customer_type CHECK (customer_type IN ('INDIVIDUAL', 'CORPORATE', 'INSTITUTIONAL')),
    CONSTRAINT chk_accounts_kyc_status CHECK (kyc_status IN ('PENDING', 'APPROVED', 'REJECTED', 'EXPIRED')),
    CONSTRAINT chk_accounts_aml_status CHECK (aml_status IN ('PENDING', 'APPROVED', 'REJECTED', 'MONITORING')),
    CONSTRAINT chk_accounts_compliance_status CHECK (compliance_status IN ('PENDING', 'APPROVED', 'REJECTED', 'MONITORING'))
);

-- 账户余额表
CREATE TABLE account_balances (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    account_id VARCHAR(36) NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    currency VARCHAR(10) NOT NULL,
    available_balance DECIMAL(20,2) NOT NULL DEFAULT 0,
    frozen_balance DECIMAL(20,2) NOT NULL DEFAULT 0,
    total_balance DECIMAL(20,2) NOT NULL DEFAULT 0,
    pending_settlement DECIMAL(20,2) NOT NULL DEFAULT 0,
    last_transaction_time TIMESTAMP WITH TIME ZONE,
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    version INTEGER DEFAULT 1,
    
    CONSTRAINT chk_account_balances_available CHECK (available_balance >= 0),
    CONSTRAINT chk_account_balances_frozen CHECK (frozen_balance >= 0),
    CONSTRAINT chk_account_balances_total CHECK (total_balance = available_balance + frozen_balance)
);

-- 持仓表
CREATE TABLE account_positions (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    account_id VARCHAR(36) NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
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
    version INTEGER DEFAULT 1,
    
    CONSTRAINT chk_account_positions_type CHECK (position_type IN ('LONG', 'SHORT')),
    CONSTRAINT chk_account_positions_total_shares CHECK (total_shares >= 0),
    CONSTRAINT chk_account_positions_available_shares CHECK (available_shares >= 0),
    CONSTRAINT chk_account_positions_frozen_shares CHECK (frozen_shares >= 0),
    CONSTRAINT chk_account_positions_shares_balance CHECK (total_shares = available_shares + frozen_shares)
);

-- 账户交易历史表
CREATE TABLE account_transactions (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    transaction_id VARCHAR(50) UNIQUE NOT NULL,
    account_id VARCHAR(36) NOT NULL REFERENCES accounts(id) ON DELETE CASCADE,
    product_id VARCHAR(36),
    order_id VARCHAR(36),
    execution_id VARCHAR(36),
    transaction_type VARCHAR(20) NOT NULL,
    transaction_amount DECIMAL(20,2) NOT NULL,
    transaction_shares DECIMAL(20,6),
    unit_price DECIMAL(20,6),
    fees DECIMAL(20,2) DEFAULT 0,
    net_amount DECIMAL(20,2) NOT NULL,
    currency VARCHAR(10) NOT NULL DEFAULT 'CNY',
    balance_before DECIMAL(20,2),
    balance_after DECIMAL(20,2),
    transaction_date DATE NOT NULL,
    transaction_time TIMESTAMP WITH TIME ZONE NOT NULL,
    settlement_date DATE,
    description TEXT,
    reference_no VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    
    CONSTRAINT chk_account_transactions_type CHECK (transaction_type IN ('DEPOSIT', 'WITHDRAWAL', 'BUY', 'SELL', 'DIVIDEND', 'INTEREST', 'FEE', 'TRANSFER_IN', 'TRANSFER_OUT'))
);

-- 账户索引
CREATE INDEX idx_accounts_no ON accounts(account_no);
CREATE INDEX idx_accounts_customer ON accounts(customer_id);
CREATE INDEX idx_accounts_type ON accounts(account_type);
CREATE INDEX idx_accounts_status ON accounts(account_status);
CREATE INDEX idx_accounts_manager ON accounts(account_manager);
CREATE INDEX idx_accounts_opening_date ON accounts(opening_date);
CREATE INDEX idx_accounts_branch ON accounts(branch_code);

CREATE UNIQUE INDEX idx_account_balances_unique ON account_balances(account_id, currency);
CREATE INDEX idx_account_balances_account ON account_balances(account_id);

CREATE UNIQUE INDEX idx_account_positions_unique ON account_positions(account_id, product_id, position_type);
CREATE INDEX idx_account_positions_account ON account_positions(account_id);
CREATE INDEX idx_account_positions_product ON account_positions(product_id);

CREATE INDEX idx_account_transactions_id ON account_transactions(transaction_id);
CREATE INDEX idx_account_transactions_account ON account_transactions(account_id);
CREATE INDEX idx_account_transactions_product ON account_transactions(product_id);
CREATE INDEX idx_account_transactions_order ON account_transactions(order_id);
CREATE INDEX idx_account_transactions_date ON account_transactions(transaction_date);
CREATE INDEX idx_account_transactions_type ON account_transactions(transaction_type);

-- ============================================================================
-- 5. Risk Service 数据库结构
-- ============================================================================

\c wmp_risk;

-- 启用UUID扩展
CREATE EXTENSION IF NOT EXISTS "uuid-ossp";

-- 风险评估表
CREATE TABLE risk_assessments (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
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
    remarks TEXT,
    
    CONSTRAINT chk_risk_assessments_type CHECK (assessment_type IN ('INITIAL', 'PERIODIC', 'TRIGGERED', 'MANUAL')),
    CONSTRAINT chk_risk_assessments_score CHECK (risk_score BETWEEN 0 AND 100),
    CONSTRAINT chk_risk_assessments_level CHECK (risk_level IN ('CONSERVATIVE', 'MODERATE', 'BALANCED', 'AGGRESSIVE', 'SPECULATIVE')),
    CONSTRAINT chk_risk_assessments_review_status CHECK (review_status IN ('PENDING', 'APPROVED', 'REJECTED', 'EXPIRED'))
);

-- 风险监控表
CREATE TABLE risk_monitoring (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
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
    remarks TEXT,
    
    CONSTRAINT chk_risk_monitoring_type CHECK (monitoring_type IN ('PORTFOLIO', 'POSITION', 'TRANSACTION', 'MARKET')),
    CONSTRAINT chk_risk_monitoring_warning_level CHECK (warning_level IN ('INFO', 'WARNING', 'CRITICAL', 'EMERGENCY')),
    CONSTRAINT chk_risk_monitoring_breach_status CHECK (breach_status IN ('NORMAL', 'WARNING', 'BREACH', 'CRITICAL'))
);

-- 风险限额表
CREATE TABLE risk_limits (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    limit_id VARCHAR(50) UNIQUE NOT NULL,
    account_id VARCHAR(36),
    product_id VARCHAR(36),
    limit_type VARCHAR(20) NOT NULL,
    limit_category VARCHAR(50) NOT NULL,
    limit_value DECIMAL(20,6) NOT NULL,
    warning_threshold DECIMAL(20,6),
    currency VARCHAR(10),
    effective_date DATE NOT NULL,
    expiry_date DATE,
    is_active BOOLEAN DEFAULT TRUE,
    approval_required BOOLEAN DEFAULT FALSE,
    approved_by VARCHAR(100),
    approved_at TIMESTAMP WITH TIME ZONE,
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(100),
    remarks TEXT,
    
    CONSTRAINT chk_risk_limits_type CHECK (limit_type IN ('EXPOSURE', 'CONCENTRATION', 'LEVERAGE', 'VAR', 'DRAWDOWN')),
    CONSTRAINT chk_risk_limits_value CHECK (limit_value > 0),
    CONSTRAINT chk_risk_limits_warning CHECK (warning_threshold IS NULL OR warning_threshold <= limit_value)
);

-- 风险事件表
CREATE TABLE risk_events (
    id VARCHAR(36) PRIMARY KEY DEFAULT uuid_generate_v4(),
    event_id VARCHAR(50) UNIQUE NOT NULL,
    account_id VARCHAR(36),
    product_id VARCHAR(36),
    event_type VARCHAR(20) NOT NULL,
    event_category VARCHAR(50) NOT NULL,
    severity_level VARCHAR(20) NOT NULL,
    event_status VARCHAR(20) NOT NULL DEFAULT 'OPEN',
    event_description TEXT NOT NULL,
    event_data JSONB,
    impact_assessment TEXT,
    mitigation_actions TEXT,
    event_time TIMESTAMP WITH TIME ZONE NOT NULL,
    detected_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    resolved_at TIMESTAMP WITH TIME ZONE,
    assigned_to VARCHAR(100),
    created_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    created_by VARCHAR(100),
    updated_at TIMESTAMP WITH TIME ZONE DEFAULT CURRENT_TIMESTAMP,
    updated_by VARCHAR(100),
    remarks TEXT,
    
    CONSTRAINT chk_risk_events_type CHECK (event_type IN ('LIMIT_BREACH', 'MARKET_RISK', 'CREDIT_RISK', 'OPERATIONAL_RISK', 'COMPLIANCE_RISK')),
    CONSTRAINT chk_risk_events_severity CHECK (severity_level IN ('LOW', 'MEDIUM', 'HIGH', 'CRITICAL')),
    CONSTRAINT chk_risk_events_status CHECK (event_status IN ('OPEN', 'INVESTIGATING', 'RESOLVED', 'CLOSED'))
);

-- 风险索引
CREATE INDEX idx_risk_assessments_id ON risk_assessments(assessment_id);
CREATE INDEX idx_risk_assessments_account ON risk_assessments(account_id);
CREATE INDEX idx_risk_assessments_date ON risk_assessments(assessment_date);
CREATE INDEX idx_risk_assessments_level ON risk_assessments(risk_level);
CREATE INDEX idx_risk_assessments_expiry ON risk_assessments(expiry_date);
CREATE INDEX idx_risk_assessments_status ON risk_assessments(review_status);

CREATE INDEX idx_risk_monitoring_id ON risk_monitoring(monitoring_id);
CREATE INDEX idx_risk_monitoring_account ON risk_monitoring(account_id);
CREATE INDEX idx_risk_monitoring_product ON risk_monitoring(product_id);
CREATE INDEX idx_risk_monitoring_type ON risk_monitoring(monitoring_type);
CREATE INDEX idx_risk_monitoring_metric ON risk_monitoring(risk_metric);
CREATE INDEX idx_risk_monitoring_date ON risk_monitoring(monitoring_date);
CREATE INDEX idx_risk_monitoring_breach ON risk_monitoring(breach_status);
CREATE INDEX idx_risk_monitoring_alert ON risk_monitoring(alert_triggered);

CREATE INDEX idx_risk_limits_id ON risk_limits(limit_id);
CREATE INDEX idx_risk_limits_account ON risk_limits(account_id);
CREATE INDEX idx_risk_limits_product ON risk_limits(product_id);
CREATE INDEX idx_risk_limits_type ON risk_limits(limit_type);
CREATE INDEX idx_risk_limits_category ON risk_limits(limit_category);
CREATE INDEX idx_risk_limits_effective ON risk_limits(effective_date);
CREATE INDEX idx_risk_limits_active ON risk_limits(is_active);

CREATE INDEX idx_risk_events_id ON risk_events(event_id);
CREATE INDEX idx_risk_events_account ON risk_events(account_id);
CREATE INDEX idx_risk_events_product ON risk_events(product_id);
CREATE INDEX idx_risk_events_type ON risk_events(event_type);
CREATE INDEX idx_risk_events_severity ON risk_events(severity_level);
CREATE INDEX idx_risk_events_status ON risk_events(event_status);
CREATE INDEX idx_risk_events_time ON risk_events(event_time);

-- ============================================================================
-- 6. 创建视图
-- ============================================================================

-- Product Service 视图
\c wmp_product;

-- 产品概览视图
CREATE VIEW v_product_overview AS
SELECT 
    p.id,
    p.product_code,
    p.product_name,
    p.product_type,
    p.category,
    p.risk_level,
    p.status,
    p.min_investment,
    p.currency,
    p.expected_return,
    p.launch_date,
    p.maturity_date,
    pp.nav AS current_nav,
    pp.unit_price AS current_price,
    pp.daily_return,
    pp.price_date AS price_date
FROM products p
LEFT JOIN product_prices pp ON p.id = pp.product_id 
    AND pp.price_date = (SELECT MAX(price_date) FROM product_prices WHERE product_id = p.id);

-- Trading Service 视图
\c wmp_trading;

-- 订单执行统计视图
CREATE VIEW v_order_execution_stats AS
SELECT 
    o.id,
    o.order_no,
    o.account_id,
    o.product_id,
    o.order_type,
    o.transaction_type,
    o.order_amount,
    o.executed_amount,
    o.order_status,
    o.created_at,
    COUNT(e.id) AS execution_count,
    SUM(e.executed_amount) AS total_executed_amount,
    AVG(e.execution_price) AS avg_execution_price,
    SUM(e.fees) AS total_fees
FROM trading_orders o
LEFT JOIN trade_executions e ON o.id = e.order_id
GROUP BY o.id, o.order_no, o.account_id, o.product_id, o.order_type, 
         o.transaction_type, o.order_amount, o.executed_amount, o.order_status, o.created_at;

-- Account Service 视图
\c wmp_account;

-- 账户资产概览视图
CREATE VIEW v_account_asset_overview AS
SELECT 
    a.id AS account_id,
    a.account_no,
    a.account_name,
    a.account_status,
    COALESCE(SUM(ab.total_balance), 0) AS total_cash_balance,
    COALESCE(SUM(ap.market_value), 0) AS total_position_value,
    COALESCE(SUM(ab.total_balance), 0) + COALESCE(SUM(ap.market_value), 0) AS total_asset_value,
    COALESCE(SUM(ap.unrealized_pnl), 0) AS total_unrealized_pnl,
    COALESCE(SUM(ap.realized_pnl), 0) AS total_realized_pnl
FROM accounts a
LEFT JOIN account_balances ab ON a.id = ab.account_id
LEFT JOIN account_positions ap ON a.id = ap.account_id
GROUP BY a.id, a.account_no, a.account_name, a.account_status;

-- Risk Service 视图
\c wmp_risk;

-- 风险监控仪表板视图
CREATE VIEW v_risk_monitoring_dashboard AS
SELECT 
    rm.account_id,
    rm.monitoring_type,
    rm.risk_metric,
    rm.current_value,
    rm.threshold_value,
    rm.warning_level,
    rm.breach_status,
    rm.monitoring_date,
    ra.risk_level AS account_risk_level,
    ra.risk_score AS account_risk_score,
    CASE 
        WHEN rm.current_value > rm.threshold_value THEN 'BREACH'
        WHEN rm.current_value > rm.threshold_value * 0.8 THEN 'WARNING'
        ELSE 'NORMAL'
    END AS calculated_status
FROM risk_monitoring rm
LEFT JOIN risk_assessments ra ON rm.account_id = ra.account_id 
    AND ra.assessment_date = (SELECT MAX(assessment_date) FROM risk_assessments WHERE account_id = rm.account_id);

-- ============================================================================
-- 7. 插入初始数据
-- ============================================================================

-- Product Service 初始数据
\c wmp_product;

-- 插入产品分类
INSERT INTO product_categories (category_code, category_name, level, sort_order, description) VALUES
('FUND', '基金产品', 1, 1, '各类基金产品'),
('BOND', '债券产品', 1, 2, '各类债券产品'),
('EQUITY', '股票产品', 1, 3, '各类股票产品'),
('DERIVATIVE', '衍生品', 1, 4, '各类衍生品产品'),
('STRUCTURED', '结构化产品', 1, 5, '各类结构化产品');

-- 插入示例产品
INSERT INTO products (product_code, product_name, product_type, category, risk_level, min_investment, currency, expected_return, status, launch_date, issuer, manager) VALUES
('FUND001', '稳健增长混合基金', 'MUTUAL_FUND', 'FUND', 'MEDIUM', 1000.00, 'CNY', 0.06, 'ACTIVE', '2024-01-01', '某基金公司', '张经理'),
('BOND001', '政府债券产品', 'GOVERNMENT_BOND', 'BOND', 'LOW', 10000.00, 'CNY', 0.035, 'ACTIVE', '2024-01-15', '某银行', '李经理'),
('EQUITY001', '科技股票组合', 'EQUITY_PORTFOLIO', 'EQUITY', 'HIGH', 5000.00, 'CNY', 0.12, 'ACTIVE', '2024-02-01', '某证券公司', '王经理');

-- 插入产品价格
INSERT INTO product_prices (product_id, price_date, nav, unit_price, daily_return, price_source) 
SELECT 
    p.id,
    CURRENT_DATE,
    1.0000,
    1.0000,
    0.0000,
    'SYSTEM'
FROM products p;

-- Account Service 初始数据
\c wmp_account;

-- 插入示例账户
INSERT INTO accounts (account_no, account_name, account_type, customer_id, customer_type, opening_date, account_manager, branch_code) VALUES
('ACC001', '张三个人账户', 'INDIVIDUAL', 'CUST001', 'INDIVIDUAL', '2024-01-01', 'MGR001', 'BR001'),
('ACC002', '李四个人账户', 'INDIVIDUAL', 'CUST002', 'INDIVIDUAL', '2024-01-02', 'MGR002', 'BR001'),
('ACC003', '某公司机构账户', 'CORPORATE', 'CUST003', 'CORPORATE', '2024-01-03', 'MGR001', 'BR002');

-- 插入账户余额
INSERT INTO account_balances (account_id, currency, available_balance, total_balance)
SELECT 
    a.id,
    'CNY',
    100000.00,
    100000.00
FROM accounts a;

-- Risk Service 初始数据
\c wmp_risk;

-- 插入风险评估
INSERT INTO risk_assessments (assessment_id, account_id, assessment_type, assessment_date, risk_score, risk_level, assessor, review_status)
SELECT 
    'RA' || LPAD((ROW_NUMBER() OVER())::text, 6, '0'),
    'ACC00' || (ROW_NUMBER() OVER()),
    'INITIAL',
    CURRENT_DATE,
    CASE 
        WHEN (ROW_NUMBER() OVER()) % 3 = 1 THEN 30.0
        WHEN (ROW_NUMBER() OVER()) % 3 = 2 THEN 60.0
        ELSE 80.0
    END,
    CASE 
        WHEN (ROW_NUMBER() OVER()) % 3 = 1 THEN 'CONSERVATIVE'
        WHEN (ROW_NUMBER() OVER()) % 3 = 2 THEN 'MODERATE'
        ELSE 'AGGRESSIVE'
    END,
    'SYSTEM',
    'APPROVED'
FROM generate_series(1, 3) AS t(n);

-- ============================================================================
-- 8. 创建函数和存储过程
-- ============================================================================

-- Product Service 函数
\c wmp_product;

-- 更新产品价格函数
CREATE OR REPLACE FUNCTION update_product_price(
    p_product_id VARCHAR(36),
    p_price_date DATE,
    p_nav DECIMAL(20,6),
    p_unit_price DECIMAL(20,6),
    p_price_source VARCHAR(50) DEFAULT 'MANUAL'
) RETURNS BOOLEAN AS $$
DECLARE
    v_previous_nav DECIMAL(20,6);
    v_daily_return DECIMAL(8,4);
BEGIN
    -- 获取前一日净值
    SELECT nav INTO v_previous_nav
    FROM product_prices
    WHERE product_id = p_product_id
      AND price_date < p_price_date
    ORDER BY price_date DESC
    LIMIT 1;
    
    -- 计算日收益率
    IF v_previous_nav IS NOT NULL AND v_previous_nav > 0 THEN
        v_daily_return := (p_nav - v_previous_nav) / v_previous_nav;
    ELSE
        v_daily_return := 0;
    END IF;
    
    -- 插入或更新价格
    INSERT INTO product_prices (product_id, price_date, nav, unit_price, daily_return, price_source)
    VALUES (p_product_id, p_price_date, p_nav, p_unit_price, v_daily_return, p_price_source)
    ON CONFLICT (product_id, price_date, price_type)
    DO UPDATE SET
        nav = EXCLUDED.nav,
        unit_price = EXCLUDED.unit_price,
        daily_return = EXCLUDED.daily_return,
        price_source = EXCLUDED.price_source;
    
    RETURN TRUE;
EXCEPTION
    WHEN OTHERS THEN
        RETURN FALSE;
END;
$$ LANGUAGE plpgsql;

-- Account Service 函数
\c wmp_account;

-- 更新账户余额函数
CREATE OR REPLACE FUNCTION update_account_balance(
    p_account_id VARCHAR(36),
    p_currency VARCHAR(10),
    p_amount DECIMAL(20,2),
    p_transaction_type VARCHAR(20)
) RETURNS BOOLEAN AS $$
DECLARE
    v_current_balance DECIMAL(20,2);
BEGIN
    -- 获取当前余额
    SELECT available_balance INTO v_current_balance
    FROM account_balances
    WHERE account_id = p_account_id AND currency = p_currency;
    
    -- 检查余额是否足够（对于支出交易）
    IF p_transaction_type IN ('WITHDRAWAL', 'BUY', 'FEE', 'TRANSFER_OUT') THEN
        IF v_current_balance < ABS(p_amount) THEN
            RAISE EXCEPTION '余额不足';
        END IF;
    END IF;
    
    -- 更新余额
    UPDATE account_balances
    SET 
        available_balance = available_balance + p_amount,
        total_balance = available_balance + frozen_balance,
        last_transaction_time = CURRENT_TIMESTAMP,
        updated_at = CURRENT_TIMESTAMP,
        version = version + 1
    WHERE account_id = p_account_id AND currency = p_currency;
    
    RETURN TRUE;
EXCEPTION
    WHEN OTHERS THEN
        RETURN FALSE;
END;
$$ LANGUAGE plpgsql;

-- ============================================================================
-- 9. 创建触发器
-- ============================================================================

-- 通用更新时间触发器函数
CREATE OR REPLACE FUNCTION update_updated_at_column()
RETURNS TRIGGER AS $$
BEGIN
    NEW.updated_at = CURRENT_TIMESTAMP;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- 为各表创建更新时间触发器
\c wmp_product;
CREATE TRIGGER trigger_products_updated_at BEFORE UPDATE ON products FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

\c wmp_trading;
CREATE TRIGGER trigger_trading_orders_updated_at BEFORE UPDATE ON trading_orders FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

\c wmp_account;
CREATE TRIGGER trigger_accounts_updated_at BEFORE UPDATE ON accounts FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trigger_account_balances_updated_at BEFORE UPDATE ON account_balances FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trigger_account_positions_updated_at BEFORE UPDATE ON account_positions FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

\c wmp_risk;
CREATE TRIGGER trigger_risk_assessments_updated_at BEFORE UPDATE ON risk_assessments FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trigger_risk_limits_updated_at BEFORE UPDATE ON risk_limits FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();
CREATE TRIGGER trigger_risk_events_updated_at BEFORE UPDATE ON risk_events FOR EACH ROW EXECUTE FUNCTION update_updated_at_column();

-- ============================================================================
-- 10. 权限设置
-- ============================================================================

-- Product Service 权限
\c wmp_product;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO wmp_product_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO wmp_product_user;
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA public TO wmp_product_user;

-- Trading Service 权限
\c wmp_trading;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO wmp_trading_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO wmp_trading_user;
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA public TO wmp_trading_user;

-- Account Service 权限
\c wmp_account;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO wmp_account_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO wmp_account_user;
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA public TO wmp_account_user;

-- Risk Service 权限
\c wmp_risk;
GRANT SELECT, INSERT, UPDATE, DELETE ON ALL TABLES IN SCHEMA public TO wmp_risk_user;
GRANT USAGE, SELECT ON ALL SEQUENCES IN SCHEMA public TO wmp_risk_user;
GRANT EXECUTE ON ALL FUNCTIONS IN SCHEMA public TO wmp_risk_user;

-- ============================================================================
-- 初始化完成
-- ============================================================================

SELECT 'Database initialization completed successfully!' AS status;