# 财富管理平台 API 文档

本文档详细描述了财富管理平台各微服务的API接口规范，包括请求格式、响应格式、错误码等。

## 📋 API 概览

### 基础信息

- **API版本**: v1
- **基础URL**: `https://api.wmp.com/v1`
- **认证方式**: JWT Bearer Token
- **内容类型**: `application/json`
- **字符编码**: UTF-8

### 通用响应格式

```json
{
  "code": 200,
  "message": "Success",
  "data": {},
  "timestamp": "2024-01-15T10:30:00Z",
  "requestId": "req-123456789"
}
```

### 通用错误码

| 错误码 | HTTP状态码 | 说明 |
|--------|------------|------|
| 200 | 200 | 成功 |
| 400 | 400 | 请求参数错误 |
| 401 | 401 | 未授权 |
| 403 | 403 | 权限不足 |
| 404 | 404 | 资源不存在 |
| 429 | 429 | 请求频率超限 |
| 500 | 500 | 服务器内部错误 |
| 503 | 503 | 服务不可用 |

## 🏢 产品服务 API (Product Service)

### 基础路径: `/products`

#### 1. 获取产品列表

**GET** `/products`

**查询参数:**
```
category: string (可选) - 产品类别 (FUND, STOCK, BOND, INSURANCE)
riskLevel: string (可选) - 风险等级 (LOW, MEDIUM, HIGH)
minAmount: number (可选) - 最小投资金额
maxAmount: number (可选) - 最大投资金额
page: number (默认: 1) - 页码
size: number (默认: 20) - 每页大小
sort: string (默认: createdAt,desc) - 排序字段
```

**响应示例:**
```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "content": [
      {
        "id": "prod-001",
        "name": "稳健增长基金",
        "category": "FUND",
        "riskLevel": "MEDIUM",
        "expectedReturn": 0.08,
        "minInvestment": 1000.00,
        "maxInvestment": 1000000.00,
        "currency": "CNY",
        "status": "ACTIVE",
        "description": "专注于稳健增长的混合型基金",
        "createdAt": "2024-01-01T00:00:00Z",
        "updatedAt": "2024-01-15T10:30:00Z"
      }
    ],
    "totalElements": 100,
    "totalPages": 5,
    "size": 20,
    "number": 1
  },
  "timestamp": "2024-01-15T10:30:00Z",
  "requestId": "req-123456789"
}
```

#### 2. 获取产品详情

**GET** `/products/{productId}`

**路径参数:**
- `productId`: 产品ID

**响应示例:**
```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "id": "prod-001",
    "name": "稳健增长基金",
    "category": "FUND",
    "riskLevel": "MEDIUM",
    "expectedReturn": 0.08,
    "minInvestment": 1000.00,
    "maxInvestment": 1000000.00,
    "currency": "CNY",
    "status": "ACTIVE",
    "description": "专注于稳健增长的混合型基金",
    "features": [
      "低风险",
      "稳定收益",
      "专业管理"
    ],
    "performanceHistory": [
      {
        "date": "2024-01-01",
        "netValue": 1.0520,
        "return": 0.0520
      }
    ],
    "createdAt": "2024-01-01T00:00:00Z",
    "updatedAt": "2024-01-15T10:30:00Z"
  },
  "timestamp": "2024-01-15T10:30:00Z",
  "requestId": "req-123456789"
}
```

#### 3. 创建产品

**POST** `/products`

**请求体:**
```json
{
  "name": "新产品名称",
  "category": "FUND",
  "riskLevel": "MEDIUM",
  "expectedReturn": 0.08,
  "minInvestment": 1000.00,
  "maxInvestment": 1000000.00,
  "currency": "CNY",
  "description": "产品描述",
  "features": ["特性1", "特性2"]
}
```

#### 4. 更新产品

**PUT** `/products/{productId}`

#### 5. 删除产品

**DELETE** `/products/{productId}`

## 💰 交易服务 API (Trading Service)

### 基础路径: `/trading`

#### 1. 创建交易订单

**POST** `/trading/orders`

**请求体:**
```json
{
  "accountId": "acc-001",
  "productId": "prod-001",
  "orderType": "BUY",
  "amount": 10000.00,
  "quantity": 1000,
  "price": 10.00,
  "currency": "CNY",
  "timeInForce": "DAY",
  "notes": "投资备注"
}
```

**响应示例:**
```json
{
  "code": 200,
  "message": "订单创建成功",
  "data": {
    "orderId": "order-001",
    "accountId": "acc-001",
    "productId": "prod-001",
    "orderType": "BUY",
    "status": "PENDING",
    "amount": 10000.00,
    "quantity": 1000,
    "price": 10.00,
    "currency": "CNY",
    "timeInForce": "DAY",
    "createdAt": "2024-01-15T10:30:00Z",
    "updatedAt": "2024-01-15T10:30:00Z"
  },
  "timestamp": "2024-01-15T10:30:00Z",
  "requestId": "req-123456789"
}
```

#### 2. 获取订单列表

**GET** `/trading/orders`

**查询参数:**
```
accountId: string (可选) - 账户ID
productId: string (可选) - 产品ID
orderType: string (可选) - 订单类型 (BUY, SELL)
status: string (可选) - 订单状态 (PENDING, EXECUTED, CANCELLED, FAILED)
startDate: string (可选) - 开始日期 (ISO 8601)
endDate: string (可选) - 结束日期 (ISO 8601)
page: number (默认: 1) - 页码
size: number (默认: 20) - 每页大小
```

#### 3. 获取订单详情

**GET** `/trading/orders/{orderId}`

#### 4. 取消订单

**POST** `/trading/orders/{orderId}/cancel`

#### 5. 获取交易历史

**GET** `/trading/transactions`

**查询参数:**
```
accountId: string (可选) - 账户ID
productId: string (可选) - 产品ID
transactionType: string (可选) - 交易类型
startDate: string (可选) - 开始日期
endDate: string (可选) - 结束日期
page: number (默认: 1) - 页码
size: number (默认: 20) - 每页大小
```

## 👤 账户服务 API (Account Service)

### 基础路径: `/accounts`

#### 1. 创建账户

**POST** `/accounts`

**请求体:**
```json
{
  "userId": "user-001",
  "accountType": "INVESTMENT",
  "currency": "CNY",
  "initialBalance": 100000.00,
  "riskProfile": "MODERATE",
  "investmentGoals": ["GROWTH", "INCOME"]
}
```

**响应示例:**
```json
{
  "code": 200,
  "message": "账户创建成功",
  "data": {
    "accountId": "acc-001",
    "userId": "user-001",
    "accountNumber": "WMP202401150001",
    "accountType": "INVESTMENT",
    "status": "ACTIVE",
    "currency": "CNY",
    "balance": 100000.00,
    "availableBalance": 100000.00,
    "frozenBalance": 0.00,
    "riskProfile": "MODERATE",
    "investmentGoals": ["GROWTH", "INCOME"],
    "createdAt": "2024-01-15T10:30:00Z",
    "updatedAt": "2024-01-15T10:30:00Z"
  },
  "timestamp": "2024-01-15T10:30:00Z",
  "requestId": "req-123456789"
}
```

#### 2. 获取账户信息

**GET** `/accounts/{accountId}`

#### 3. 获取账户列表

**GET** `/accounts`

**查询参数:**
```
userId: string (可选) - 用户ID
accountType: string (可选) - 账户类型
status: string (可选) - 账户状态
page: number (默认: 1) - 页码
size: number (默认: 20) - 每页大小
```

#### 4. 更新账户信息

**PUT** `/accounts/{accountId}`

#### 5. 账户充值

**POST** `/accounts/{accountId}/deposit`

**请求体:**
```json
{
  "amount": 50000.00,
  "currency": "CNY",
  "paymentMethod": "BANK_TRANSFER",
  "reference": "银行转账参考号",
  "notes": "充值备注"
}
```

#### 6. 账户提现

**POST** `/accounts/{accountId}/withdraw`

**请求体:**
```json
{
  "amount": 20000.00,
  "currency": "CNY",
  "bankAccount": {
    "bankName": "中国银行",
    "accountNumber": "1234567890",
    "accountName": "张三"
  },
  "notes": "提现备注"
}
```

#### 7. 获取账户余额

**GET** `/accounts/{accountId}/balance`

#### 8. 获取账户交易记录

**GET** `/accounts/{accountId}/transactions`

#### 9. 获取持仓信息

**GET** `/accounts/{accountId}/positions`

**响应示例:**
```json
{
  "code": 200,
  "message": "Success",
  "data": {
    "positions": [
      {
        "productId": "prod-001",
        "productName": "稳健增长基金",
        "quantity": 1000,
        "averagePrice": 10.00,
        "currentPrice": 10.50,
        "marketValue": 10500.00,
        "unrealizedPnL": 500.00,
        "unrealizedPnLPercent": 0.05,
        "currency": "CNY",
        "lastUpdated": "2024-01-15T10:30:00Z"
      }
    ],
    "totalMarketValue": 10500.00,
    "totalUnrealizedPnL": 500.00,
    "totalUnrealizedPnLPercent": 0.05
  },
  "timestamp": "2024-01-15T10:30:00Z",
  "requestId": "req-123456789"
}
```

## ⚠️ 风险管理服务 API (Risk Service)

### 基础路径: `/risk`

#### 1. 风险评估

**POST** `/risk/assessment`

**请求体:**
```json
{
  "accountId": "acc-001",
  "assessmentType": "PORTFOLIO",
  "data": {
    "positions": [
      {
        "productId": "prod-001",
        "quantity": 1000,
        "marketValue": 10000.00
      }
    ],
    "totalValue": 100000.00
  }
}
```

**响应示例:**
```json
{
  "code": 200,
  "message": "风险评估完成",
  "data": {
    "assessmentId": "risk-001",
    "accountId": "acc-001",
    "assessmentType": "PORTFOLIO",
    "riskScore": 65,
    "riskLevel": "MEDIUM",
    "riskMetrics": {
      "var95": 5000.00,
      "var99": 8000.00,
      "expectedShortfall": 6000.00,
      "sharpeRatio": 1.2,
      "maxDrawdown": 0.15,
      "volatility": 0.18
    },
    "recommendations": [
      "建议增加债券类资产配置",
      "降低单一产品集中度"
    ],
    "warnings": [
      "投资组合风险偏高"
    ],
    "createdAt": "2024-01-15T10:30:00Z"
  },
  "timestamp": "2024-01-15T10:30:00Z",
  "requestId": "req-123456789"
}
```

#### 2. 获取风险评估历史

**GET** `/risk/assessments`

**查询参数:**
```
accountId: string (可选) - 账户ID
assessmentType: string (可选) - 评估类型
startDate: string (可选) - 开始日期
endDate: string (可选) - 结束日期
page: number (默认: 1) - 页码
size: number (默认: 20) - 每页大小
```

#### 3. 获取风险限额

**GET** `/risk/limits/{accountId}`

#### 4. 设置风险限额

**POST** `/risk/limits/{accountId}`

**请求体:**
```json
{
  "maxPositionSize": 50000.00,
  "maxDailyLoss": 5000.00,
  "maxLeverage": 2.0,
  "concentrationLimit": 0.20,
  "currency": "CNY"
}
```

#### 5. 风险监控

**GET** `/risk/monitoring/{accountId}`

#### 6. 风险预警

**GET** `/risk/alerts`

**查询参数:**
```
accountId: string (可选) - 账户ID
alertType: string (可选) - 预警类型
severity: string (可选) - 严重程度
status: string (可选) - 状态
page: number (默认: 1) - 页码
size: number (默认: 20) - 每页大小
```

## 📢 通知服务 API (Notification Service)

### 基础路径: `/notifications`

#### 1. 发送通知

**POST** `/notifications/send`

**请求体:**
```json
{
  "userId": "user-001",
  "type": "TRADE_CONFIRMATION",
  "channel": "EMAIL",
  "priority": "HIGH",
  "title": "交易确认通知",
  "content": "您的交易订单已成功执行",
  "data": {
    "orderId": "order-001",
    "amount": 10000.00
  },
  "scheduledAt": "2024-01-15T10:30:00Z"
}
```

**响应示例:**
```json
{
  "code": 200,
  "message": "通知发送成功",
  "data": {
    "notificationId": "notif-001",
    "userId": "user-001",
    "type": "TRADE_CONFIRMATION",
    "channel": "EMAIL",
    "status": "SENT",
    "sentAt": "2024-01-15T10:30:00Z"
  },
  "timestamp": "2024-01-15T10:30:00Z",
  "requestId": "req-123456789"
}
```

#### 2. 获取通知列表

**GET** `/notifications`

**查询参数:**
```
userId: string (可选) - 用户ID
type: string (可选) - 通知类型
channel: string (可选) - 通知渠道
status: string (可选) - 通知状态
startDate: string (可选) - 开始日期
endDate: string (可选) - 结束日期
page: number (默认: 1) - 页码
size: number (默认: 20) - 每页大小
```

#### 3. 获取通知详情

**GET** `/notifications/{notificationId}`

#### 4. 标记通知为已读

**POST** `/notifications/{notificationId}/read`

#### 5. 获取通知设置

**GET** `/notifications/settings/{userId}`

#### 6. 更新通知设置

**PUT** `/notifications/settings/{userId}`

**请求体:**
```json
{
  "emailEnabled": true,
  "smsEnabled": false,
  "pushEnabled": true,
  "preferences": {
    "TRADE_CONFIRMATION": {
      "email": true,
      "sms": false,
      "push": true
    },
    "RISK_ALERT": {
      "email": true,
      "sms": true,
      "push": true
    }
  }
}
```

## 🔐 认证和授权

### JWT Token 格式

**Header:**
```json
{
  "alg": "HS256",
  "typ": "JWT"
}
```

**Payload:**
```json
{
  "sub": "user-001",
  "iat": 1642248000,
  "exp": 1642334400,
  "roles": ["USER", "INVESTOR"],
  "permissions": [
    "account:read",
    "account:write",
    "trading:execute"
  ]
}
```

### 权限列表

| 权限 | 说明 |
|------|------|
| `product:read` | 查看产品信息 |
| `product:write` | 创建/修改产品 |
| `account:read` | 查看账户信息 |
| `account:write` | 修改账户信息 |
| `trading:execute` | 执行交易 |
| `trading:cancel` | 取消交易 |
| `risk:assess` | 执行风险评估 |
| `notification:send` | 发送通知 |
| `admin:all` | 管理员权限 |

### 请求示例

```bash
# 使用Bearer Token
curl -X GET \
  https://api.wmp.com/v1/accounts/acc-001 \
  -H 'Authorization: Bearer eyJhbGciOiJIUzI1NiIsInR5cCI6IkpXVCJ9...' \
  -H 'Content-Type: application/json'
```

## 📊 限流和配额

### 限流规则

| API类别 | 限制 | 时间窗口 |
|---------|------|----------|
| 认证API | 10次/分钟 | 1分钟 |
| 查询API | 100次/分钟 | 1分钟 |
| 交易API | 20次/分钟 | 1分钟 |
| 管理API | 50次/分钟 | 1分钟 |

### 限流响应

```json
{
  "code": 429,
  "message": "请求频率超限",
  "data": {
    "retryAfter": 60,
    "limit": 100,
    "remaining": 0,
    "resetTime": "2024-01-15T10:31:00Z"
  },
  "timestamp": "2024-01-15T10:30:00Z",
  "requestId": "req-123456789"
}
```

## 🔍 API测试

### Postman集合

```json
{
  "info": {
    "name": "财富管理平台 API",
    "description": "财富管理平台API测试集合",
    "version": "1.0.0"
  },
  "auth": {
    "type": "bearer",
    "bearer": [
      {
        "key": "token",
        "value": "{{jwt_token}}",
        "type": "string"
      }
    ]
  },
  "variable": [
    {
      "key": "base_url",
      "value": "https://api.wmp.com/v1"
    },
    {
      "key": "jwt_token",
      "value": ""
    }
  ]
}
```

### 测试脚本示例

```javascript
// 测试响应时间
pm.test("Response time is less than 200ms", function () {
    pm.expect(pm.response.responseTime).to.be.below(200);
});

// 测试状态码
pm.test("Status code is 200", function () {
    pm.response.to.have.status(200);
});

// 测试响应格式
pm.test("Response has correct format", function () {
    const jsonData = pm.response.json();
    pm.expect(jsonData).to.have.property('code');
    pm.expect(jsonData).to.have.property('message');
    pm.expect(jsonData).to.have.property('data');
    pm.expect(jsonData).to.have.property('timestamp');
    pm.expect(jsonData).to.have.property('requestId');
});
```

## 📝 变更日志

### v1.0.0 (2024-01-15)
- 初始版本发布
- 实现产品、交易、账户、风险、通知服务API
- 支持JWT认证和权限控制
- 实现限流和监控

### 计划中的功能
- GraphQL API支持
- WebSocket实时推送
- API版本管理
- 更细粒度的权限控制

## 🆘 技术支持

如有API使用问题，请联系：

- **API文档**: https://docs.wmp.com/api
- **开发者社区**: https://community.wmp.com
- **技术支持**: api-support@wmp.com
- **紧急联系**: +86-xxx-xxxx-xxxx

---

**注意**: 本API文档会持续更新，请关注版本变更和废弃通知。